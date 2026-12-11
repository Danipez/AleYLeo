package cl.aleyleo.viewmodel
import android.app.Application
import androidx.lifecycle.*
import cl.aleyleo.database.AppDatabase
import cl.aleyleo.model.*
import cl.aleyleo.repository.TiendaRepository
import kotlinx.coroutines.*
import kotlinx.coroutines.flow.*
@OptIn(ExperimentalCoroutinesApi::class)
class TiendaViewModel(application: Application) : AndroidViewModel(application) {
 private val repository = TiendaRepository(AppDatabase.getDatabase(application))
 private val usuarioId = MutableStateFlow(0)
 private val _mensaje = MutableStateFlow("")
 val mensaje = _mensaje.asStateFlow()
 private val _ocupado = MutableStateFlow(false)
 val ocupado = _ocupado.asStateFlow()
 val productos = repository.productos.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())
 val favoritos = usuarioId.flatMapLatest { repository.favoritos(it) }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())
 val carro = usuarioId.flatMapLatest { repository.carro(it) }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())
 val pedidos = usuarioId.flatMapLatest { repository.pedidos(it) }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())
 init { ejecutar { repository.iniciar() } }
 fun usuario(id: Int) { usuarioId.value = id }
 fun limpiarMensaje() { _mensaje.value = "" }
 fun favorito(p: Producto) = ejecutar { repository.favorito(usuarioId.value,p.id,p.id in favoritos.value) }
 fun cantidad(p: Producto, cambio: Int) = ejecutar { repository.cantidad(usuarioId.value,p,cambio) }
 fun quitar(id: Int) = ejecutar { repository.quitar(usuarioId.value,id) }
 fun detalles(id: Int) = repository.detalles(usuarioId.value,id)
 fun confirmar(direccion: String, notas: String, listo: (Int) -> Unit) {
  if (_ocupado.value) return
  _ocupado.value = true
  ejecutar { try { val id = repository.confirmar(usuarioId.value,direccion,notas); listo(id) } finally { _ocupado.value = false } }
 }
 private fun ejecutar(accion: suspend () -> Unit) {
  viewModelScope.launch {
   try { accion() }
   catch(e: CancellationException) { throw e }
   catch(e: Exception) { _mensaje.value = e.message ?: "No se pudo guardar el cambio." }
  }
 }
}
