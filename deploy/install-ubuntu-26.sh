#!/usr/bin/env bash
set -euo pipefail

# Preparación reproducible para la imagen real Ubuntu 26.04 x86_64.
# Es un script operativo: revisar la guía y respaldar la configuración antes
# de ejecutarlo en una instancia existente. No toca Supabase ni crea usuarios
# de aplicación.
if [[ "$(id -u)" -ne 0 ]]; then
  echo 'Ejecuta con sudo: sudo bash deploy/install-ubuntu-26.sh' >&2
  exit 1
fi
. /etc/os-release
[[ "${ID:-}" == ubuntu && "${VERSION_ID:-}" == 26.04 ]] || {
  echo "Se requiere Ubuntu 26.04; encontrado ${PRETTY_NAME:-desconocido}." >&2
  exit 1
}
[[ "$(dpkg --print-architecture)" == amd64 ]] || {
  echo 'Se requiere arquitectura amd64/x86_64.' >&2
  exit 1
}

DEPLOY_DIR="$(cd -- "$(dirname -- "${BASH_SOURCE[0]}")" && pwd)"
NODE_VERSION=24.22.2
NODE_ARCHIVE="node-v${NODE_VERSION}-linux-x64.tar.xz"
NODE_BASE="https://nodejs.org/dist/v${NODE_VERSION}"

export DEBIAN_FRONTEND=noninteractive
apt-get update
apt-get install -y openjdk-21-jre-headless nginx git curl ca-certificates xz-utils snapd rsync

JAVA_MAJOR="$(java -version 2>&1 | sed -nE 's/.*version \"([0-9]+).*/\1/p' | head -n1)"
[[ "$JAVA_MAJOR" == 21 ]] || { echo 'OpenJDK 21 no quedó como java activo.' >&2; java -version >&2; exit 1; }

tmp="$(mktemp -d)"
trap 'rm -rf "$tmp"' EXIT
curl -fsSLo "$tmp/$NODE_ARCHIVE" "$NODE_BASE/$NODE_ARCHIVE"
curl -fsSLo "$tmp/SHASUMS256.txt" "$NODE_BASE/SHASUMS256.txt"
grep -F " $NODE_ARCHIVE" "$tmp/SHASUMS256.txt" | (cd "$tmp" && sha256sum -c -)
tar -xJf "$tmp/$NODE_ARCHIVE" -C /opt
ln -sfn "/opt/node-v${NODE_VERSION}-linux-x64/bin/node" /usr/local/bin/node
ln -sfn "/opt/node-v${NODE_VERSION}-linux-x64/bin/npm" /usr/local/bin/npm
ln -sfn "/opt/node-v${NODE_VERSION}-linux-x64/bin/npx" /usr/local/bin/npx
[[ "$(node --version)" == "v${NODE_VERSION}" ]] || { echo 'Node.js no coincide con la versión fijada.' >&2; exit 1; }

systemctl enable --now snapd.socket
if ! command -v certbot >/dev/null 2>&1; then
  snap install --classic certbot
fi
ln -sfn /snap/bin/certbot /usr/local/bin/certbot
CERTBOT_VERSION="$(certbot --version | awk '{print $2}')"
python3 -c 'import sys; assert tuple(map(int, sys.argv[1].split(".")[:2])) >= (5, 4)' "$CERTBOT_VERSION" || {
  echo 'Se requiere Certbot 5.4 o superior para el flujo de certificados de IP.' >&2
  certbot --version >&2
  exit 1
}

if ! getent group boostlevel >/dev/null; then groupadd --system boostlevel; fi
if ! id boostlevel >/dev/null 2>&1; then
  useradd --system --gid boostlevel --home-dir /nonexistent --no-create-home --shell /usr/sbin/nologin boostlevel
fi
install -d -o root -g root -m 0755 /opt/boost-level
install -d -o root -g boostlevel -m 0750 /etc/boost-level
install -d -o root -g www-data -m 0755 /var/www/boost-level-ep3
install -d -o root -g root -m 0755 /etc/nginx/snippets
install -d -o root -g root -m 0755 /etc/boost-level/examples
install -d -o root -g root -m 0755 /etc/letsencrypt/renewal-hooks/deploy

if [[ ! -e /etc/boost-level/backend.env.example ]]; then
  install -o root -g boostlevel -m 0640 "$DEPLOY_DIR/backend.env.example" /etc/boost-level/backend.env.example
  echo 'Se dejó backend.env.example. Completa backend.env fuera de Git antes de activar Spring Boot.'
fi
install -o root -g root -m 0644 "$DEPLOY_DIR/systemd/boost-level.service" /etc/systemd/system/boost-level.service
install -o root -g root -m 0644 "$DEPLOY_DIR/nginx/swagger-proxy-snippet.conf" /etc/nginx/snippets/boost-level-swagger-proxy.conf
install -o root -g root -m 0644 "$DEPLOY_DIR/nginx/boost-level-ep3.conf.example" /etc/boost-level/examples/boost-level-ep3.conf.example
install -o root -g root -m 0755 "$DEPLOY_DIR/certbot/reload-nginx.sh" /etc/letsencrypt/renewal-hooks/deploy/reload-nginx.sh

systemctl daemon-reload
systemctl enable --now nginx
nginx -t
echo 'Dependencias y plantillas instaladas. El instalador no reemplaza sitios Nginx existentes ni inicia el backend.'
echo 'Configura /etc/boost-level/backend.env y revisa systemd/Nginx antes de habilitar el servicio.'
