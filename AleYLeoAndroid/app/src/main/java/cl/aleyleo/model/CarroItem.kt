package cl.aleyleo.model
import androidx.room.Entity
@Entity(tableName = "carro", primaryKeys = ["usuarioId", "productoId"])
data class CarroItem(val usuarioId: Int, val productoId: Int, val cantidad: Int)
data class LineaCarro(val productoId: Int, val nombre: String, val precio: Int, val stock: Int, val cantidad: Int)
