package cl.aleyleo.view
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.BorderStroke
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.pager.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import cl.aleyleo.viewmodel.TiendaViewModel
import kotlinx.coroutines.launch
@Composable
fun InicioScreen(vm: TiendaViewModel, catalogo: () -> Unit, detalle: (Int) -> Unit, qr: () -> Unit) {
 val productos by vm.productos.collectAsStateWithLifecycle()
 val pager = rememberPagerState(pageCount = { 3 })
 val scope = rememberCoroutineScope()
 Contenido {
  CabeceraMarca("Pequeñas piezas,\ngrandes historias", "Objetos que cuentan una historia. Encuentra el tuyo.")
  Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
   Text("Nuestra selección", style = MaterialTheme.typography.titleLarge)
   Sello("Hecho a mano")
  }
  HorizontalPager(state = pager) { pagina ->
   Card(Modifier.fillMaxWidth(), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer)) { Column(Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
    Text(listOf("La calidez de la cerámica","Texturas que abrigan","Detalles con identidad")[pagina],style = MaterialTheme.typography.titleLarge)
    productos.getOrNull(listOf(0,4,2)[pagina])?.let { p -> Foto(p); TextButton(onClick = { detalle(p.id) }) { Text("Conocer pieza") } }
   } }
  }
  Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) { repeat(3) { i -> TextButton(onClick = { scope.launch { pager.animateScrollToPage(i) } }) { Text(if(i == pager.currentPage) "●" else "○") } } }
  Button(onClick = catalogo,modifier = Modifier.fillMaxWidth()) { Text("Explorar catálogo") }
  OutlinedButton(onClick = qr,modifier = Modifier.fillMaxWidth()) { Text("Escanear producto") }
  Text("Diseño con identidad · hecho para durar",style = MaterialTheme.typography.labelMedium)
 }
}
@Composable
fun CatalogoScreen(vm: TiendaViewModel, soloFavoritos: Boolean = false, detalle: (Int) -> Unit) {
 val productos by vm.productos.collectAsStateWithLifecycle()
 val favoritos by vm.favoritos.collectAsStateWithLifecycle()
 var busqueda by rememberSaveable { mutableStateOf("") }
 var categoria by rememberSaveable { mutableStateOf("Todas") }
 val visibles = productos.filter { (!soloFavoritos || it.id in favoritos) && (categoria == "Todas" || it.categoria == categoria) && it.nombre.contains(busqueda,true) }
 LazyColumn(Modifier.fillMaxSize().padding(horizontal = 20.dp),verticalArrangement = Arrangement.spacedBy(14.dp),contentPadding = PaddingValues(vertical = 16.dp)) {
  item { Text(if(soloFavoritos) "Tus piezas favoritas" else "Encuentra tu próxima pieza",style = MaterialTheme.typography.headlineMedium) }
  item { Text("Piezas únicas para regalar, habitar y disfrutar.", color = MaterialTheme.colorScheme.onSurfaceVariant) }
  item { Campo(busqueda,{ busqueda = it },"Buscar artesanías") }
  item { LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) { items(listOf("Todas","Cerámica","Accesorios","Textiles","Decoración")) { c -> FilterChip(selected = categoria == c,onClick = { categoria = c },label = { Text(c) }) } } }
  if(visibles.isEmpty()) item { Vacio(if(soloFavoritos) "Guarda una pieza desde el catálogo con el corazón." else "No encontramos productos con esos filtros.") }
  items(visibles,key = { it.id }) { p ->
   Card(Modifier.fillMaxWidth(), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow), border = BorderStroke(1.dp, MaterialTheme.colorScheme.surfaceVariant)) { Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
    Foto(p)
    Row(Modifier.fillMaxWidth(),horizontalArrangement = Arrangement.SpaceBetween) {
     Text(p.nombre,style = MaterialTheme.typography.titleLarge, modifier = Modifier.weight(1f))
     IconButton(onClick = { vm.favorito(p) }) { Icon(if(p.id in favoritos) Icons.Filled.Favorite else Icons.Outlined.FavoriteBorder,contentDescription = if(p.id in favoritos) "Quitar favorito" else "Guardar favorito") }
    }
    Text(p.categoria.uppercase(), style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.secondary)
    Text(p.material, color = MaterialTheme.colorScheme.onSurfaceVariant)
    Text(pesos(p.precio),style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.Bold)
    Text(if(p.stock > 0) "${p.stock} disponibles" else "Agotado", style = MaterialTheme.typography.labelMedium, color = if(p.stock > 0) MaterialTheme.colorScheme.secondary else MaterialTheme.colorScheme.error)
    FilledTonalButton(onClick = { detalle(p.id) }, modifier = Modifier.fillMaxWidth()) { Text("Ver detalle") }
   } }
  }
 }
}
@Composable
fun DetalleScreen(id: Int, vm: TiendaViewModel, soloConsulta: Boolean = false, invitado: Boolean = false, iniciarSesion: () -> Unit = {}, carro: () -> Unit) {
 val productos by vm.productos.collectAsStateWithLifecycle()
 val favoritos by vm.favoritos.collectAsStateWithLifecycle()
 val p = productos.find { it.id == id }
 Contenido {
  if(p == null) { Vacio("Producto no disponible.") } else {
   Foto(p,true)
   Text(p.categoria,style = MaterialTheme.typography.labelLarge)
   Text(p.nombre,style = MaterialTheme.typography.headlineLarge)
   Text(pesos(p.precio),style = MaterialTheme.typography.headlineSmall)
   Text(p.descripcion)
   Text("Materiales y técnica",style = MaterialTheme.typography.titleMedium)
   Text(p.material)
   Text(if(p.stock > 0) "Disponibilidad: ${p.stock} unidades" else "Producto agotado")
   if(invitado) {
    Text("Inicia sesión para agregar esta pieza al carro o guardar tus favoritos.")
    Button(onClick = iniciarSesion,modifier = Modifier.fillMaxWidth()) { Text("Iniciar sesión para continuar") }
   } else if(!soloConsulta) {
   Button(onClick = { vm.cantidad(p,1) }, enabled = p.stock > 0,modifier = Modifier.fillMaxWidth()) { Text("Agregar al carro") }
   OutlinedButton(onClick = { vm.favorito(p) },modifier = Modifier.fillMaxWidth()) { Text(if(p.id in favoritos) "Quitar de favoritos" else "Guardar en favoritos") }
   TextButton(onClick = carro) { Text("Revisar mi carro") }
   }
  }
 }
}
