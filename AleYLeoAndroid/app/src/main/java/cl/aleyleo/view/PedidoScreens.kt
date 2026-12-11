package cl.aleyleo.view
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import cl.aleyleo.viewmodel.TiendaViewModel
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
@Composable
fun CarroScreen(vm: TiendaViewModel, comprar: () -> Unit, catalogo: () -> Unit) {
 val lineas by vm.carro.collectAsStateWithLifecycle()
 val productos by vm.productos.collectAsStateWithLifecycle()
 Contenido {
  Text("Tu selección artesanal",style = MaterialTheme.typography.headlineMedium)
  if(lineas.isEmpty()) { Vacio("Tu carro está vacío."); Button(onClick = catalogo) { Text("Explorar catálogo") } }
  lineas.forEach { l -> Card(Modifier.fillMaxWidth()) { Column(Modifier.padding(16.dp),verticalArrangement = Arrangement.spacedBy(8.dp)) {
   Text(l.nombre,style = MaterialTheme.typography.titleLarge)
   Text("${pesos(l.precio)} por unidad · ${pesos(l.precio*l.cantidad)}")
   Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
    OutlinedButton(onClick = { productos.find { it.id == l.productoId }?.let { vm.cantidad(it,-1) } }) { Text("−") }
    Text("${l.cantidad}",modifier = Modifier.padding(top = 12.dp))
    OutlinedButton(onClick = { productos.find { it.id == l.productoId }?.let { vm.cantidad(it,1) } },enabled = l.cantidad < l.stock) { Text("+") }
   }
   TextButton(onClick = { vm.quitar(l.productoId) }) { Text("Eliminar del carro") }
  } } }
  if(lineas.isNotEmpty()) {
   Text("Total: ${pesos(lineas.sumOf { it.precio*it.cantidad })}",style = MaterialTheme.typography.headlineSmall)
   Text("El carro se conserva en este teléfono aunque cierres la app.")
   Button(onClick = comprar,modifier = Modifier.fillMaxWidth()) { Text("Continuar solicitud") }
  }
 }
}
@Composable
fun SolicitudScreen(vm: TiendaViewModel, direccionInicial: String, confirmar: (Int) -> Unit) {
 var direccion by rememberSaveable { mutableStateOf(direccionInicial) }
 var notas by rememberSaveable { mutableStateOf("") }
 var acepto by rememberSaveable { mutableStateOf(false) }
 val lineas by vm.carro.collectAsStateWithLifecycle()
 val ocupado by vm.ocupado.collectAsStateWithLifecycle()
 Contenido {
  Text("Revisa tu solicitud",style = MaterialTheme.typography.headlineMedium)
  Sello("Tu selección, a un paso")
  Text("Revisa los detalles y envía tu solicitud a la tienda.")
  Campo(direccion,{ direccion = it },"Dirección de entrega")
  OutlinedTextField(notas,{ notas = it },label = { Text("Notas para la artesana") },modifier = Modifier.fillMaxWidth())
  Text("Resumen",style = MaterialTheme.typography.titleLarge)
  lineas.forEach { Text("${it.cantidad} × ${it.nombre} — ${pesos(it.precio*it.cantidad)}") }
  Text("Total: ${pesos(lineas.sumOf { it.precio*it.cantidad })}",style = MaterialTheme.typography.headlineSmall)
  Card { Column(Modifier.padding(16.dp)) { Text("Solicitud de compra",style = MaterialTheme.typography.titleMedium); Text("Enviar esta solicitud permite que la propietaria la reciba. No realiza un cobro.") } }
  Row { Checkbox(checked = acepto,onCheckedChange = { acepto = it }); Text("He revisado los productos y los datos de mi solicitud.",modifier = Modifier.padding(top = 10.dp).weight(1f)) }
  Button(onClick = { vm.confirmar(direccion,notas,confirmar) },enabled = acepto && direccion.trim().length >= 5 && lineas.isNotEmpty() && !ocupado,modifier = Modifier.fillMaxWidth()) { Text(if(ocupado) "Enviando…" else "Enviar solicitud") }
 }
}
@Composable
fun ConfirmacionScreen(id: Int, pedidos: () -> Unit, inicio: () -> Unit) {
 Contenido {
  Text("¡La tienda recibió tu solicitud!",style = MaterialTheme.typography.headlineLarge)
  Text("Solicitud #$id",style = MaterialTheme.typography.titleLarge)
  EstadoGuardado()
  Text("Puedes consultar tu selección cuando quieras desde Mis solicitudes. La propietaria podrá revisarla y actualizar su estado. No se realizó un cobro.")
  Button(onClick = pedidos,modifier = Modifier.fillMaxWidth()) { Text("Ver mis solicitudes") }
  OutlinedButton(onClick = inicio,modifier = Modifier.fillMaxWidth()) { Text("Seguir explorando") }
 }
}
@Composable
fun PedidosScreen(vm: TiendaViewModel, detalle: (Int) -> Unit) {
 val pedidos by vm.pedidos.collectAsStateWithLifecycle()
 Contenido {
  Text("Mis solicitudes",style = MaterialTheme.typography.headlineMedium)
  if(pedidos.isEmpty()) Vacio("Tus próximas piezas favoritas empiezan en el catálogo. Aún no tienes solicitudes.")
  pedidos.forEach { p -> Card(Modifier.fillMaxWidth()) { Column(Modifier.padding(16.dp)) {
   Text("Solicitud #${p.id}",style = MaterialTheme.typography.titleLarge)
   Text(SimpleDateFormat("dd/MM/yyyy HH:mm",Locale.forLanguageTag("es-CL")).format(Date(p.fecha)))
   Text(estadoVisible(p.estado), color = MaterialTheme.colorScheme.secondary); Text(pesos(p.total))
   TextButton(onClick = { detalle(p.id) }) { Text("Consultar detalle y estado") }
  } } }
 }
}
@Composable
fun PedidoDetalleScreen(id: Int, vm: TiendaViewModel) {
 val pedidos by vm.pedidos.collectAsStateWithLifecycle()
 val flujo = remember(id) { vm.detalles(id) }
 val detalles by flujo.collectAsStateWithLifecycle(initialValue = emptyList())
 val pedido = pedidos.find { it.id == id }
 Contenido {
  Text("Solicitud #$id",style = MaterialTheme.typography.headlineMedium)
  if(pedido == null) Vacio("Solicitud no disponible.") else {
   Text("Estado: ${estadoVisible(pedido.estado)}")
   Text("Sin cobro realizado")
   Text("Dirección: ${pedido.direccion}")
   if(pedido.notas.isNotBlank()) Text("Notas: ${pedido.notas}")
   detalles.forEach { Text("${it.cantidad} × ${it.nombre} · ${pesos(it.precio*it.cantidad)}") }
   Text("Total: ${pesos(pedido.total)}",style = MaterialTheme.typography.headlineSmall)
   Text("Solicitud enviada a la tienda. Su estado se actualiza al conectarte.")
  }
 }
}
