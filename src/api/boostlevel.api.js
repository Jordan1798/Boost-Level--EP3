import { http } from './http.js'
import { guardarTokens, limpiarTokens } from './session.tokens.js'

export const boostLevelApi = {
  async listarCategorias() {
    return (await http.get('/categorias')).data
  },
  async obtenerCategoria(id) {
    return (await http.get(`/categorias/${encodeURIComponent(id)}`)).data
  },
  async listarProductos(categoriaId) {
    return (await http.get('/productos', { params: categoriaId ? { categoriaId } : {} })).data
  },
  async obtenerProducto(id) {
    return (await http.get(`/productos/${encodeURIComponent(id)}`)).data
  },
  async registrar(datos) {
    return (await http.post('/auth/registro', datos)).data
  },
  async login(correo, password) {
    const { data } = await http.post('/auth/login', { correo, password })
    guardarTokens(data)
    return data
  },
  async logout() {
    try {
      await http.post('/auth/logout')
    } finally {
      limpiarTokens()
    }
  },
  async cambiarPassword(datos) {
    return http.patch('/auth/password', datos)
  },
  async comprar(datos) {
    return (await http.post('/compras', datos)).data
  },
  async listarMisCompras() {
    return (await http.get('/compras/mias')).data
  },
}
