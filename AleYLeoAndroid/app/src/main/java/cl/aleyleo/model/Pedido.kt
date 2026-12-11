package cl.aleyleo.model
import androidx.room.*
@Entity(tableName = "pedido")
data class Pedido(@PrimaryKey(autoGenerate = true) val id: Int = 0, val usuarioId: Int,
 val fecha: Long, val direccion: String, val notas: String, val total: Int,
 val estado: String = "GENERADA LOCAL", val pago: String = "SIMULADO")
@Entity(tableName = "pedido_detalle", primaryKeys = ["pedidoId", "productoId"])
data class PedidoDetalle(val pedidoId: Int, val productoId: Int, val nombre: String, val precio: Int, val cantidad: Int)
