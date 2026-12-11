package cl.aleyleo.model
import androidx.room.Entity
import androidx.room.PrimaryKey
@Entity(tableName = "producto")
data class Producto(@PrimaryKey(autoGenerate = true) val id: Int = 0, val nombre: String, val descripcion: String,
 val material: String, val categoria: String, val precio: Int, val stock: Int, val imagen: String)
