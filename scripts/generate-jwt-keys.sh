#!/usr/bin/env bash
set -euo pipefail

SCRIPT_DIR="$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)"
ROOT_DIR="$(cd "${SCRIPT_DIR}/.." && pwd)"
AUTH_JWT_DIR="${ROOT_DIR}/backend/service-auth/src/main/resources/jwt"
GATEWAY_JWT_DIR="${ROOT_DIR}/backend/api-gateway/src/main/resources/jwt"

mkdir -p "${AUTH_JWT_DIR}" "${GATEWAY_JWT_DIR}"

openssl genrsa -out "${AUTH_JWT_DIR}/private.pem" 2048
openssl rsa -in "${AUTH_JWT_DIR}/private.pem" -pubout -out "${AUTH_JWT_DIR}/public.key"

cp "${AUTH_JWT_DIR}/public.key" "${GATEWAY_JWT_DIR}/public.key"

chmod 600 "${AUTH_JWT_DIR}/private.pem"
chmod 644 "${AUTH_JWT_DIR}/public.key" "${GATEWAY_JWT_DIR}/public.key"

echo "Generated RSA key pair in ${AUTH_JWT_DIR}"
echo "  - private.pem (keep secret, auth service only)"
echo "  - public.key (copied to api-gateway)"
