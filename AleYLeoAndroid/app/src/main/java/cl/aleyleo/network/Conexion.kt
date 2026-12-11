package cl.aleyleo.network
import android.content.Context
import cl.aleyleo.database.AppDatabase
import cl.aleyleo.model.*
import cl.aleyleo.util.ImagenesProducto
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import androidx.room.withTransaction
import okhttp3.*
import okhttp3.RequestBody.Companion.asRequestBody
import okhttp3.MediaType.Companion.toMediaType
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import retrofit2.HttpException
import java.util.concurrent.TimeUnit
import java.util.UUID
import java.time.Instant
import java.io.File
import java.io.IOException
object Conexion {
 private lateinit var context: Context
 private val mutex = Mutex()
 private val _estado = MutableStateFlow("Conectando con la tienda…")
 val estado = _estado.asStateFlow()
 private var autorizacion: String? = null
 var cuenta: CuentaRemota? = null; private set
 private var servicio: ApiService? = null
 private val prefs get() = context.getSharedPreferences("conexion",Context.MODE_PRIVATE)
 val direccion get() = prefs.getString("servidor","http://10.0.2.2:8080/")!!
 fun iniciar(c: Context) { context = c.applicationContext }
 private fun api(): ApiService = servicio ?: Retrofit.Builder().baseUrl(direccion).client(OkHttpClient.Builder().connectTimeout(8,TimeUnit.SECONDS).readTimeout(20,TimeUnit.SECONDS).writeTimeout(30,TimeUnit.SECONDS).build()).addConverterFactory(GsonConverterFactory.create()).build().create(ApiService::class.java).also { servicio = it }
 suspend fun configurar(valor: String) {
  val uri = android.net.Uri.parse(valor.trim())
  require(uri.scheme in listOf("http","https") && !uri.host.isNullOrBlank() && uri.userInfo == null && uri.query == null && uri.fragment == null && (uri.path.isNullOrBlank() || uri.path == "/")) { "Escribe una dirección como http://192.168.1.10:8080" }
  val nueva = valor.trim().trimEnd('/')+"/"
  mutex.withLock {
  if(nueva != direccion) {
   require(cuenta == null) { "Cierra la sesión antes de cambiar de tienda." }
   withContext(Dispatchers.IO) { AppDatabase.getDatabase(context).clearAllTables() }
   prefs.edit().clear().putString("servidor",nueva).commit(); servicio = null
  }
  }
  ejecutar { api().salud() }; sincronizar()
 }
 private suspend fun <T> ejecutar(accion: suspend () -> T): T {
  try { return accion() }
  catch(e: HttpException) {
   val texto = runCatching { org.json.JSONObject(e.response()?.errorBody()?.string().orEmpty()).optString("mensaje") }.getOrDefault("")
   throw IllegalArgumentException(texto.ifBlank { when(e.code()) { 401 -> "Correo o contraseña incorrectos, o sesión no válida.";403 -> "Tu cuenta no tiene permiso para esta acción.";404 -> "El registro ya no está disponible.";else -> "No se pudo completar la operación. Intenta nuevamente." } })
  } catch(e: IOException) { throw IOException("No se pudo conectar con la tienda. Revisa la conexión y la dirección del servidor.",e) }
 }
 private fun acceso() = autorizacion ?: error("Inicia sesión para continuar.")
 private fun usuario(c: CuentaRemota) = Usuario(c.id,c.nombre,c.mail,c.direccion,"","",if(c.rol == "ADMIN") Roles.PROPIETARIA else Roles.CLIENTE)
 suspend fun registrar(nombre: String,mail: String,direccion: String,pass: String) { ejecutar { api().registrar(RegistroRemoto(nombre.trim(),mail.trim().lowercase(),direccion.trim(),pass)) } }
 suspend fun login(mail: String,pass: String): Usuario {
  val a = Credentials.basic(mail.trim().lowercase(),pass)
  val c = ejecutar { api().perfil(a) }
  AppDatabase.getDatabase(context).usuarioDao().guardarRemoto(usuario(c))
  autorizacion = a; cuenta = c
  runCatching { sincronizar() }
  return usuario(c)
 }
 fun salir() { autorizacion = null;cuenta = null }
 suspend fun sincronizar() = mutex.withLock {
  try {
   val db = AppDatabase.getDatabase(context)
   val productos = ejecutar { api().productos() }
   val c = cuenta
   val pedidos = if(c != null) ejecutar { if(c.rol == "ADMIN") api().pedidosAdmin(acceso()) else api().pedidos(acceso()) } else emptyList()
   productos.filter { it.imagen.startsWith("/api/imagenes/") }.forEach { p -> runCatching { cachearImagen(p.imagen) } }
   db.withTransaction {
    val ids = productos.map { it.id }.toSet()
    (db.productoDao().ids().filter { it !in ids }).forEach { id -> db.carroDao().eliminarPorProducto(id);db.favoritoDao().eliminarPorProducto(id);db.productoDao().productoEliminar(id) }
    db.productoDao().guardarRemotos(productos)
    pedidos.forEach { p ->
     if(c?.id != p.usuarioId) db.usuarioDao().guardarRemoto(Usuario(p.usuarioId,p.clienteNombre,p.cliente,p.direccion,"","",Roles.CLIENTE))
     guardarPedido(db,p)
    }
   }
   _estado.value = "Tienda actualizada"
  } catch(e: kotlinx.coroutines.CancellationException) { throw e }
  catch(e: Exception) { _estado.value = "Sin conexión · mostrando datos guardados"; throw e }
 }
 private suspend fun guardarPedido(db: AppDatabase,p: PedidoRemoto) {
  db.pedidoDao().guardarRemotos(listOf(Pedido(p.id,p.usuarioId,Instant.parse(p.fecha).toEpochMilli(),p.direccion,p.notas.orEmpty(),p.total,p.estado,p.pago)))
  db.pedidoDao().guardarDetallesRemotos(p.detalles.map { PedidoDetalle(p.id,it.productoId,it.nombre,it.precio,it.cantidad) })
 }
 fun imagenCache(ruta: String): File { require(Regex("/api/imagenes/[a-f0-9-]{36}\\.jpg").matches(ruta));return File(File(context.filesDir,"remotas").also { it.mkdirs() },ruta.substringAfterLast('/')) }
 private suspend fun cachearImagen(ruta: String) = withContext(Dispatchers.IO) {
  val f=imagenCache(ruta);if(!f.exists()) { val bytes=api().descargar(ruta.removePrefix("/")).use { it.bytes() };val tmp=File(f.path+".tmp");tmp.writeBytes(bytes);check(tmp.renameTo(f)) }
 }
 suspend fun resolver(id: Int): Producto {
  try { val p=ejecutar { api().producto(id) };AppDatabase.getDatabase(context).productoDao().guardarRemotos(listOf(p));if(p.imagen.startsWith("/api/imagenes/"))runCatching {cachearImagen(p.imagen)};return p }
  catch(e: IOException) { return AppDatabase.getDatabase(context).productoDao().productoObtener(id) ?: throw e }
 }
 suspend fun guardar(producto: Producto): Int {
  var p=producto
  if(ImagenesProducto.esLocal(p.imagen)) {
   val f=ImagenesProducto.archivo(context,p.imagen)
   val parte=MultipartBody.Part.createFormData("archivo",f.name,f.asRequestBody("image/jpeg".toMediaType()))
   val imagen=ejecutar { api().imagen(acceso(),parte) }["imagen"] ?: error("No se pudo guardar la fotografía")
   p=p.copy(imagen=imagen)
  }
  val guardado=ejecutar { if(p.id==0)api().crear(acceso(),p) else api().editar(acceso(),p.id,p) }
  sincronizar();return guardado.id
 }
 suspend fun eliminar(id: Int) { ejecutar { val res=api().eliminar(acceso(),id);if(!res.isSuccessful)throw HttpException(res) };sincronizar() }
 suspend fun avanzar(id: Int,estado: String) { ejecutar { api().avanzar(acceso(),id,mapOf("estado" to estado)) };sincronizar() }
 suspend fun confirmar(usuarioId: Int,direccion: String,notas: String): Int {
  require(cuenta?.id == usuarioId && cuenta?.rol == "CLIENTE") { "Inicia sesión como cliente." }
  require(direccion.trim().length in 5..200) { "Completa la dirección (5 a 200 caracteres)." }
  require(notas.length<=500) { "Las notas no pueden superar 500 caracteres." }
  val db=AppDatabase.getDatabase(context);val lineas=db.carroDao().carroObtener(usuarioId).sortedBy { it.productoId }
  require(lineas.isNotEmpty()) { "Tu carro está vacío." }
  val firma = listOf(usuarioId,direccion.trim(),notas.trim(),lineas.map { "${it.productoId}:${it.cantidad}" }).joinToString("|")
  val clave = if(prefs.getString("firma",null)==firma) prefs.getString("clave",null)!! else UUID.randomUUID().toString().also { prefs.edit().putString("firma",firma).putString("clave",it).commit() }
  val pedido=ejecutar {api().confirmar(acceso(),SolicitudRemota(direccion.trim(),notas.trim(),lineas.map {LineaRemota(it.productoId,it.cantidad)},clave))}
  db.withTransaction { guardarPedido(db,pedido);db.carroDao().carroVaciar(usuarioId) }
  prefs.edit().remove("firma").remove("clave").commit()
  runCatching { sincronizar() }
  return pedido.id
 }
}
