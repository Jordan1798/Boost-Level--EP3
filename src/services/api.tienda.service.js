import { carritoReducer } from '../domain/carrito.reducer.js'
import { boostLevelApi } from '../api/boostlevel.api.js'
import { mapearVenta } from '../api/mappers.js'
import { mensajeApi } from '../api/http.js'

const resultadoError = (error) => {
  const apiError = mensajeApi(error)
  const codigo = apiError.status === 402 ? 'PAGO_RECHAZADO'
    : apiError.status === 409 ? 'CONFLICTO'
      : apiError.status === 401 ? 'ACCESO_DENEGADO'
        : apiError.status === 403 ? 'PERMISOS_INSUFICIENTES' : 'ERROR_API'
  return { ok: false, error: { ...apiError, codigo } }
}

export function crearServiciosApi(repo) {
  return {
    carrito(accion) {
      try {
        const estado = repo.actualizar((anterior) => ({
          ...anterior,
          carrito: carritoReducer(anterior.carrito, {
            ...accion,
            producto: anterior.productos.find((producto) => producto.id === accion.productoId),
          }),
        }))
        return { ok: true, data: estado }
      } catch (error) {
        return { ok: false, error: { codigo: error.codigo || 'ERROR_CARRITO', mensaje: error.message, campos: {} } }
      }
    },
    async confirmarCompra(solicitud) {
      try {
        const venta = mapearVenta(await boostLevelApi.comprar(solicitud))
        repo.actualizar((estado) => ({ ...estado, carrito: [] }))
        return { ok: true, data: venta }
      } catch (error) {
        return resultadoError(error)
      }
    },
  }
}
