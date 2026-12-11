package cl.aleyleo.dao
import androidx.room.*
import cl.aleyleo.model.Producto
import cl.aleyleo.model.EstadoCatalogo
import kotlinx.coroutines.flow.Flow
@Dao
interface ProductoDao {
 @Upsert suspend fun guardarRemotos(productos: List<Producto>)
 @Query("SELECT id FROM producto") suspend fun ids(): List<Int>

 @Query("SELECT * FROM producto ORDER BY id") fun productosListar(): Flow<List<Producto>>
 @Insert(onConflict = OnConflictStrategy.IGNORE) suspend fun productosAlmacenar(productos: List<Producto>)
 @Query("UPDATE producto SET stock = stock - :cantidad WHERE id = :id AND stock >= :cantidad")
 suspend fun descontarStock(id: Int, cantidad: Int): Int
 @Query("UPDATE producto SET nombre = :nombre, descripcion = :descripcion, material = :material WHERE id = :id")
 suspend fun actualizarFicha(id: Int, nombre: String, descripcion: String, material: String)
 @Query("SELECT * FROM producto WHERE id = :id LIMIT 1") suspend fun productoObtener(id: Int): Producto?
 @Insert suspend fun productoAlmacenar(producto: Producto): Long
 @Update suspend fun productoActualizar(producto: Producto): Int
 @Query("DELETE FROM producto WHERE id = :id") suspend fun productoEliminar(id: Int): Int
 @Query("SELECT EXISTS(SELECT 1 FROM estado_catalogo WHERE id = 1)") suspend fun catalogoInicializado(): Boolean
 @Insert(onConflict = OnConflictStrategy.IGNORE) suspend fun marcarCatalogoInicializado(estado: EstadoCatalogo)
}

