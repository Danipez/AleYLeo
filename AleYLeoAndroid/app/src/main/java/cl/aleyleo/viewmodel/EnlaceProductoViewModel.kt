package cl.aleyleo.viewmodel
import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.SavedStateHandle
import cl.aleyleo.database.AppDatabase
import cl.aleyleo.model.CodigoProducto
import cl.aleyleo.repository.TiendaRepository
import kotlinx.coroutines.CancellationException
class EnlaceProductoViewModel(application: Application, private val estado: SavedStateHandle) : AndroidViewModel(application) {
 private val repository = TiendaRepository(AppDatabase.getDatabase(application))
 val pendiente = estado.getStateFlow<String?>("enlaceProductoPendiente",null)
 val mensaje = estado.getStateFlow("mensajeEnlaceProducto","")
 fun recibir(contenido: String) {
  if(CodigoProducto.obtenerId(contenido) == null) {
   estado["enlaceProductoPendiente"] = null
   estado["mensajeEnlaceProducto"] = "Este enlace no corresponde a un producto de Ale y Leo."
  } else {
   estado["mensajeEnlaceProducto"] = ""
   estado["enlaceProductoPendiente"] = contenido.trim()
  }
 }
 fun consumir(contenido: String) { if(pendiente.value == contenido) estado["enlaceProductoPendiente"] = null }
 fun limpiarMensaje() { estado["mensajeEnlaceProducto"] = "" }
 suspend fun resolver(contenido: String): Int? {
  try {
   repository.iniciar()
   val producto = repository.resolverCodigo(contenido)
   if(pendiente.value != contenido) return null
   return producto.id
  } catch(e: CancellationException) { throw e }
  catch(e: Exception) {
   if(pendiente.value == contenido) {
    estado["enlaceProductoPendiente"] = null
    estado["mensajeEnlaceProducto"] = e.message ?: "No pudimos abrir el producto."
   }
   return null
  }
 }
}
