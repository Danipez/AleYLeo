package cl.aleyleo.view
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Spa
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.ui.Alignment
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.produceState
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import cl.aleyleo.util.ImagenesProducto
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.unit.dp
import cl.aleyleo.R
import cl.aleyleo.model.Producto
import java.text.NumberFormat
import java.util.Locale
fun pesos(valor: Int): String = NumberFormat.getCurrencyInstance(Locale.forLanguageTag("es-CL")).format(valor)
@Composable
fun Contenido(content: @Composable ColumnScope.() -> Unit) {
 Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(20.dp), verticalArrangement = Arrangement.spacedBy(14.dp), content = content)
}
@Composable
fun Campo(valor: String, cambio: (String) -> Unit, etiqueta: String) {
 OutlinedTextField(value = valor, onValueChange = cambio, label = { Text(etiqueta) }, modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(16.dp), singleLine = true)
}
@Composable
fun Aviso(texto: String) { if(texto.isNotBlank()) Text(texto, color = MaterialTheme.colorScheme.error) }
@Composable
fun Foto(producto: Producto, grande: Boolean = false) {
 val context = LocalContext.current
 if(ImagenesProducto.esLocal(producto.imagen) || producto.imagen.startsWith("/api/imagenes/")) {
  val estado by produceState<Pair<Boolean,ImageBitmap?>>(true to null,producto.imagen) {
   value = false to withContext(Dispatchers.IO) { runCatching { (if(producto.imagen.startsWith("/api/imagenes/")) android.graphics.BitmapFactory.decodeFile(cl.aleyleo.network.Conexion.imagenCache(producto.imagen).absolutePath) else ImagenesProducto.cargar(context,producto.imagen))?.asImageBitmap() }.getOrNull() }
  }
  Box(Modifier.fillMaxWidth().height(if(grande) 320.dp else 220.dp).clip(RoundedCornerShape(18.dp)).background(MaterialTheme.colorScheme.surfaceVariant),contentAlignment = Alignment.Center) {
   val foto = estado.second
   if(foto != null) Image(foto,contentDescription = producto.nombre,contentScale = ContentScale.Crop,modifier = Modifier.fillMaxSize())
   else Text(if(estado.first) "Cargando fotografía…" else "Fotografía no disponible",style = MaterialTheme.typography.bodySmall)
  }
  return
 }
 val imagen = when(producto.imagen) {
  "tazon" -> R.drawable.foto_tazon; "cuenco" -> R.drawable.foto_cuenco; "aros" -> R.drawable.foto_aros
  "pulsera" -> R.drawable.foto_pulsera; "telar" -> R.drawable.foto_telar; "bolso" -> R.drawable.foto_bolso
  "macetero" -> R.drawable.foto_macetero; else -> R.drawable.foto_bandeja
 }
 Box(Modifier.fillMaxWidth().clip(RoundedCornerShape(18.dp)).background(Color(0xFFF1E5D7)), contentAlignment = Alignment.Center) {
  Image(painterResource(imagen), contentDescription = producto.nombre, contentScale = ContentScale.Crop, modifier = Modifier.fillMaxWidth().height(if(grande) 320.dp else 220.dp))
 }
}
@Composable
fun Vacio(texto: String) { Card(Modifier.fillMaxWidth()) { Text(texto, Modifier.padding(24.dp)) } }

@Composable
fun Sello(texto: String) {
 Surface(color = MaterialTheme.colorScheme.secondaryContainer, shape = RoundedCornerShape(50.dp)) {
  Row(Modifier.padding(horizontal = 12.dp, vertical = 7.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
   Icon(Icons.Outlined.Spa, contentDescription = null, modifier = Modifier.size(16.dp))
   Text(texto, style = MaterialTheme.typography.labelMedium)
  }
 }
}
@Composable
fun CabeceraMarca(titulo: String, descripcion: String) {
 Column(Modifier.fillMaxWidth().clip(RoundedCornerShape(26.dp)).background(Brush.linearGradient(listOf(Color(0xFF385344), Color(0xFF65846A)))).padding(24.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
  Text("ALE Y LEO  /  ARTESANÍAS", color = Color(0xFFF4DFC0), style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold)
  Text(titulo, color = Color.White, style = MaterialTheme.typography.headlineLarge)
  Text(descripcion, color = Color(0xFFEEF1E8), style = MaterialTheme.typography.bodyMedium)
 }
}
@Composable
fun EstadoGuardado() {
 Surface(color = MaterialTheme.colorScheme.secondaryContainer, shape = RoundedCornerShape(16.dp)) {
  Row(Modifier.padding(14.dp), horizontalArrangement = Arrangement.spacedBy(10.dp), verticalAlignment = Alignment.CenterVertically) {
   Icon(Icons.Outlined.CheckCircle, contentDescription = null)
   Text("Estado: Recibida", style = MaterialTheme.typography.labelLarge)
  }
 }
}
fun estadoVisible(estado: String): String = when(estado) { "GENERADA LOCAL" -> "Guardada"; "RECIBIDA" -> "Recibida"; "EN PREPARACIÓN" -> "En preparación"; "FINALIZADA" -> "Finalizada"; else -> estado }
