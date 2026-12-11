package cl.aleyleo.repository
import androidx.room.withTransaction
import cl.aleyleo.database.*
import cl.aleyleo.model.*
class TiendaRepository(private val db: AppDatabase) {
 val productos = db.productoDao().productosListar()
 suspend fun iniciar() = cl.aleyleo.network.Conexion.sincronizar()
 suspend fun resolverCodigo(contenido: String): Producto {
  val id = CodigoProducto.obtenerId(contenido) ?: error("Este QR no corresponde a un producto de Ale y Leo.")
  return cl.aleyleo.network.Conexion.resolver(id)
 }
 fun favoritos(id: Int) = db.favoritoDao().favoritosListar(id)
 fun carro(id: Int) = db.carroDao().carroListar(id)
 fun pedidos(id: Int) = db.pedidoDao().pedidosListar(id)
 fun detalles(usuarioId: Int, id: Int) = db.pedidoDao().detallesCliente(usuarioId,id)
 suspend fun favorito(usuarioId: Int, productoId: Int, existe: Boolean) {
  if (existe) db.favoritoDao().favoritoEliminar(usuarioId,productoId)
  else db.favoritoDao().favoritoAlmacenar(Favorito(usuarioId,productoId))
 }
 suspend fun cantidad(usuarioId: Int, producto: Producto, cambio: Int) = db.withTransaction {
  val actual = db.carroDao().carroObtener(usuarioId).find { it.productoId == producto.id }?.cantidad ?: 0
  val nueva = actual + cambio
  require(nueva <= minOf(producto.stock,100)) { "No hay más unidades disponibles." }
  if (nueva <= 0) db.carroDao().carroEliminar(usuarioId,producto.id)
  else db.carroDao().carroGuardar(CarroItem(usuarioId,producto.id,nueva))
 }
 suspend fun quitar(usuarioId: Int, productoId: Int) = db.carroDao().carroEliminar(usuarioId,productoId)
 // Cabecera, detalles, stock y vaciado se confirman juntos o se revierten juntos.
 suspend fun confirmar(usuarioId: Int,direccion: String,notas: String): Int = cl.aleyleo.network.Conexion.confirmar(usuarioId,direccion,notas)
}
