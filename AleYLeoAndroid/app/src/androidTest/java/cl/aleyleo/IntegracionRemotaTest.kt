package cl.aleyleo
import androidx.test.platform.app.InstrumentationRegistry
import cl.aleyleo.database.AppDatabase
import cl.aleyleo.network.Conexion
import cl.aleyleo.model.*
import cl.aleyleo.repository.TiendaRepository
import cl.aleyleo.repository.PropietariaRepository
import cl.aleyleo.util.ImagenesProducto
import android.graphics.Bitmap
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.flow.first
import org.junit.Test
import org.junit.Assert.*
import java.util.UUID
class IntegracionRemotaTest {
 @Test fun fotoPedidoEntreCuentasStockHistorialYRoom() = runBlocking {
  val context=InstrumentationRegistry.getInstrumentation().targetContext
  Conexion.iniciar(context);Conexion.salir();Conexion.configurar("http://10.0.2.2:8080")
  val db=AppDatabase.getDatabase(context)
  val admin=Conexion.login("propietaria@aleyleo.local","Artesania2026!")
  val token=ImagenesProducto.nuevaCaptura(context)
  ImagenesProducto.archivo(context,token).outputStream().use { Bitmap.createBitmap(64,64,Bitmap.Config.ARGB_8888).apply {eraseColor(android.graphics.Color.rgb(153,86,56))}.compress(Bitmap.CompressFormat.JPEG,90,it) }
  val adminRepo=PropietariaRepository(db)
  val id=adminRepo.guardarProducto(admin.id,Producto(nombre="Cuenco de prueba",descripcion="Pieza de cerámica elaborada a mano",material="Cerámica esmaltada",categoria="Cerámica",precio=12900,stock=3,imagen=token))
  val foto=db.productoDao().productoObtener(id)!!.imagen
  assertTrue(foto.startsWith("/api/imagenes/"));assertTrue(Conexion.imagenCache(foto).exists())
  Conexion.salir()
  val correo="android${UUID.randomUUID()}@example.com"
  Conexion.registrar("Camila Rojas",correo,"Los Robles 123","Cliente2026!")
  val cliente=Conexion.login(correo,"Cliente2026!")
  val tienda=TiendaRepository(db);val producto=Conexion.resolver(id)
  tienda.favorito(cliente.id,id,false);tienda.cantidad(cliente.id,producto,2)
  assertTrue(id in tienda.favoritos(cliente.id).first());assertEquals(2,tienda.carro(cliente.id).first().single().cantidad)
  val pedidoId=tienda.confirmar(cliente.id,"Los Robles 123","Entregar en portería")
  assertEquals(25800,db.pedidoDao().pedidoObtener(pedidoId)!!.total)
  assertEquals("RECIBIDA",db.pedidoDao().pedidoObtener(pedidoId)!!.estado)
  assertTrue(tienda.carro(cliente.id).first().isEmpty())
  assertEquals(1,db.productoDao().productoObtener(id)!!.stock)
  Conexion.salir();Conexion.login("propietaria@aleyleo.local","Artesania2026!")
  assertTrue(adminRepo.pedidos(admin.id).first().any {it.pedido.id==pedidoId && it.clienteMail==correo})
  try {adminRepo.eliminarProducto(admin.id,id);fail("Debe bloquear la eliminación")}catch(_:IllegalArgumentException){}
  adminRepo.avanzar(admin.id,pedidoId);adminRepo.avanzar(admin.id,pedidoId);adminRepo.eliminarProducto(admin.id,id)
  assertNull(db.productoDao().productoObtener(id))
  assertEquals("Cuenco de prueba",db.pedidoDao().detallesListar(pedidoId).first().single().nombre)
  Conexion.salir();Conexion.login(correo,"Cliente2026!")
  assertEquals("FINALIZADA",tienda.pedidos(cliente.id).first().first {it.id==pedidoId}.estado)
  assertTrue(tienda.favoritos(cliente.id).first().isEmpty())
  Conexion.salir()
 }
}
