package cl.aleyleo.view
import android.print.PrintAttributes
import android.print.PrintManager
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.FilterQuality
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import cl.aleyleo.viewmodel.CatalogoGestionViewModel
import cl.aleyleo.util.*
@Composable
fun ProductoQrScreen(id: Int, vm: CatalogoGestionViewModel) {
 val productos by vm.productos.collectAsStateWithLifecycle()
 val producto = productos.find { it.id == id }
 val contexto = LocalContext.current
 var error by remember { mutableStateOf("") }
 Contenido {
  if(producto == null) Vacio("No se encontró el producto.") else {
   Text(producto.nombre,style = MaterialTheme.typography.headlineMedium)
   Sello("QR para tu feria")
   Text("Muestra este código junto a la artesanía. Tus clientes podrán escanearlo para consultar su ficha, guardarla o agregarla al carro.")
   val bitmap = remember(id) { ImagenQr.generar(id) }
   Box(Modifier.fillMaxWidth(),contentAlignment = Alignment.Center) {
    Image(bitmap.asImageBitmap(),contentDescription = "QR de ${producto.nombre}",filterQuality = FilterQuality.None,
     modifier = Modifier.widthIn(max = 340.dp).fillMaxWidth().aspectRatio(1f).background(Color.White).testTag("qrProducto"))
   }
   Text("${producto.categoria} · ${pesos(producto.precio)}",style = MaterialTheme.typography.titleMedium)
   Button(onClick = {
    try {
     val servicio = contexto.getSystemService(PrintManager::class.java)
     servicio.print("Ale y Leo - ${producto.nombre}",EtiquetaQrImpresion(contexto,producto,bitmap),PrintAttributes.Builder().setMediaSize(PrintAttributes.MediaSize.ISO_A4).setColorMode(PrintAttributes.COLOR_MODE_MONOCHROME).build())
    } catch(e: Exception) { error = "No se pudo abrir la impresión. Puedes mostrar el código desde esta pantalla." }
   },modifier = Modifier.fillMaxWidth()) { Text("Imprimir etiqueta o guardar PDF") }
   Aviso(error)
   Text("El código identifica este producto dentro del catálogo de Ale y Leo. La impresión incluye una etiqueta con su nombre.",style = MaterialTheme.typography.bodySmall)
  }
 }
}
