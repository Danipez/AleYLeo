package cl.aleyleo.view
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import cl.aleyleo.model.Usuario
import cl.aleyleo.model.Roles
@Composable
fun PerfilScreen(usuario: Usuario?, pedidos: () -> Unit, qr: () -> Unit, productos: () -> Unit, salir: () -> Unit) {
 Contenido {
  val propietaria = usuario?.rol == Roles.PROPIETARIA
  CabeceraMarca(if(propietaria) "Tu taller, conectado" else "Tu rincón artesanal", if(propietaria) "Organiza tus solicitudes y prepara cada creación." else "Todo lo que te inspira, en un solo lugar.")
  Sello(if(propietaria) "Propietaria" else "Cliente")
  Text(usuario?.nombre.orEmpty(),style = MaterialTheme.typography.titleLarge)
  Text(usuario?.mail.orEmpty()); Text(usuario?.direccion.orEmpty())
  Button(onClick = pedidos,modifier = Modifier.fillMaxWidth()) { Text(if(propietaria) "Gestionar pedidos" else "Mis solicitudes y estados") }
  if(propietaria) OutlinedButton(onClick = productos,modifier = Modifier.fillMaxWidth()) { Text("Administrar productos y códigos QR") }
  else OutlinedButton(onClick = qr,modifier = Modifier.fillMaxWidth()) { Text("Escanear producto") }
  Text("Ale y Leo · artesanías",style = MaterialTheme.typography.titleLarge)
  Text("Creaciones con identidad, materiales que inspiran y detalles que hacen especial lo cotidiano.")
  TextButton(onClick = salir) { Text("Cerrar sesión") }
 }
}
