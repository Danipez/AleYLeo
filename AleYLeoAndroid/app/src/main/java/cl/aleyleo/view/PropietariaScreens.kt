package cl.aleyleo.view
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Inventory2
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import cl.aleyleo.model.*
import cl.aleyleo.viewmodel.PropietariaViewModel
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
private fun fechaPedido(fecha: Long): String = SimpleDateFormat("dd/MM/yyyy HH:mm",Locale.forLanguageTag("es-CL")).format(Date(fecha))
@Composable
fun GestionScreen(vm: PropietariaViewModel, detalle: (Int) -> Unit) {
 val pedidos by vm.pedidos.collectAsStateWithLifecycle()
 var filtro by rememberSaveable { mutableStateOf("Todos") }
 var busqueda by rememberSaveable { mutableStateOf("") }
 val pendientes = pedidos.count { it.pedido.estado != EstadosPedido.FINALIZADA }
 val visibles = pedidos.filter {
  (filtro == "Todos" || (filtro == "Pendientes" && it.pedido.estado != EstadosPedido.FINALIZADA) || (filtro == "Historial" && it.pedido.estado == EstadosPedido.FINALIZADA)) &&
  (it.clienteNombre.contains(busqueda,true) || it.clienteMail.contains(busqueda,true) || it.pedido.id.toString().contains(busqueda))
 }
 LazyColumn(Modifier.fillMaxSize().testTag("bandejaPedidos").padding(horizontal = 20.dp), verticalArrangement = Arrangement.spacedBy(14.dp),contentPadding = PaddingValues(vertical = 16.dp)) {
  item { CabeceraMarca("Cada pedido,\nen su lugar", "Organiza tu trabajo y prepara cada pieza con cuidado.") }
  item { Sello("Propietaria · gestión de pedidos") }
  item { Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
   Card(Modifier.weight(1f),colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer)) {
    Column(Modifier.padding(16.dp)) { Text("$pendientes",style = MaterialTheme.typography.headlineMedium); Text("Por atender") }
   }
   Card(Modifier.weight(1f),colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.secondaryContainer)) {
    Column(Modifier.padding(16.dp)) { Text("${pedidos.size}",style = MaterialTheme.typography.headlineMedium); Text("Solicitudes") }
   }
  } }
  item { Campo(busqueda,{ busqueda = it },"Buscar cliente o solicitud") }
  item { LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) { items(listOf("Todos","Pendientes","Historial")) { f -> FilterChip(selected = filtro == f,onClick = { filtro = f },label = { Text(f) }) } } }
  if(filtro == "Historial") item {
   Text("Historial de solicitudes",style = MaterialTheme.typography.titleLarge)
   Text("Las solicitudes finalizadas conservan productos, precios y cantidades aunque una pieza se elimine del catálogo.",style = MaterialTheme.typography.bodySmall)
  }
  if(visibles.isEmpty()) item { Vacio(if(pedidos.isEmpty()) "Aquí aparecerán las solicitudes enviadas por tus clientes." else "No hay solicitudes con estos filtros.") }
  items(visibles,key = { it.pedido.id }) { resumen ->
   Card(Modifier.fillMaxWidth(),colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow)) {
    Column(Modifier.padding(18.dp),verticalArrangement = Arrangement.spacedBy(8.dp)) {
     Row(Modifier.fillMaxWidth(),horizontalArrangement = Arrangement.SpaceBetween) { Text("Solicitud #${resumen.pedido.id}",style = MaterialTheme.typography.titleLarge); Icon(Icons.Outlined.Inventory2,contentDescription = null,tint = MaterialTheme.colorScheme.secondary) }
     Text(resumen.clienteNombre,style = MaterialTheme.typography.titleMedium)
     Text(fechaPedido(resumen.pedido.fecha),style = MaterialTheme.typography.bodySmall)
     Text("${resumen.unidades} ${if(resumen.unidades == 1) "unidad" else "unidades"} · ${pesos(resumen.pedido.total)}")
     Text(estadoVisible(resumen.pedido.estado),color = MaterialTheme.colorScheme.secondary)
     FilledTonalButton(onClick = { detalle(resumen.pedido.id) },modifier = Modifier.fillMaxWidth()) { Text("Revisar solicitud") }
    }
   }
  }
  item { Text("Solicitudes centralizadas de la tienda",style = MaterialTheme.typography.labelSmall,color = MaterialTheme.colorScheme.onSurfaceVariant) }
 }
}
@Composable
fun GestionDetalleScreen(id: Int, vm: PropietariaViewModel) {
 val pedidos by vm.pedidos.collectAsStateWithLifecycle()
 val flujo = remember(id) { vm.detalles(id) }
 val lineas by flujo.collectAsStateWithLifecycle(initialValue = emptyList())
 val ocupado by vm.ocupado.collectAsStateWithLifecycle()
 var confirmarCambio by remember { mutableStateOf(false) }
 val resumen = pedidos.find { it.pedido.id == id }
 Contenido {
  if(resumen == null) Vacio("No se encontró la solicitud.") else {
   val p = resumen.pedido
   Text("Solicitud #${p.id}",style = MaterialTheme.typography.headlineMedium)
   Text(fechaPedido(p.fecha),color = MaterialTheme.colorScheme.onSurfaceVariant)
   Sello(estadoVisible(p.estado))
   Card(Modifier.fillMaxWidth()) { Column(Modifier.padding(18.dp),verticalArrangement = Arrangement.spacedBy(8.dp)) {
    Text("Cliente",style = MaterialTheme.typography.titleLarge)
    Text(resumen.clienteNombre); Text(resumen.clienteMail)
    Text("Dirección",style = MaterialTheme.typography.titleMedium); Text(p.direccion)
    if(p.notas.isNotBlank()) { Text("Notas",style = MaterialTheme.typography.titleMedium); Text(p.notas) }
   } }
   Text("Piezas a preparar",style = MaterialTheme.typography.titleLarge)
   lineas.forEach { l -> Card(Modifier.fillMaxWidth(),colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow)) {
    Column(Modifier.padding(16.dp),verticalArrangement = Arrangement.spacedBy(6.dp)) {
     Text(l.nombre,style = MaterialTheme.typography.titleMedium)
     Text("${l.cantidad} × ${pesos(l.precio)}")
     Text("Subtotal: ${pesos(l.precio*l.cantidad)}")
    }
   } }
   Text("Total: ${pesos(p.total)}",style = MaterialTheme.typography.headlineSmall)
   Text("Sin cobro realizado",color = MaterialTheme.colorScheme.onSurfaceVariant)
   val siguiente = EstadosPedido.siguiente(p.estado)
   if(siguiente != null) Button(onClick = { confirmarCambio = true },enabled = !ocupado,modifier = Modifier.fillMaxWidth()) {
    Text(if(ocupado) "Actualizando…" else when(siguiente) { EstadosPedido.RECIBIDA -> "Marcar como recibida"; EstadosPedido.PREPARACION -> "Iniciar preparación"; else -> "Finalizar solicitud" })
   } else Text("Solicitud finalizada",color = MaterialTheme.colorScheme.secondary)
   if(confirmarCambio && siguiente != null) AlertDialog(onDismissRequest = { confirmarCambio = false },title = { Text("Actualizar estado") },text = { Text("La solicitud #${p.id} pasará a ${estadoVisible(siguiente).lowercase()}.") },confirmButton = { TextButton(onClick = { confirmarCambio = false; vm.avanzar(p.id) }) { Text("Confirmar cambio") } },dismissButton = { TextButton(onClick = { confirmarCambio = false }) { Text("Cancelar") } })
  }
 }
}
