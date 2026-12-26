#!/usr/bin/env bash
# Deploy to EC2 from your own computer (Git Bash):
#   bash deploy/ec2.sh path/to/key.pem [host]
# Push your commits first. Builds here, because the server has little RAM and disk.
set -euo pipefail
KEY=${1:?usage: deploy/ec2.sh key.pem [host]}
HOST=ec2-user@${2:-65.0.99.240}
SSH=(ssh -i "$KEY" -o IdentitiesOnly=yes)
cd "$(dirname "$0")/.."

if [ -z "${SKIP_BUILD:-}" ]; then
  (cd backend && ./mvnw -B -q clean package -Dtest='*ServiceTest')
  (cd frontend && npx ng build --configuration=production)
fi

"${SSH[@]}" "$HOST" 'rm -rf ~/release && mkdir -p ~/release'
tar -C frontend/dist/frontend/browser -czf - . | "${SSH[@]}" "$HOST" 'cat > ~/release/web.tgz'
scp -q -i "$KEY" -o IdentitiesOnly=yes backend/target/backend-0.0.1-SNAPSHOT.jar "$HOST:release/app.jar"
"${SSH[@]}" "$HOST" 'bash -s' < deploy/ec2-remote.sh
