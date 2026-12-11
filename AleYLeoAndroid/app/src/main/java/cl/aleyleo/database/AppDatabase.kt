package cl.aleyleo.database
import android.content.Context
import androidx.room.*
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase
import cl.aleyleo.dao.*
import cl.aleyleo.model.*
@Database(entities = [Usuario::class, Producto::class, Favorito::class, CarroItem::class, Pedido::class, PedidoDetalle::class, EstadoCatalogo::class], version = 4, exportSchema = false)
abstract class AppDatabase : RoomDatabase() {
 abstract fun usuarioDao(): UsuarioDao
 abstract fun productoDao(): ProductoDao
 abstract fun favoritoDao(): FavoritoDao
 abstract fun carroDao(): CarroDao
 abstract fun pedidoDao(): PedidoDao
 companion object {
  val MIGRATION_1_2 = object : Migration(1, 2) {
   override fun migrate(db: SupportSQLiteDatabase) {
    db.execSQL("ALTER TABLE usuario ADD COLUMN rol TEXT NOT NULL DEFAULT 'CLIENTE'")
   }
  }
  val MIGRATION_2_3 = object : Migration(2, 3) {
   override fun migrate(db: SupportSQLiteDatabase) {
    db.execSQL("CREATE TABLE producto_nueva (id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, nombre TEXT NOT NULL, descripcion TEXT NOT NULL, material TEXT NOT NULL, categoria TEXT NOT NULL, precio INTEGER NOT NULL, stock INTEGER NOT NULL, imagen TEXT NOT NULL)")
    db.execSQL("INSERT INTO producto_nueva SELECT id, nombre, descripcion, material, categoria, precio, stock, imagen FROM producto")
    db.execSQL("DROP TABLE producto")
    db.execSQL("ALTER TABLE producto_nueva RENAME TO producto")
   }
  }
  val MIGRATION_3_4 = object : Migration(3, 4) {
   override fun migrate(db: SupportSQLiteDatabase) {
    db.execSQL("CREATE TABLE IF NOT EXISTS estado_catalogo (id INTEGER NOT NULL PRIMARY KEY)")
    db.execSQL("INSERT INTO estado_catalogo (id) SELECT 1 WHERE EXISTS (SELECT 1 FROM producto)")
   }
  }
  @Volatile private var INSTANCE: AppDatabase? = null
  fun getDatabase(context: Context): AppDatabase = INSTANCE ?: synchronized(this) {
   INSTANCE ?: Room.databaseBuilder(context.applicationContext, AppDatabase::class.java, "db_aleyleo_conectada").addMigrations(MIGRATION_1_2,MIGRATION_2_3,MIGRATION_3_4).build().also { INSTANCE = it }
  }
 }
}
