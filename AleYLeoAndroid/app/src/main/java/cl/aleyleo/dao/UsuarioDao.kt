package cl.aleyleo.dao
import androidx.room.*
import cl.aleyleo.model.Usuario
@Dao
interface UsuarioDao {
 @Upsert suspend fun guardarRemoto(usuario: Usuario)

 @Insert suspend fun usuarioAlmacenar(usuario: Usuario): Long
 @Query("SELECT * FROM usuario WHERE mail = :mail LIMIT 1") suspend fun usuarioPorMail(mail: String): Usuario?
 @Query("SELECT * FROM usuario WHERE id = :id LIMIT 1") suspend fun usuarioPorId(id: Int): Usuario?
}
