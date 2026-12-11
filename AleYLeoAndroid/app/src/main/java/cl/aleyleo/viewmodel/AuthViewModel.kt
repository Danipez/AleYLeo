package cl.aleyleo.viewmodel
import android.app.Application
import androidx.lifecycle.*
import cl.aleyleo.model.Usuario
import cl.aleyleo.repository.UsuarioRepository
import kotlinx.coroutines.*
import kotlinx.coroutines.flow.*
class AuthViewModel(application: Application) : AndroidViewModel(application) {
 private val repository = UsuarioRepository()
 private val _usuario = MutableStateFlow<Usuario?>(null)
 val usuario = _usuario.asStateFlow()
 private val _error = MutableStateFlow("")
 val error = _error.asStateFlow()
 private val _ocupado = MutableStateFlow(false)
 val ocupado = _ocupado.asStateFlow()
 fun limpiarError() { _error.value = "" }
 fun salir() { cl.aleyleo.network.Conexion.salir(); _usuario.value = null; limpiarError() }
 fun login(mail: String, pass: String, listo: () -> Unit) = ejecutar(listo) { _usuario.value = repository.login(mail,pass) }
 fun registrar(nombre: String, mail: String, direccion: String, pass: String, listo: () -> Unit) = ejecutar(listo) { repository.registrar(nombre,mail.trim().lowercase(),direccion,pass) }
 private fun ejecutar(listo: () -> Unit, accion: suspend () -> Unit) {
  if (_ocupado.value) return
  _ocupado.value = true; limpiarError()
  viewModelScope.launch {
   try { withContext(Dispatchers.IO) { accion() }; listo() }
   catch(e: CancellationException) { throw e }
   catch(e: Exception) { _error.value = e.message ?: "No se pudo completar la operación." }
   finally { _ocupado.value = false }
  }
 }
}
