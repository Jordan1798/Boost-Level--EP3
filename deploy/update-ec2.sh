#!/usr/bin/env bash
set -euo pipefail

REPO_DIR="${BOOSTLEVEL_REPO_DIR:-/home/ubuntu/Boost-Level--EP3}"
BACKEND_DIR=/opt/boost-level
WEB_DIR=/var/www/boost-level-ep3
PUBLIC_URL="${BOOSTLEVEL_PUBLIC_URL:-https://23.21.222.209}"

[[ "$(id -un)" == ubuntu ]] || { echo 'Ejecuta este script como ubuntu, sin sudo.' >&2; exit 1; }
[[ -d "$REPO_DIR/.git" ]] || { echo "No existe el clon Git esperado: $REPO_DIR" >&2; exit 1; }
cd "$REPO_DIR"
[[ "$(git branch --show-current)" == main ]] || { echo 'El checkout debe estar en main.' >&2; exit 1; }
[[ -z "$(git status --porcelain)" ]] || { echo 'El árbol Git tiene cambios locales; se cancela para preservarlos.' >&2; exit 1; }
[[ "$(java -version 2>&1 | sed -nE '1s/.*version \"([0-9]+).*/\1/p')" == 21 ]] || { echo 'Se requiere Java 21.' >&2; exit 1; }
[[ "$(node --version)" == v24.* ]] || { echo 'Se requiere Node.js 24.x.' >&2; exit 1; }
[[ "$(npm --version)" == 11.* ]] || { echo 'Se requiere npm 11.x.' >&2; exit 1; }
NGINX_CONFIG="$(sudo nginx -T 2>/dev/null)"
if ! grep -Eq 'client_max_body_size[[:space:]]+([6-9]|[1-9][0-9]+)(\.[0-9]+)?m;' <<<"$NGINX_CONFIG"; then
  echo 'Nginx debe permitir al menos 6 MB para multipart (client_max_body_size 6m;).' >&2
  exit 1
fi

git pull --ff-only origin main
RELEASE="$(date -u +%Y%m%d-%H%M%S)-$(git rev-parse --short HEAD)"
export MAVEN_OPTS="${MAVEN_OPTS:--Xms128m -Xmx1536m}"
(
  cd "$REPO_DIR/backend"
  bash ./mvnw clean package
)
(
  cd "$REPO_DIR/frontend"
  npm ci
  npm run test:ejecutar
  VITE_API_BASE_URL=/api/v1 npm run build
)

JAR="$(find "$REPO_DIR/backend/target" -maxdepth 1 -type f -name 'backend-*.jar' ! -name '*.original' -print -quit)"
[[ -n "$JAR" && -s "$JAR" ]] || { echo 'No se encontró el JAR de aplicación.' >&2; exit 1; }
[[ -s "$REPO_DIR/frontend/dist/index.html" ]] || { echo 'No se encontró el build del frontend.' >&2; exit 1; }

sudo test -r /etc/boost-level/backend.env
sudo systemctl is-enabled --quiet boost-level
sudo test -d "$WEB_DIR"
TMP_WEB="$(mktemp -d /tmp/boost-level-web.XXXXXX)"
trap 'rm -rf "$TMP_WEB"' EXIT
cp -a "$REPO_DIR/frontend/dist/." "$TMP_WEB/"

JAR_NEXT="$BACKEND_DIR/backend.jar.next"
JAR_PREVIOUS="$BACKEND_DIR/backend.jar.previous"
WEB_NEXT="$WEB_DIR.next"
WEB_PREVIOUS="$WEB_DIR.previous"

sudo install -o root -g boostlevel -m 0640 "$JAR" "$JAR_NEXT"
sudo rm -f "$JAR_PREVIOUS"
sudo cp -a "$BACKEND_DIR/backend.jar" "$JAR_PREVIOUS"
sudo mv -f "$JAR_NEXT" "$BACKEND_DIR/backend.jar"
if ! sudo systemctl restart boost-level; then
  echo 'No inició la nueva versión; se restaura el JAR previo.' >&2
  sudo cp -a "$JAR_PREVIOUS" "$BACKEND_DIR/backend.jar"
  sudo systemctl restart boost-level || true
  exit 1
fi

backend_ready=false
for _ in $(seq 1 30); do
  if sudo systemctl is-active --quiet boost-level && curl -fsS --max-time 3 http://127.0.0.1:8080/api/v1/productos >/dev/null; then
    backend_ready=true
    break
  fi
  sleep 2
done
if [[ "$backend_ready" != true ]]; then
  echo 'El backend nuevo no respondió; se restaura el JAR previo.' >&2
  sudo cp -a "$JAR_PREVIOUS" "$BACKEND_DIR/backend.jar"
  sudo systemctl restart boost-level || true
  exit 1
fi

sudo rm -rf "$WEB_NEXT"
sudo install -d -o root -g www-data -m 0755 "$WEB_NEXT"
sudo cp -a "$TMP_WEB/." "$WEB_NEXT/"
sudo chown -R root:www-data "$WEB_NEXT"
sudo find "$WEB_NEXT" -type d -exec chmod 0755 {} +
sudo find "$WEB_NEXT" -type f -exec chmod 0644 {} +
sudo rm -rf "$WEB_PREVIOUS"
sudo mv "$WEB_DIR" "$WEB_PREVIOUS"
if ! sudo mv "$WEB_NEXT" "$WEB_DIR"; then
  sudo mv "$WEB_PREVIOUS" "$WEB_DIR" || true
  sudo cp -a "$JAR_PREVIOUS" "$BACKEND_DIR/backend.jar"
  sudo systemctl restart boost-level || true
  exit 1
fi

if ! sudo nginx -t \
  || ! curl -fsS --max-time 15 "$PUBLIC_URL/" -o /dev/null \
  || ! curl -fsS --max-time 15 "$PUBLIC_URL/api/v1/productos" -o /dev/null \
  || ! curl -fsS --max-time 15 "$PUBLIC_URL/swagger-ui/index.html" -o "$TMP_WEB/swagger-ui.html" \
  || ! grep -qi '<html' "$TMP_WEB/swagger-ui.html" \
  || ! curl -fsS --max-time 15 "$PUBLIC_URL/v3/api-docs" -o "$TMP_WEB/api-docs.json" \
  || ! python3 -c 'import json,sys; d=json.load(open(sys.argv[1], encoding="utf-8")); assert "openapi" in d and "paths" in d' "$TMP_WEB/api-docs.json"; then
  echo 'La comprobación pública (incluido Swagger/OpenAPI) falló; se restaura el frontend previo y el JAR.' >&2
  sudo rm -rf "$WEB_DIR"
  sudo mv "$WEB_PREVIOUS" "$WEB_DIR"
  sudo cp -a "$JAR_PREVIOUS" "$BACKEND_DIR/backend.jar"
  sudo systemctl restart boost-level || true
  exit 1
fi

echo "Release $RELEASE quedó activa. Se conserva un respaldo anterior del JAR y del frontend."
echo 'No se ejecutaron migraciones; FLYWAY_ENABLED debe seguir false.'
