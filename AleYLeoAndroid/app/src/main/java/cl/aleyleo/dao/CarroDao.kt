package cl.aleyleo.dao
import androidx.room.*
import cl.aleyleo.model.*
import kotlinx.coroutines.flow.Flow
@Dao
interface CarroDao {
 @Query("SELECT p.id AS productoId, p.nombre, p.precio, p.stock, c.cantidad FROM carro c JOIN producto p ON p.id = c.productoId WHERE c.usuarioId = :usuarioId")
 fun carroListar(usuarioId: Int): Flow<List<LineaCarro>>
 @Query("SELECT p.id AS productoId, p.nombre, p.precio, p.stock, c.cantidad FROM carro c JOIN producto p ON p.id = c.productoId WHERE c.usuarioId = :usuarioId")
 suspend fun carroObtener(usuarioId: Int): List<LineaCarro>
 @Insert(onConflict = OnConflictStrategy.REPLACE) suspend fun carroGuardar(item: CarroItem)
 @Query("DELETE FROM carro WHERE usuarioId = :usuarioId AND productoId = :productoId") suspend fun carroEliminar(usuarioId: Int, productoId: Int)
 @Query("DELETE FROM carro WHERE usuarioId = :usuarioId") suspend fun carroVaciar(usuarioId: Int)
 @Query("DELETE FROM carro WHERE productoId = :productoId") suspend fun eliminarPorProducto(productoId: Int)
}
