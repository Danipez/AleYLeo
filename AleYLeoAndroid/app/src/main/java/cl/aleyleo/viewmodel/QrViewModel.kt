package cl.aleyleo.viewmodel
import android.app.Application
import androidx.lifecycle.*
import cl.aleyleo.database.AppDatabase
import cl.aleyleo.repository.TiendaRepository
import kotlinx.coroutines.*
import kotlinx.coroutines.flow.*
class QrViewModel(application: Application, private val estado: SavedStateHandle) : AndroidViewModel(application) {
 private val repository = TiendaRepository(AppDatabase.getDatabase(application))
 val mensaje = estado.getStateFlow("mensajeQr", "")
 val productoEncontrado = estado.getStateFlow<Int?>("productoQr",null)
 fun consumirProducto() { estado["productoQr"] = null }
 private val _ocupado = MutableStateFlow(false)
 val ocupado = _ocupado.asStateFlow()
 fun iniciar() { estado["mensajeQr"] = ""; _ocupado.value = true }
 fun cancelar() { estado["mensajeQr"] = "Escaneo cancelado. Puedes intentarlo nuevamente."; _ocupado.value = false }
 fun errorCamara() { estado["mensajeQr"] = "No pudimos abrir el lector. Comprueba Google Play Services y la conexión para su primera descarga."; _ocupado.value = false }
 fun procesar(contenido: String) {
  _ocupado.value = true
  estado["mensajeQr"] = ""
  viewModelScope.launch {
   try { val producto = repository.resolverCodigo(contenido); estado["productoQr"] = producto.id }
   catch(e: CancellationException) { throw e }
   catch(e: Exception) { estado["mensajeQr"] = e.message ?: "No pudimos consultar el producto." }
   finally { _ocupado.value = false }
  }
 }
}
