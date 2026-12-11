package cl.aleyleo.viewmodel
import android.app.Application
import androidx.lifecycle.*
import cl.aleyleo.database.AppDatabase
import cl.aleyleo.model.Producto
import cl.aleyleo.repository.PropietariaRepository
import kotlinx.coroutines.*
import kotlinx.coroutines.flow.*
@OptIn(ExperimentalCoroutinesApi::class)
class CatalogoGestionViewModel(application: Application) : AndroidViewModel(application) {
 private val repository = PropietariaRepository(AppDatabase.getDatabase(application))
 private val usuarioId = MutableStateFlow(0)
 private val _mensaje = MutableStateFlow("")
 val mensaje = _mensaje.asStateFlow()
 private val _ocupado = MutableStateFlow(false)
 val ocupado = _ocupado.asStateFlow()
 val productos = usuarioId.flatMapLatest { id -> if(id == 0) flowOf(emptyList()) else repository.productos(id).catch { _mensaje.value = it.message.orEmpty(); emit(emptyList()) } }
  .stateIn(viewModelScope,SharingStarted.WhileSubscribed(5000),emptyList())
 fun usuario(id: Int) { usuarioId.value = id }
 fun limpiarMensaje() { _mensaje.value = "" }
 fun eliminar(id: Int) {
  if(_ocupado.value) return
  _ocupado.value = true; limpiarMensaje()
  viewModelScope.launch {
   try { repository.eliminarProducto(usuarioId.value,id); _mensaje.value = "Producto eliminado. Las solicitudes finalizadas se conservan en el historial." }
   catch(e: CancellationException) { throw e }
   catch(e: Exception) { _mensaje.value = e.message ?: "No se pudo eliminar el producto." }
   finally { _ocupado.value = false }
  }
 }
 fun guardar(id: Int, nombre: String, descripcion: String, material: String, categoria: String, precio: String, stock: String, imagen: String, listo: (Int) -> Unit) {
  if(_ocupado.value) return
  _ocupado.value = true; limpiarMensaje()
  viewModelScope.launch {
   try {
    val precioNumero = precio.toIntOrNull() ?: error("Escribe el precio sin puntos ni símbolos.")
    val stockNumero = stock.toIntOrNull() ?: error("Escribe una cantidad de stock válida.")
    val productoId = repository.guardarProducto(usuarioId.value,Producto(id,nombre,descripcion,material,categoria,precioNumero,stockNumero,imagen))
    listo(productoId)
   } catch(e: CancellationException) { throw e }
   catch(e: Exception) { _mensaje.value = e.message ?: "No se pudo guardar el producto." }
   finally { _ocupado.value = false }
  }
 }
}
