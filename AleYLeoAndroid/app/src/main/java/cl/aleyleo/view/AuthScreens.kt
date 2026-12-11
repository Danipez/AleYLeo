package cl.aleyleo.view
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.unit.dp
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import kotlinx.coroutines.launch
import cl.aleyleo.viewmodel.AuthViewModel
import cl.aleyleo.viewmodel.EnlaceProductoViewModel
@Composable
fun LoginScreen(vm: AuthViewModel, enlaces: EnlaceProductoViewModel? = null, entrar: () -> Unit, escanear: (() -> Unit)? = null, registro: () -> Unit) {
 var configurar by remember { mutableStateOf(false) }
 var servidor by remember { mutableStateOf(cl.aleyleo.network.Conexion.direccion) }
 var conexionMensaje by remember { mutableStateOf("") }
 var probando by remember { mutableStateOf(false) }
 val scope = rememberCoroutineScope()
 var mail by rememberSaveable { mutableStateOf("") }
 var pass by rememberSaveable { mutableStateOf("") }
 val error by vm.error.collectAsStateWithLifecycle()
 val ocupado by vm.ocupado.collectAsStateWithLifecycle()
 Contenido {
  CabeceraMarca("Hecho a mano,\nelegido por ti", "Piezas con historia para acompañar tu día a día.")
  Sello("Diseño artesanal · detalles únicos")
  TextButton(onClick = { configurar = true }) { Text("Conexión con la tienda") }
  Text("Qué bueno verte", style = MaterialTheme.typography.headlineMedium)
  Text("Accede a tu cuenta de cliente o propietaria.", style = MaterialTheme.typography.bodyMedium)
  escanear?.let { TextButton(onClick = it) { Text("Escanear producto sin iniciar sesión") } }
  Campo(mail,{ mail = it },"Correo electrónico")
  OutlinedTextField(pass,{ pass = it },label = { Text("Contraseña") },visualTransformation = PasswordVisualTransformation(),modifier = Modifier.fillMaxWidth(),singleLine = true)
  Aviso(error)
  Button(onClick = { vm.login(mail,pass,entrar) }, enabled = !ocupado, modifier = Modifier.fillMaxWidth()) { Text(if(ocupado) "Ingresando…" else "Iniciar sesión") }
  TextButton(onClick = { vm.limpiarError(); registro() }) { Text("¿No tienes cuenta? Regístrate") }
 }
 if(configurar) AlertDialog(onDismissRequest = { if(!probando) configurar = false },title = { Text("Conexión con la tienda") },text = { Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
  Text("En un teléfono usa la dirección del computador, por ejemplo http://192.168.1.10:8080. En el emulador usa http://10.0.2.2:8080.")
  Campo(servidor,{servidor=it},"Dirección del servidor")
  Text("Cambiar de tienda borra la copia local, favoritos y carro de la tienda anterior. No elimina información del servidor.",style=MaterialTheme.typography.bodySmall)
  Text(conexionMensaje)
 } },confirmButton = { TextButton(enabled = !probando,onClick = { probando=true;conexionMensaje="Comprobando…";scope.launch { try {cl.aleyleo.network.Conexion.configurar(servidor);conexionMensaje="Conexión disponible";configurar=false} catch(e: Exception) {conexionMensaje=e.message.orEmpty()} finally {probando=false} } }) {Text(if(probando) "Comprobando…" else "Guardar y conectar")} },dismissButton={TextButton(enabled = !probando,onClick={configurar=false}){Text("Cerrar")}})

}
@Composable
fun RegistroScreen(vm: AuthViewModel, listo: () -> Unit) {
 var nombre by rememberSaveable { mutableStateOf("") }
 var mail by rememberSaveable { mutableStateOf("") }
 var direccion by rememberSaveable { mutableStateOf("") }
 var pass by rememberSaveable { mutableStateOf("") }
 var repetir by rememberSaveable { mutableStateOf("") }
 var errorLocal by rememberSaveable { mutableStateOf("") }
 val error by vm.error.collectAsStateWithLifecycle()
 val ocupado by vm.ocupado.collectAsStateWithLifecycle()
 Contenido {
  Text("Crea tu cuenta",style = MaterialTheme.typography.headlineMedium)
  Text("Guarda tus piezas favoritas y encuentra todo lo que te inspira en un solo lugar.")
  Campo(nombre,{ nombre = it },"Nombre completo")
  Campo(mail,{ mail = it },"Correo electrónico")
  Campo(direccion,{ direccion = it },"Dirección")
  OutlinedTextField(pass,{ pass = it },label = { Text("Contraseña (mínimo 8 caracteres)") },visualTransformation = PasswordVisualTransformation(),modifier = Modifier.fillMaxWidth(),singleLine = true)
  OutlinedTextField(repetir,{ repetir = it },label = { Text("Repetir contraseña") },visualTransformation = PasswordVisualTransformation(),modifier = Modifier.fillMaxWidth(),singleLine = true)
  Aviso(errorLocal.ifBlank { error })
  Button(onClick = { if(pass != repetir) errorLocal = "Las contraseñas no coinciden." else { errorLocal = ""; vm.registrar(nombre,mail,direccion,pass,listo) } }, enabled = !ocupado,modifier = Modifier.fillMaxWidth()) { Text(if(ocupado) "Guardando…" else "Registrarme") }
 }
}
