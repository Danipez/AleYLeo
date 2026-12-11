package cl.aleyleo.model
import androidx.room.Embedded
data class PedidoResumen(@Embedded val pedido: Pedido, val clienteNombre: String, val clienteMail: String, val unidades: Int)
object EstadosPedido {
 const val GENERADA = "GENERADA LOCAL"
 const val RECIBIDA = "RECIBIDA"
 const val PREPARACION = "EN PREPARACIÓN"
 const val FINALIZADA = "FINALIZADA"
 fun siguiente(actual: String): String? = when(actual) {
  GENERADA -> RECIBIDA
  RECIBIDA -> PREPARACION
  PREPARACION -> FINALIZADA
  else -> null
 }
}
