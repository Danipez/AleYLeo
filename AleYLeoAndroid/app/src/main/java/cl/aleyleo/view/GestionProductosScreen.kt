package cl.aleyleo.view
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import cl.aleyleo.viewmodel.CatalogoGestionViewModel
@Composable
fun GestionProductosScreen(vm: CatalogoGestionViewModel, nuevo: () -> Unit, editar: (Int) -> Unit, mostrarQr: (Int) -> Unit) {
 val productos by vm.productos.collectAsStateWithLifecycle()
 val ocupado by vm.ocupado.collectAsStateWithLifecycle()
 var eliminarId by rememberSaveable { mutableStateOf<Int?>(null) }
 var busqueda by rememberSaveable { mutableStateOf("") }
 val visibles = productos.filter { it.nombre.contains(busqueda,true) }
 LazyColumn(Modifier.fillMaxSize().padding(horizontal = 20.dp).testTag("productosGestion"),verticalArrangement = Arrangement.spacedBy(14.dp),contentPadding = PaddingValues(vertical = 16.dp)) {
  item { CabeceraMarca("Tu catálogo,\ncon identidad", "Agrega tus creaciones y acércalas a tus clientes.") }
  item { Button(onClick = nuevo,modifier = Modifier.fillMaxWidth()) { Icon(Icons.Outlined.Add,contentDescription = null); Spacer(Modifier.width(8.dp)); Text("Agregar producto") } }
  item { Campo(busqueda,{ busqueda = it },"Buscar en mis productos") }
  if(visibles.isEmpty()) item { Vacio("No hay productos con ese nombre.") }
  items(visibles,key = { it.id }) { p -> Card(Modifier.fillMaxWidth(),colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow)) {
   Column(Modifier.padding(16.dp),verticalArrangement = Arrangement.spacedBy(10.dp)) {
    Foto(p)
    Text(p.nombre,style = MaterialTheme.typography.titleLarge)
    Text("${p.categoria} · ${pesos(p.precio)}")
    Text("Stock: ${p.stock}",color = MaterialTheme.colorScheme.secondary)
    Row(Modifier.fillMaxWidth(),horizontalArrangement = Arrangement.spacedBy(10.dp)) {
     OutlinedButton(onClick = { editar(p.id) },enabled = !ocupado,modifier = Modifier.weight(1f)) { Text("Editar") }
     FilledTonalButton(onClick = { mostrarQr(p.id) },enabled = !ocupado,modifier = Modifier.weight(1f)) { Text("Mostrar QR") }
    }
    TextButton(onClick = { eliminarId = p.id },enabled = !ocupado,colors = ButtonDefaults.textButtonColors(contentColor = MaterialTheme.colorScheme.error)) {
     Icon(Icons.Outlined.DeleteOutline,contentDescription = null)
     Spacer(Modifier.width(8.dp));Text("Eliminar producto")
    }
   }
  } }
 }
 eliminarId?.let { id ->
  val producto = productos.find { it.id == id }
  if(producto != null) AlertDialog(onDismissRequest = { eliminarId = null },title = { Text("Eliminar producto") },
   text = { Text("¿Eliminar ${producto.nombre}? Se retirará del catálogo, carros y favoritos. Solo se permite si no tiene solicitudes pendientes. Las solicitudes finalizadas conservarán sus datos en el historial.") },
   confirmButton = { TextButton(onClick = { eliminarId = null; vm.eliminar(id) },enabled = !ocupado) { Text("Confirmar eliminación") } },
   dismissButton = { TextButton(onClick = { eliminarId = null }) { Text("Cancelar") } })
 }
}
