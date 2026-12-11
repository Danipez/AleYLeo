package cl.aleyleo.repository
import cl.aleyleo.model.Usuario
import cl.aleyleo.network.Conexion
class UsuarioRepository {
 suspend fun registrar(nombre: String,mail: String,direccion: String,pass: String) = Conexion.registrar(nombre,mail,direccion,pass)
 suspend fun login(mail: String,pass: String): Usuario = Conexion.login(mail,pass)
 companion object { const val CORREO_PROPIETARIA = "propietaria@aleyleo.local" }
}
