package cl.aleyleo.repository
import cl.aleyleo.database.AppDatabase
import cl.aleyleo.model.*
import cl.aleyleo.network.Conexion
import kotlinx.coroutines.flow.*
class PropietariaRepository(private val db: AppDatabase) {
 private suspend fun validar(id: Int) { require(db.usuarioDao().usuarioPorId(id)?.rol == Roles.PROPIETARIA && Conexion.cuenta?.id == id) { "Acceso exclusivo para la propietaria." } }
 fun productos(id: Int): Flow<List<Producto>> = flow { validar(id);emitAll(db.productoDao().productosListar()) }
 suspend fun guardarProducto(id: Int,p: Producto): Int { validar(id);return Conexion.guardar(p) }
 suspend fun eliminarProducto(id: Int,productoId: Int) { validar(id);Conexion.eliminar(productoId) }
 fun pedidos(id: Int): Flow<List<PedidoResumen>> = flow { validar(id);emitAll(db.pedidoDao().pedidosConsolidados()) }
 fun detalles(id: Int,pedidoId: Int): Flow<List<PedidoDetalle>> = flow { validar(id);emitAll(db.pedidoDao().detallesListar(pedidoId)) }
 suspend fun avanzar(id: Int,pedidoId: Int) { validar(id);val p=db.pedidoDao().pedidoObtener(pedidoId) ?: error("Solicitud no disponible");Conexion.avanzar(pedidoId,EstadosPedido.siguiente(p.estado) ?: error("La solicitud ya está finalizada.")) }
}
