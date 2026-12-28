#!/bin/bash

set -euo pipefail
cd "$(dirname "$0")/.."

docker compose -f compose.prod.yaml run --rm -T certbot renew --quiet
docker compose -f compose.prod.yaml exec -T nginx nginx -s reload


