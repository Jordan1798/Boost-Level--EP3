#!/usr/bin/env bash
set -euo pipefail

# Instalar como /etc/letsencrypt/renewal-hooks/deploy/reload-nginx.sh.
# Certbot ejecuta este hook después de emitir/renovar y copiar el certificado.
/usr/sbin/nginx -t
/usr/bin/systemctl reload nginx
echo "OK: Nginx recargado luego de renovar el certificado."
