#!/usr/bin/env bash
# Update the live EC2 server to origin/main. Run on the server:  bash deploy/ec2.sh
# Everything is built before the running site is touched, and the old version is backed up.
set -euo pipefail

APP=/home/ec2-user/SwasthyaQueue
WEB=/usr/share/nginx/html
BACKUP=/home/ec2-user/backups/$(date +%Y%m%d-%H%M%S)
JAR=backend/target/backend-0.0.1-SNAPSHOT.jar

cd "$APP"
mkdir -p "$BACKUP"; chmod 700 "$BACKUP"
for f in .env backend/.env ocr-service/.env; do
  if [ -f "$f" ]; then cp --parents -p "$f" "$BACKUP/"; fi
done
if [ -f "$JAR" ]; then cp "$JAR" "$BACKUP/"; fi
sudo cp -r "$WEB" "$BACKUP/html"

if [ ! -f ocr-service/.env ] || ! grep -q '^GROQ_API_KEY=.' ocr-service/.env; then
  echo "Create ocr-service/.env with GROQ_API_KEY=... first, then run this again."; exit 1
fi

# The git history was rewritten, so 'git pull' cannot be used. .env used to be tracked: put it back.
git fetch origin
git diff > "$BACKUP/local-changes.patch"
git reset --hard origin/main
if [ -d "$BACKUP/backend" ] || [ -f "$BACKUP/.env" ]; then
  for f in .env backend/.env; do if [ -f "$BACKUP/$f" ]; then cp -p "$BACKUP/$f" "$f"; fi; done
fi

(cd backend && bash ./mvnw -B -q clean package -DskipTests)
(cd frontend && npm ci --no-audit --no-fund && NODE_OPTIONS="--max-old-space-size=512" npx ng build --configuration=production)

# langgraph needs Python 3.10+, Amazon Linux ships 3.9
command -v python3.11 >/dev/null || sudo dnf install -y python3.11
[ -d ocr-service/.venv ] || python3.11 -m venv ocr-service/.venv
ocr-service/.venv/bin/pip install -q -r ocr-service/requirements-chat.txt

sudo tee /etc/systemd/system/swasthya-ai.service >/dev/null <<UNIT
[Unit]
Description=SwasthyaQueue AI service
After=network.target

[Service]
User=ec2-user
WorkingDirectory=$APP/ocr-service
ExecStart=$APP/ocr-service/.venv/bin/uvicorn main:app --host 127.0.0.1 --port 5000
Restart=on-failure
MemoryMax=350M

[Install]
WantedBy=multi-user.target
UNIT
sudo systemctl daemon-reload
sudo systemctl enable swasthya-ai
sudo systemctl restart swasthya-ai swasthya

sudo rm -rf "${WEB:?}"/*
sudo cp -r frontend/dist/frontend/browser/* "$WEB/"

for i in $(seq 1 45); do
  curl -sf localhost:8080/api/departments >/dev/null && curl -sf localhost:5000/health >/dev/null && break
  sleep 2
done
echo "departments: $(curl -s -o /dev/null -w '%{http_code}' localhost/api/departments)"
echo "chat: $(curl -s -m 60 -X POST localhost/api/chat -H 'Content-Type: application/json' -d '{"message":"Which departments are available?"}')"
echo "Backup of the old version: $BACKUP"
