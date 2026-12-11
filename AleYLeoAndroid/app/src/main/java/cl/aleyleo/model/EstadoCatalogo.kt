package cl.aleyleo.model
import androidx.room.Entity
import androidx.room.PrimaryKey
@Entity(tableName = "estado_catalogo")
data class EstadoCatalogo(@PrimaryKey val id: Int = 1)
