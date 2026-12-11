package cl.aleyleo.network
import cl.aleyleo.model.Producto
import okhttp3.MultipartBody
import okhttp3.ResponseBody
import retrofit2.Response
import retrofit2.http.*
data class CuentaRemota(val id: Int,val nombre: String,val mail: String,val direccion: String,val rol: String)
data class RegistroRemoto(val nombre: String,val mail: String,val direccion: String,val pass: String)
data class LineaRemota(val productoId: Int,val cantidad: Int)
data class SolicitudRemota(val direccion: String,val notas: String,val lineas: List<LineaRemota>,val clave: String)
data class DetalleRemoto(val productoId: Int,val nombre: String,val precio: Int,val cantidad: Int)
data class PedidoRemoto(val id: Int,val usuarioId: Int,val cliente: String,val clienteNombre: String,val direccion: String,val notas: String?,val fecha: String,val estado: String,val pago: String,val total: Int,val detalles: List<DetalleRemoto>)
interface ApiService {
 @GET("api/salud") suspend fun salud(): Map<String,String>
 @POST("api/auth/registro") suspend fun registrar(@Body registro: RegistroRemoto): CuentaRemota
 @GET("api/auth/me") suspend fun perfil(@Header("Authorization") autorizacion: String): CuentaRemota
 @GET("api/productos") suspend fun productos(): List<Producto>
 @GET("api/productos/{id}") suspend fun producto(@Path("id") id: Int): Producto
 @POST("api/admin/productos") suspend fun crear(@Header("Authorization") a: String,@Body producto: Producto): Producto
 @PUT("api/admin/productos/{id}") suspend fun editar(@Header("Authorization") a: String,@Path("id") id: Int,@Body producto: Producto): Producto
 @DELETE("api/admin/productos/{id}") suspend fun eliminar(@Header("Authorization") a: String,@Path("id") id: Int): Response<Unit>
 @Multipart @POST("api/admin/imagenes") suspend fun imagen(@Header("Authorization") a: String,@Part archivo: MultipartBody.Part): Map<String,String>
 @GET suspend fun descargar(@Url ruta: String): ResponseBody
 @GET("api/pedidos") suspend fun pedidos(@Header("Authorization") a: String): List<PedidoRemoto>
 @GET("api/admin/pedidos") suspend fun pedidosAdmin(@Header("Authorization") a: String): List<PedidoRemoto>
 @POST("api/pedidos") suspend fun confirmar(@Header("Authorization") a: String,@Body solicitud: SolicitudRemota): PedidoRemoto
 @PATCH("api/admin/pedidos/{id}/estado") suspend fun avanzar(@Header("Authorization") a: String,@Path("id") id: Int,@Body estado: Map<String,String>): PedidoRemoto
}
