package cl.aleyleo.model
import androidx.room.*
@Entity(tableName = "usuario", indices = [Index(value = ["mail"], unique = true)])
data class Usuario(@PrimaryKey(autoGenerate = true) val id: Int = 0,
 val nombre: String, val mail: String, val direccion: String, val hash: String, val sal: String,
 @ColumnInfo(defaultValue = "'CLIENTE'") val rol: String = Roles.CLIENTE)

object Roles {
 const val CLIENTE = "CLIENTE"
 const val PROPIETARIA = "PROPIETARIA"
}
