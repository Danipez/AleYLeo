package cl.aleyleo.navigation
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.unit.dp
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.repeatOnLifecycle
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavType
import androidx.navigation.navArgument
import androidx.navigation.compose.*
import cl.aleyleo.view.*
import cl.aleyleo.model.Roles
import cl.aleyleo.viewmodel.*
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AppNavigation(auth: AuthViewModel = viewModel(), tienda: TiendaViewModel = viewModel(), qr: QrViewModel = viewModel(), gestion: PropietariaViewModel = viewModel(), catalogoGestion: CatalogoGestionViewModel = viewModel(), enlaces: EnlaceProductoViewModel = viewModel()) {
 val cicloConexion = LocalLifecycleOwner.current.lifecycle
 val estadoConexion by cl.aleyleo.network.Conexion.estado.collectAsStateWithLifecycle()
 LaunchedEffect(cicloConexion) {
  cicloConexion.repeatOnLifecycle(androidx.lifecycle.Lifecycle.State.RESUMED) {
   while(true) { try { cl.aleyleo.network.Conexion.sincronizar() } catch(e: kotlinx.coroutines.CancellationException) {throw e} catch(e: Exception) {} ; kotlinx.coroutines.delay(10000) }
  }
 }
 val nav = rememberNavController()
 var volverProducto by rememberSaveable { mutableStateOf<Int?>(null) }
 val entrada by nav.currentBackStackEntryAsState()
 val ruta = entrada?.destination?.route ?: Routes.LOGIN
 val usuario by auth.usuario.collectAsStateWithLifecycle()
 val mensaje by tienda.mensaje.collectAsStateWithLifecycle()
 val mensajeGestion by gestion.mensaje.collectAsStateWithLifecycle()
 val mensajeCatalogo by catalogoGestion.mensaje.collectAsStateWithLifecycle()
 val esPropietaria = usuario?.rol == Roles.PROPIETARIA
 val carro by tienda.carro.collectAsStateWithLifecycle()
 val snackbar = remember { SnackbarHostState() }
 val esAuth = ruta == Routes.LOGIN || ruta == Routes.REGISTRO
 val productoExterno by enlaces.pendiente.collectAsStateWithLifecycle()
 val ciclo = LocalLifecycleOwner.current.lifecycle
 val estadoActividad by ciclo.currentStateFlow.collectAsState()
 val estadoRuta by (entrada?.lifecycle ?: ciclo).currentStateFlow.collectAsState()
 val mensajeEnlace by enlaces.mensaje.collectAsStateWithLifecycle()
 LaunchedEffect(usuario?.id) {
  tienda.usuario(if(esPropietaria) 0 else usuario?.id ?: 0)
  gestion.usuario(if(esPropietaria) usuario!!.id else 0)
  catalogoGestion.usuario(if(esPropietaria) usuario!!.id else 0)
  if(usuario == null && !esAuth && ruta != Routes.DETALLE && ruta != Routes.QR) nav.navigate(Routes.LOGIN) { popUpTo(nav.graph.id) { inclusive = true } }
 }
 LaunchedEffect(usuario?.id,productoExterno,ruta,estadoActividad,estadoRuta) {
  val codigo = productoExterno
  if(codigo != null && estadoActividad == Lifecycle.State.RESUMED && estadoRuta == Lifecycle.State.RESUMED) {
   withContext(Dispatchers.Main.immediate) {
    enlaces.resolver(codigo)?.let { id ->
     val actual = nav.currentBackStackEntry
     val yaAbierto = actual?.destination?.route == Routes.DETALLE && actual.arguments?.getInt("id") == id
     if(yaAbierto) enlaces.consumir(codigo) else nav.navigate("detalle/$id")
    }
   }
  }
 }
 LaunchedEffect(mensajeEnlace) { if(mensajeEnlace.isNotBlank()) { snackbar.showSnackbar(mensajeEnlace); enlaces.limpiarMensaje() } }
 LaunchedEffect(mensajeCatalogo) { if(mensajeCatalogo.isNotBlank()) { snackbar.showSnackbar(mensajeCatalogo); catalogoGestion.limpiarMensaje() } }
 LaunchedEffect(mensajeGestion) { if(mensajeGestion.isNotBlank()) { snackbar.showSnackbar(mensajeGestion); gestion.limpiarMensaje() } }
 LaunchedEffect(mensaje) { if(mensaje.isNotBlank()) { snackbar.showSnackbar(mensaje); tienda.limpiarMensaje() } }
 fun ir(destino: String) { nav.navigate(destino) { launchSingleTop = true } }
 val titulo = when(ruta) {
  Routes.LOGIN, Routes.INICIO -> "Ale y Leo"
  Routes.GESTION_PRODUCTOS -> "Mis productos"; Routes.PRODUCTO_NUEVO -> "Nuevo producto"
  Routes.PRODUCTO_EDITAR -> "Editar producto"; Routes.PRODUCTO_QR -> "QR del producto"
  Routes.GESTION -> "Gestión de pedidos"; Routes.GESTION_DETALLE -> "Detalle de solicitud"
  Routes.REGISTRO -> "Registro"; Routes.CATALOGO -> "Catálogo"; Routes.FAVORITOS -> "Favoritos"
  Routes.CARRO -> "Mi carro"; Routes.QR -> "Escanear producto"; Routes.PERFIL -> "Mi cuenta"
  Routes.SOLICITUD -> "Solicitud"; Routes.PEDIDOS -> "Mis solicitudes"; else -> "Ale y Leo"
 }
 Scaffold(
  topBar = { Column { TopAppBar(title = { Text(titulo) }, navigationIcon = {
   if(nav.previousBackStackEntry != null) IconButton(onClick = { nav.popBackStack() }) { Icon(Icons.Default.ArrowBack,contentDescription = "Volver") }
  },actions = {
   if(!esAuth) IconButton(onClick = { if(usuario == null) { volverProducto = entrada?.arguments?.getInt("id")?.takeIf { it > 0 }; ir(Routes.LOGIN) } else ir(Routes.PERFIL) }) { Icon(Icons.Default.Person,contentDescription = "Mi cuenta") }
  })
  if(estadoConexion.startsWith("Sin conexión")) Text(estadoConexion,style = MaterialTheme.typography.labelSmall,modifier = Modifier.padding(horizontal=20.dp,vertical=4.dp))
  } },
  snackbarHost = { SnackbarHost(snackbar) },
  bottomBar = { if(!esAuth && usuario != null) NavigationBar {
   val destinos = if(esPropietaria) listOf(Routes.GESTION,Routes.GESTION_PRODUCTOS,Routes.PERFIL) else listOf(Routes.INICIO,Routes.CATALOGO,Routes.FAVORITOS,Routes.CARRO)
   val textos = if(esPropietaria) listOf("Solicitudes","Productos","Mi cuenta") else listOf("Inicio","Catálogo","Favoritos","Carro (${carro.sumOf { it.cantidad }})")
   val iconos = if(esPropietaria) listOf(Icons.Default.Inventory2,Icons.Default.Storefront,Icons.Default.Person) else listOf(Icons.Default.Home,Icons.Default.Storefront,Icons.Default.Favorite,Icons.Default.ShoppingCart)
   destinos.forEachIndexed { i,d -> NavigationBarItem(selected = ruta == d,onClick = {
    nav.navigate(d) { popUpTo(if(esPropietaria) Routes.GESTION else Routes.INICIO); launchSingleTop = true }
   },icon = { Icon(iconos[i],contentDescription = null) },label = { Text(textos[i]) }) }
  } }
 ) { padding -> Box(Modifier.padding(padding)) {
  NavHost(navController = nav,startDestination = Routes.LOGIN) {
   composable(Routes.LOGIN) { LoginScreen(auth,enlaces = enlaces,escanear = { ir(Routes.QR) },entrar = { nav.navigate(volverProducto?.let { "detalle/$it" } ?: if(auth.usuario.value?.rol == Roles.PROPIETARIA) Routes.GESTION else Routes.INICIO) { popUpTo(Routes.LOGIN) { inclusive = true }; volverProducto = null } },registro = { ir(Routes.REGISTRO) }) }
   composable(Routes.REGISTRO) { RegistroScreen(auth) { nav.popBackStack(); auth.limpiarError() } }
   composable(Routes.GESTION) {
    if(esPropietaria) GestionScreen(gestion) { ir("gestion/pedido/$it") } else Vacio("Acceso exclusivo para la propietaria.")
   }
   composable(Routes.GESTION_DETALLE,arguments = listOf(navArgument("id") { type = NavType.IntType })) {
    if(esPropietaria) GestionDetalleScreen(it.arguments!!.getInt("id"),gestion) else Vacio("Acceso exclusivo para la propietaria.")
   }
   composable(Routes.GESTION_PRODUCTOS) {
    if(esPropietaria) GestionProductosScreen(catalogoGestion,{ ir(Routes.PRODUCTO_NUEVO) },{ ir("gestion/productos/editar/$it") },{ ir("gestion/productos/qr/$it") }) else Vacio("Acceso exclusivo para la propietaria.")
   }
   composable(Routes.PRODUCTO_NUEVO) {
    if(esPropietaria) FormularioProductoScreen(0,catalogoGestion) { id -> nav.navigate("gestion/productos/qr/$id") { popUpTo(Routes.GESTION_PRODUCTOS) } } else Vacio("Acceso exclusivo para la propietaria.")
   }
   composable(Routes.PRODUCTO_EDITAR,arguments = listOf(navArgument("id") { type = NavType.IntType })) {
    if(esPropietaria) FormularioProductoScreen(it.arguments!!.getInt("id"),catalogoGestion) { nav.popBackStack() } else Vacio("Acceso exclusivo para la propietaria.")
   }
   composable(Routes.PRODUCTO_QR,arguments = listOf(navArgument("id") { type = NavType.IntType })) {
    if(esPropietaria) ProductoQrScreen(it.arguments!!.getInt("id"),catalogoGestion) else Vacio("Acceso exclusivo para la propietaria.")
   }
   composable(Routes.INICIO) { InicioScreen(tienda,{ ir(Routes.CATALOGO) },{ ir("detalle/$it") },{ ir(Routes.QR) }) }
   composable(Routes.CATALOGO) { CatalogoScreen(tienda,detalle = { ir("detalle/$it") }) }
   composable(Routes.FAVORITOS) { CatalogoScreen(tienda,soloFavoritos = true,detalle = { ir("detalle/$it") }) }
   composable(Routes.CARRO) { CarroScreen(tienda,{ ir(Routes.SOLICITUD) },{ ir(Routes.CATALOGO) }) }
   composable(Routes.DETALLE,arguments = listOf(navArgument("id") { type = NavType.IntType })) { DetalleScreen(it.arguments!!.getInt("id"),tienda,soloConsulta = esPropietaria, invitado = usuario == null, iniciarSesion = { volverProducto = it.arguments!!.getInt("id"); ir(Routes.LOGIN) }) { ir(Routes.CARRO) } }
   composable(Routes.SOLICITUD) { SolicitudScreen(tienda,usuario?.direccion.orEmpty()) { id -> nav.navigate("confirmacion/$id") { popUpTo(Routes.CARRO) } } }
   composable(Routes.CONFIRMACION,arguments = listOf(navArgument("id") { type = NavType.IntType })) { ConfirmacionScreen(it.arguments!!.getInt("id"),{ ir(Routes.PEDIDOS) },{ ir(Routes.INICIO) }) }
   composable(Routes.PEDIDOS) { PedidosScreen(tienda) { ir("pedido/$it") } }
   composable(Routes.PEDIDO,arguments = listOf(navArgument("id") { type = NavType.IntType })) { PedidoDetalleScreen(it.arguments!!.getInt("id"),tienda) }
   composable(Routes.QR) { QrScreen(qr) { id -> ir("detalle/$id") } }
   composable(Routes.PERFIL) { PerfilScreen(usuario,{ ir(if(esPropietaria) Routes.GESTION else Routes.PEDIDOS) },{ ir(Routes.QR) },{ ir(Routes.GESTION_PRODUCTOS) }) { auth.salir() } }
  }
 } }
}
