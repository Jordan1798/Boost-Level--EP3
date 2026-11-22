const ACCESS_TOKEN_KEY = 'boostLevel:auth:accessToken:v1'
const REFRESH_TOKEN_KEY = 'boostLevel:auth:refreshToken:v1'

function storage() {
  return typeof window === 'undefined' ? null : window.sessionStorage
}

export function leerAccessToken() {
  return storage()?.getItem(ACCESS_TOKEN_KEY) || null
}

export function leerRefreshToken() {
  return storage()?.getItem(REFRESH_TOKEN_KEY) || null
}

export function guardarTokens({ accessToken, refreshToken }) {
  const target = storage()
  if (!target || !accessToken || !refreshToken) return
  target.setItem(ACCESS_TOKEN_KEY, accessToken)
  target.setItem(REFRESH_TOKEN_KEY, refreshToken)
}

export function limpiarTokens() {
  const target = storage()
  target?.removeItem(ACCESS_TOKEN_KEY)
  target?.removeItem(REFRESH_TOKEN_KEY)
}
