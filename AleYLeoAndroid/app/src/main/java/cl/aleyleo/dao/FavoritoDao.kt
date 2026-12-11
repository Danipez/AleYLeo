package cl.aleyleo.dao
import androidx.room.*
import cl.aleyleo.model.Favorito
import kotlinx.coroutines.flow.Flow
@Dao
interface FavoritoDao {
 @Query("SELECT productoId FROM favorito WHERE usuarioId = :usuarioId") fun favoritosListar(usuarioId: Int): Flow<List<Int>>
 @Insert(onConflict = OnConflictStrategy.IGNORE) suspend fun favoritoAlmacenar(favorito: Favorito)
 @Query("DELETE FROM favorito WHERE usuarioId = :usuarioId AND productoId = :productoId") suspend fun favoritoEliminar(usuarioId: Int, productoId: Int)
 @Query("DELETE FROM favorito WHERE productoId = :productoId") suspend fun eliminarPorProducto(productoId: Int)
}
