#!/bin/bash
set -e

ENV=${1:-dev}
DEPLOY_DIR="/opt/guitartech/$ENV"

echo "Deploying $ENV environment..."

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

# Determine port based on environment
case $ENV in
  dev) PORT=8080 ;;
  stage) PORT=8081 ;;
  prod) PORT=8082 ;;
  *) echo "Unknown environment: $ENV"; exit 1 ;;
esac

while [ $ATTEMPT -lt $MAX_ATTEMPTS ]; do
  if curl -f http://localhost:$PORT/actuator/health > /dev/null 2>&1; then
    echo "Application is healthy"
    break
  fi
  ATTEMPT=$((ATTEMPT + 1))
  sleep 1
done

if [ $ATTEMPT -eq $MAX_ATTEMPTS ]; then
  echo "Warning: Application health check timed out after $MAX_ATTEMPTS seconds"
fi

echo "Deploy to $ENV complete!"
