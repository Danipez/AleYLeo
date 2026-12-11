package cl.aleyleo
import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.test.espresso.Espresso
import org.junit.Rule
import org.junit.Test
class NavegacionTest {
 @get:Rule val regla=createAndroidComposeRule<MainActivity>()
 fun esperar(texto: String) { regla.waitUntil(25000) {regla.onAllNodesWithText(texto).fetchSemanticsNodes().isNotEmpty()} }
 fun pulsar(texto: String) { regla.onNodeWithText(texto).performScrollTo().performClick() }
 fun escribir(texto: String,valor: String) { regla.onNodeWithText(texto).performScrollTo().performTextReplacement(valor) }
 @Test fun registroFavoritosSolicitudYResumenRemotos() {
  val correo="video${System.currentTimeMillis()}@example.com"
  pulsar("¿No tienes cuenta? Regístrate")
  escribir("Nombre completo","Camila Rojas");escribir("Correo electrónico",correo);escribir("Dirección","Los Robles 123")
  escribir("Contraseña (mínimo 8 caracteres)","Cliente2026!");escribir("Repetir contraseña","Cliente2026!")
  Espresso.closeSoftKeyboard();pulsar("Registrarme");esperar("Qué bueno verte")
  escribir("Correo electrónico",correo);escribir("Contraseña","Cliente2026!");Espresso.closeSoftKeyboard();pulsar("Iniciar sesión")
  esperar("Explorar catálogo");pulsar("Explorar catálogo");escribir("Buscar artesanías","Tazón");Espresso.closeSoftKeyboard()
  esperar("Ver detalle");pulsar("Ver detalle");pulsar("Guardar en favoritos")
  pulsar("Agregar al carro");esperar("Carro (1)");pulsar("Revisar mi carro");pulsar("Continuar solicitud")
  regla.onNode(isToggleable()).performScrollTo().performClick();pulsar("Enviar solicitud")
  esperar("¡La tienda recibió tu solicitud!");pulsar("Ver mis solicitudes");pulsar("Consultar detalle y estado")
  regla.onNodeWithText("Estado: Recibida").assertExists()
  regla.onNodeWithText("Dirección: Los Robles 123").assertExists()
 }
}
