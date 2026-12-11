package cl.aleyleo
import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.lifecycle.ViewModelProvider
import cl.aleyleo.navigation.AppNavigation
import cl.aleyleo.ui.theme.AleYLeoTheme
import cl.aleyleo.viewmodel.EnlaceProductoViewModel
class MainActivity : ComponentActivity() {
 private val enlaces by lazy { ViewModelProvider(this)[EnlaceProductoViewModel::class.java] }
 override fun onCreate(savedInstanceState: Bundle?) {
  cl.aleyleo.network.Conexion.iniciar(applicationContext)
  super.onCreate(savedInstanceState)
  if(savedInstanceState == null) recibirEnlace(intent)
  enableEdgeToEdge()
  setContent { AleYLeoTheme { AppNavigation(enlaces = enlaces) } }
 }
 override fun onNewIntent(intent: Intent) {
  super.onNewIntent(intent)
  setIntent(intent)
  recibirEnlace(intent)
 }
 private fun recibirEnlace(intent: Intent?) {
  when(intent?.action) {
   Intent.ACTION_VIEW -> intent.dataString?.let { enlaces.recibir(it) }
   Intent.ACTION_SEND -> if(intent.type == "text/plain") intent.getCharSequenceExtra(Intent.EXTRA_TEXT)?.toString()?.let { enlaces.recibir(it) }
  }
 }
}
