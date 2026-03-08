#!/bin/bash
set -e

DEPLOY_DIR="/opt/guitartech/app"

echo "Deploying production environment..."

if [ ! -d "$DEPLOY_DIR" ]; then
  echo "Error: $DEPLOY_DIR does not exist"
  exit 1
fi

cd "$DEPLOY_DIR"

echo "Pulling latest image..."
docker compose pull

echo "Starting services..."
docker compose up -d --remove-orphans

echo "Waiting for application health check..."
MAX_ATTEMPTS=60
ATTEMPT=0

while [ $ATTEMPT -lt $MAX_ATTEMPTS ]; do
  if curl -f http://localhost:8080/actuator/health > /dev/null 2>&1; then
    echo "Application is healthy"
    break
  fi
  ATTEMPT=$((ATTEMPT + 1))
  sleep 1
done

if [ $ATTEMPT -eq $MAX_ATTEMPTS ]; then
  echo "Warning: Application health check timed out after $MAX_ATTEMPTS seconds"
fi

echo "Deployment complete!"
