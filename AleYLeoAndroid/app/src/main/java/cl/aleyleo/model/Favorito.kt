package cl.aleyleo.model
import androidx.room.Entity
@Entity(tableName = "favorito", primaryKeys = ["usuarioId", "productoId"])
data class Favorito(val usuarioId: Int, val productoId: Int)
