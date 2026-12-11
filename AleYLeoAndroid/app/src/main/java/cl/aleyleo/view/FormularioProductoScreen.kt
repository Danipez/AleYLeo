package cl.aleyleo.view
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import cl.aleyleo.model.Producto
import cl.aleyleo.util.ImagenesProducto
import cl.aleyleo.viewmodel.CatalogoGestionViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
@Composable
fun FormularioProductoScreen(id: Int, vm: CatalogoGestionViewModel, guardado: (Int) -> Unit) {
 val productos by vm.productos.collectAsStateWithLifecycle()
 val ocupado by vm.ocupado.collectAsStateWithLifecycle()
 val producto = productos.find { it.id == id }
 val context = LocalContext.current
 val scope = rememberCoroutineScope()
 var nombre by rememberSaveable(id) { mutableStateOf("") }
 var descripcion by rememberSaveable(id) { mutableStateOf("") }
 var material by rememberSaveable(id) { mutableStateOf("") }
 var categoria by rememberSaveable(id) { mutableStateOf("Cerámica") }
 var precio by rememberSaveable(id) { mutableStateOf("") }
 var stock by rememberSaveable(id) { mutableStateOf("1") }
 var imagen by rememberSaveable(id) { mutableStateOf("") }
 var captura by rememberSaveable(id) { mutableStateOf("") }
 var inicializado by rememberSaveable(id) { mutableStateOf(false) }
 var cargandoFoto by remember { mutableStateOf(false) }
 var errorFoto by remember { mutableStateOf("") }
 LaunchedEffect(producto?.id) {
  if(!inicializado && producto != null) {
   nombre=producto.nombre;descripcion=producto.descripcion;material=producto.material;categoria=producto.categoria
   precio=producto.precio.toString();stock=producto.stock.toString();imagen=producto.imagen;inicializado=true
  }
 }
 fun importar(uri: Uri, temporal: String? = null) {
  cargandoFoto=true;errorFoto=""
  scope.launch {
   try { imagen=withContext(Dispatchers.IO) { ImagenesProducto.importar(context,uri) } }
   catch(e: Exception) { errorFoto=e.message ?: "No se pudo guardar la fotografía." }
   finally {
    if(temporal != null) ImagenesProducto.archivo(context,temporal).delete()
    cargandoFoto=false
   }
  }
 }
 val galeria = rememberLauncherForActivityResult(ActivityResultContracts.GetContent()) { uri -> if(uri != null) importar(uri) }
 val camara = rememberLauncherForActivityResult(ActivityResultContracts.TakePicture()) { correcta ->
  val temporal=captura;captura=""
  if(temporal.isNotBlank()) {
   if(correcta) importar(ImagenesProducto.uri(context,temporal),temporal)
   else ImagenesProducto.archivo(context,temporal).delete()
  }
 }
 Contenido {
  Text(if(id == 0) "Una nueva creación" else "Editar producto",style = MaterialTheme.typography.headlineMedium)
  Text("Completa la ficha y agrega una fotografía para que tus clientes conozcan la pieza.")
  Campo(nombre,{ nombre=it },"Nombre del producto")
  OutlinedTextField(descripcion,{ descripcion=it },label = { Text("Descripción") },modifier = Modifier.fillMaxWidth(),minLines = 3)
  Campo(material,{ material=it },"Materiales o técnica")
  Text("Categoría",style = MaterialTheme.typography.titleMedium)
  LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) { items(listOf("Cerámica","Accesorios","Textiles","Decoración")) { c -> FilterChip(selected = categoria == c,onClick = { categoria=c },label = { Text(c) }) } }
  OutlinedTextField(precio,{ precio=it },label = { Text("Precio en pesos chilenos") },keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),singleLine = true,modifier = Modifier.fillMaxWidth())
  OutlinedTextField(stock,{ stock=it },label = { Text("Unidades disponibles") },keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),singleLine = true,modifier = Modifier.fillMaxWidth())
  Text("Fotografía",style = MaterialTheme.typography.titleLarge)
  if(imagen.isNotBlank()) Foto(Producto(id,nombre,descripcion,material,categoria,precio.toIntOrNull() ?: 0,stock.toIntOrNull() ?: 0,imagen))
  else Vacio("Agrega una foto clara de tu artesanía.")
  Row(Modifier.fillMaxWidth(),horizontalArrangement = Arrangement.spacedBy(10.dp)) {
   OutlinedButton(onClick = {
    try { captura=ImagenesProducto.nuevaCaptura(context);camara.launch(ImagenesProducto.uri(context,captura)) }
    catch(e: Exception) { if(captura.isNotBlank()) ImagenesProducto.archivo(context,captura).delete();captura="";errorFoto="No hay una cámara disponible para tomar la foto." }
   },enabled = !ocupado && !cargandoFoto,modifier = Modifier.weight(1f)) { Text("Tomar foto") }
   OutlinedButton(onClick = {
    try { galeria.launch("image/*") } catch(e: Exception) { errorFoto="No se pudo abrir la galería." }
   },enabled = !ocupado && !cargandoFoto,modifier = Modifier.weight(1f)) { Text("Elegir foto") }
  }
  if(cargandoFoto) LinearProgressIndicator(Modifier.fillMaxWidth())
  Aviso(errorFoto)
  Button(onClick = { vm.guardar(id,nombre,descripcion,material,categoria,precio,stock,imagen,guardado) },enabled = !ocupado && !cargandoFoto && (id == 0 || inicializado),modifier = Modifier.fillMaxWidth()) {
   Text(if(ocupado) "Guardando…" else "Guardar producto")
  }
  Text("La ficha y su fotografía quedarán disponibles en el catálogo de la tienda.",style = MaterialTheme.typography.bodySmall)
 }
}
