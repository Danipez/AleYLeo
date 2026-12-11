package cl.aleyleo.viewmodel
import android.app.Application
import androidx.lifecycle.*
import cl.aleyleo.database.AppDatabase
import cl.aleyleo.model.*
import cl.aleyleo.repository.PropietariaRepository
import kotlinx.coroutines.*
import kotlinx.coroutines.flow.*
@OptIn(ExperimentalCoroutinesApi::class)
class PropietariaViewModel(application: Application) : AndroidViewModel(application) {
 private val repository = PropietariaRepository(AppDatabase.getDatabase(application))
 private val usuarioId = MutableStateFlow(0)
 private val _mensaje = MutableStateFlow("")
 val mensaje = _mensaje.asStateFlow()
 private val _ocupado = MutableStateFlow(false)
 val ocupado = _ocupado.asStateFlow()
 val pedidos = usuarioId.flatMapLatest { id ->
  if(id == 0) flowOf(emptyList()) else repository.pedidos(id).catch { _mensaje.value = it.message.orEmpty(); emit(emptyList()) }
 }.stateIn(viewModelScope,SharingStarted.WhileSubscribed(5000),emptyList())
 fun usuario(id: Int) { usuarioId.value = id }
 fun limpiarMensaje() { _mensaje.value = "" }
 fun detalles(id: Int) = repository.detalles(usuarioId.value,id).catch { _mensaje.value = it.message.orEmpty(); emit(emptyList()) }
 fun avanzar(id: Int) {
  if(_ocupado.value) return
  _ocupado.value = true
  viewModelScope.launch {
   try { repository.avanzar(usuarioId.value,id) }
   catch(e: CancellationException) { throw e }
   catch(e: Exception) { _mensaje.value = e.message ?: "No se pudo actualizar el estado." }
   finally { _ocupado.value = false }
  }
 }
}
