package cl.aleyleo.view
import android.content.ClipboardManager
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.QrCodeScanner
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import cl.aleyleo.viewmodel.QrViewModel
import com.google.mlkit.vision.barcode.common.Barcode
import com.google.mlkit.vision.codescanner.GmsBarcodeScanning
import com.google.mlkit.vision.codescanner.GmsBarcodeScannerOptions
@Composable
fun QrScreen(vm: QrViewModel, abrirProducto: (Int) -> Unit) {
 val context = LocalContext.current
 val mensaje by vm.mensaje.collectAsStateWithLifecycle()
 val ocupado by vm.ocupado.collectAsStateWithLifecycle()
 val productoId by vm.productoEncontrado.collectAsStateWithLifecycle()
 LaunchedEffect(productoId) { productoId?.let { vm.consumirProducto(); abrirProducto(it) } }
 val opciones = remember { GmsBarcodeScannerOptions.Builder().setBarcodeFormats(Barcode.FORMAT_QR_CODE).build() }
 val scanner = remember(context) { GmsBarcodeScanning.getClient(context,opciones) }
 Contenido {
  CabeceraMarca("De la feria\na tu catálogo", "Descubre la historia de la pieza que tienes frente a ti.")
  Sello("Escanear producto")
  Text("Apunta la cámara al QR de una artesanía de Ale y Leo. Abriremos su ficha con fotografía, materiales, precio y disponibilidad.")
  Button(onClick = {
   vm.iniciar()
   try {
    scanner.startScan().addOnSuccessListener { vm.procesar(it.rawValue.orEmpty()) }
     .addOnCanceledListener { vm.cancelar() }
     .addOnFailureListener { vm.errorCamara() }
   } catch(e: Exception) { vm.errorCamara() }
  },enabled = !ocupado,modifier = Modifier.fillMaxWidth()) {
   Icon(Icons.Outlined.QrCodeScanner,contentDescription = null)
   Spacer(Modifier.width(8.dp))
   Text(if(ocupado) "Buscando tu artesanía…" else "Abrir cámara")
  }
  OutlinedButton(onClick = {
   val portapapeles = context.getSystemService(ClipboardManager::class.java)
   val texto = portapapeles.primaryClip?.takeIf { it.itemCount > 0 }?.getItemAt(0)?.coerceToText(context)?.toString().orEmpty()
   vm.procesar(texto)
  },enabled = !ocupado,modifier = Modifier.fillMaxWidth()) { Text("Abrir producto copiado") }
  Text("Si ya escaneaste con la cámara del teléfono y aparece «Texto», pulsa «Copiar texto» en ese lector y luego «Abrir producto copiado» aquí. Para abrir la ficha directamente, usa «Abrir cámara» en esta pantalla.",style = MaterialTheme.typography.bodySmall)
  Aviso(mensaje)
  Card(Modifier.fillMaxWidth()) { Column(Modifier.padding(18.dp),verticalArrangement = Arrangement.spacedBy(10.dp)) {
   Text("Encuentra ahora, elige después",style = MaterialTheme.typography.titleLarge)
   Text("Desde la ficha puedes guardar la pieza en favoritos o agregarla a tu carro. Tu selección se conserva para cuando quieras volver.")
  } }
  Text("El código consulta la ficha de la tienda. Sin conexión se utiliza la última copia disponible.",style = MaterialTheme.typography.bodySmall,color = MaterialTheme.colorScheme.onSurfaceVariant)
 }
}
