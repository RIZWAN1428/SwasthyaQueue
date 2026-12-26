# Runs on the server, started by deploy/ec2.sh. Restores the old version if the new one does not start.
set -euo pipefail
APP=/home/ec2-user/SwasthyaQueue
JAR=$APP/backend/target/backend-0.0.1-SNAPSHOT.jar
WEB=/usr/share/nginx/html
PROPS=/home/ec2-user/application-ec2.properties
BACKUP=/home/ec2-user/backups/$(date +%Y%m%d-%H%M%S)
mkdir -p -m 700 "$BACKUP"

# --- source code. History was rewritten, so no 'git pull'. .env used to be tracked: keep it. ---
cd "$APP"
if [ -f .env ]; then cp -p .env "$BACKUP/root.env"; fi
cp -p "$PROPS" "$BACKUP/"
git diff > "$BACKUP/server-edits.patch"
git fetch -q origin
git reset -q --hard origin/main
if [ -f "$BACKUP/root.env" ]; then cp -p "$BACKUP/root.env" .env; fi

set_default() { grep -q "^$1=" "$PROPS" || printf '\n%s=%s\n' "$1" "$2" >> "$PROPS"; }
# The site is reached by IP and by changing tunnel addresses. Login uses a token, not cookies.
set_default cors.allowed-origins '*'
# There is no Kafka here: do not keep retrying it, which fills the disk with logs.
set_default spring.kafka.listener.auto-startup false
set_default spring.kafka.producer.properties.max.block.ms 200
set_default logging.level.org.apache.kafka ERROR

# --- AI service: starts only once ocr-service/.env (GROQ_API_KEY) exists ---
command -v python3.11 >/dev/null || sudo dnf install -y -q python3.11
[ -x ocr-service/.venv/bin/pip ] || python3.11 -m venv ocr-service/.venv
ocr-service/.venv/bin/pip install -q --no-cache-dir --disable-pip-version-check -r ocr-service/requirements-chat.txt
sudo tee /etc/systemd/system/swasthya-ai.service >/dev/null <<UNIT
[Unit]
Description=SwasthyaQueue AI service
After=network.target
ConditionPathExists=$APP/ocr-service/.env

[Service]
User=ec2-user
WorkingDirectory=$APP/ocr-service
ExecStart=$APP/ocr-service/.venv/bin/uvicorn main:app --host 127.0.0.1 --port 5000
Restart=on-failure
RestartSec=10
MemoryMax=350M

[Install]
WantedBy=multi-user.target
UNIT
sudo systemctl daemon-reload
sudo systemctl enable -q swasthya-ai

# --- switch over ---
healthy() {
  for _ in $(seq 1 45); do
    systemctl is-active -q swasthya && curl -sf localhost:8080/api/departments >/dev/null && return 0
    sleep 2
  done
  return 1
}
sudo cp -r "$WEB" "$BACKUP/html"
sudo systemctl stop swasthya
# A backend started by hand would keep port 8080 and hide every new version.
pkill -f 'java -jar .*backend-0.0.1-SNAPSHOT.jar' || true
sleep 3
mkdir -p "$(dirname "$JAR")"
if [ -f "$JAR" ]; then mv "$JAR" "$BACKUP/app.jar"; fi
mv ~/release/app.jar "$JAR"
sudo systemctl start swasthya

if ! healthy; then
  echo "New backend did not start. Restoring the old one."
  sudo journalctl -u swasthya -n 40 --no-pager | grep -E 'ERROR|Caused|FAILED|Description' -A3 | cut -c1-300 || true
  sudo systemctl stop swasthya
  cp "$BACKUP/app.jar" "$JAR"; cp -p "$BACKUP/application-ec2.properties" "$PROPS"
  sudo systemctl start swasthya
  exit 1
fi
sudo rm -rf "${WEB:?}"/*
sudo tar -C "$WEB" -xzf ~/release/web.tgz
rm -rf ~/release
sudo systemctl restart swasthya-ai
echo "Deployed $(git log --oneline -1). Backup: $BACKUP"
[ -f ocr-service/.env ] || echo "Chatbot is off: create ocr-service/.env with GROQ_API_KEY, then: sudo systemctl start swasthya-ai"
