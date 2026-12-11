package cl.aleyleo.dao
import androidx.room.*
import cl.aleyleo.model.*
import kotlinx.coroutines.flow.Flow
@Dao
interface PedidoDao {
 @Upsert suspend fun guardarRemotos(pedidos: List<Pedido>)
 @Upsert suspend fun guardarDetallesRemotos(detalles: List<PedidoDetalle>)

 @Query("SELECT EXISTS(SELECT 1 FROM pedido_detalle d JOIN pedido p ON p.id = d.pedidoId WHERE d.productoId = :productoId AND p.estado != :finalizada)")
 suspend fun productoConSolicitudesPendientes(productoId: Int, finalizada: String): Boolean
 @Insert suspend fun pedidoAlmacenar(pedido: Pedido): Long
 @Insert suspend fun detallesAlmacenar(detalles: List<PedidoDetalle>)
 @Query("SELECT * FROM pedido WHERE usuarioId = :usuarioId ORDER BY fecha DESC") fun pedidosListar(usuarioId: Int): Flow<List<Pedido>>
 @Query("SELECT * FROM pedido_detalle WHERE pedidoId = :pedidoId") fun detallesListar(pedidoId: Int): Flow<List<PedidoDetalle>>
 @Query("SELECT p.*, u.nombre AS clienteNombre, u.mail AS clienteMail, (SELECT COALESCE(SUM(d.cantidad),0) FROM pedido_detalle d WHERE d.pedidoId = p.id) AS unidades FROM pedido p JOIN usuario u ON u.id = p.usuarioId ORDER BY p.fecha DESC, p.id DESC")
 fun pedidosConsolidados(): Flow<List<PedidoResumen>>
 @Query("SELECT * FROM pedido WHERE id = :id LIMIT 1") suspend fun pedidoObtener(id: Int): Pedido?
 @Query("UPDATE pedido SET estado = :nuevo WHERE id = :id AND estado = :anterior")
 suspend fun estadoActualizar(id: Int, anterior: String, nuevo: String): Int
 @Query("SELECT d.* FROM pedido_detalle d JOIN pedido p ON d.pedidoId = p.id WHERE d.pedidoId = :pedidoId AND p.usuarioId = :usuarioId")
 fun detallesCliente(usuarioId: Int, pedidoId: Int): Flow<List<PedidoDetalle>>
}

