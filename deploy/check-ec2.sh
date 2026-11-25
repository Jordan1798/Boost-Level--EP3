#!/usr/bin/env bash
set -euo pipefail

PUBLIC_URL="${1:-https://23.21.222.209}"
sudo systemctl is-active --quiet boost-level
sudo systemctl is-enabled --quiet boost-level
sudo nginx -t
if ! sudo nginx -T 2>/dev/null | grep -Eq 'client_max_body_size[[:space:]]+([6-9]|[1-9][0-9]+)(\.[0-9]+)?m;'; then
  echo 'ERROR: Nginx debe permitir al menos 6 MB para multipart (client_max_body_size 6m;).' >&2
  exit 1
fi
curl -fsS --max-time 10 http://127.0.0.1:8080/api/v1/productos >/dev/null
curl -fsS --max-time 15 "$PUBLIC_URL/" >/dev/null
curl -fsS --max-time 15 "$PUBLIC_URL/api/v1/productos" >/dev/null
curl -fsS --max-time 15 "$PUBLIC_URL/swagger-ui/index.html" | grep -qi '<html'
curl -fsS --max-time 15 "$PUBLIC_URL/v3/api-docs" | python3 -c 'import json,sys; d=json.load(sys.stdin); assert "openapi" in d and "paths" in d'
printf 'OK: systemd, Nginx, API local/pública, React y Swagger en %s\n' "$PUBLIC_URL"
