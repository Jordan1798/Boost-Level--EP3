#!/usr/bin/env bash
set -euo pipefail

command -v certbot >/dev/null || { echo 'No se encuentra Certbot.' >&2; exit 1; }
certbot --version
certbot certificates
systemctl list-timers --all | grep -i certbot || {
  echo 'No se encontró un timer de Certbot; revisa la tarea de renovación instalada.' >&2
  exit 1
}
certbot renew --dry-run --run-deploy-hooks
echo 'OK: timer localizado, simulación completada y deploy hook ejecutado si el dry-run pasó.'
