#!/usr/bin/env bash
set -euo pipefail

PUBLIC_URL="${1:-https://23.21.222.209}"
TMP_CHECK="$(mktemp -d /tmp/boost-level-check.XXXXXX)"
trap 'rm -rf "$TMP_CHECK"' EXIT
sudo systemctl is-active --quiet boost-level
sudo systemctl is-enabled --quiet boost-level
sudo nginx -t
NGINX_CONFIG="$(sudo nginx -T 2>/dev/null)"
if ! grep -Eq 'client_max_body_size[[:space:]]+([6-9]|[1-9][0-9]+)(\.[0-9]+)?m;' <<<"$NGINX_CONFIG"; then
  echo 'ERROR: Nginx debe permitir al menos 6 MB para multipart (client_max_body_size 6m;).' >&2
  exit 1
fi
curl -fsS --max-time 10 http://127.0.0.1:8080/api/v1/productos >/dev/null
curl -fsS --max-time 15 "$PUBLIC_URL/" >/dev/null
curl -fsS --max-time 15 "$PUBLIC_URL/api/v1/productos" >/dev/null
curl -fsS --max-time 15 "$PUBLIC_URL/swagger-ui/index.html" -o "$TMP_CHECK/swagger-ui.html"
grep -qi '<html' "$TMP_CHECK/swagger-ui.html"
curl -fsS --max-time 15 "$PUBLIC_URL/v3/api-docs" -o "$TMP_CHECK/api-docs.json"
python3 -c 'import json,sys; d=json.load(open(sys.argv[1], encoding="utf-8")); assert "openapi" in d and "paths" in d' "$TMP_CHECK/api-docs.json"
printf 'OK: systemd, Nginx, API local/pública, React y Swagger en %s\n' "$PUBLIC_URL"
