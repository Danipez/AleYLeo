package cl.aleyleo.util
import android.content.Context
import android.graphics.*
import android.media.ExifInterface
import android.net.Uri
import androidx.core.content.FileProvider
import java.io.File
import java.util.UUID
object ImagenesProducto {
 fun esLocal(valor: String) = Regex("local:[a-f0-9-]{36}\\.jpg").matches(valor)
 fun archivo(context: Context, valor: String): File {
  require(esLocal(valor)) { "Fotografía no válida." }
  return File(File(context.filesDir,"productos").also { it.mkdirs() },valor.removePrefix("local:"))
 }
 fun nuevaCaptura(context: Context): String {
  val token = "local:${UUID.randomUUID()}.jpg"
  archivo(context,token).createNewFile()
  return token
 }
 fun uri(context: Context, token: String): Uri = FileProvider.getUriForFile(context,"${context.packageName}.archivos",archivo(context,token))
 fun importar(context: Context, uri: Uri): String {
  val limites = BitmapFactory.Options().apply { inJustDecodeBounds = true }
  context.contentResolver.openInputStream(uri).use { BitmapFactory.decodeStream(it,null,limites) }
  require(limites.outWidth > 0 && limites.outHeight > 0) { "No se pudo leer la fotografía." }
  val opciones = BitmapFactory.Options().apply { inSampleSize = 1 }
  while(maxOf(limites.outWidth,limites.outHeight)/opciones.inSampleSize > 1800) opciones.inSampleSize *= 2
  val original = context.contentResolver.openInputStream(uri).use { BitmapFactory.decodeStream(it,null,opciones) } ?: error("Fotografía no válida.")
  val orientacion = try { context.contentResolver.openInputStream(uri).use { ExifInterface(it!!).getAttributeInt(ExifInterface.TAG_ORIENTATION,ExifInterface.ORIENTATION_NORMAL) } } catch(e: Exception) { ExifInterface.ORIENTATION_NORMAL }
  val matriz = Matrix()
  when(orientacion) {
   ExifInterface.ORIENTATION_FLIP_HORIZONTAL -> matriz.setScale(-1f,1f)
   ExifInterface.ORIENTATION_ROTATE_180 -> matriz.setRotate(180f)
   ExifInterface.ORIENTATION_FLIP_VERTICAL -> matriz.setScale(1f,-1f)
   ExifInterface.ORIENTATION_TRANSPOSE -> { matriz.setRotate(90f); matriz.postScale(-1f,1f) }
   ExifInterface.ORIENTATION_ROTATE_90 -> matriz.setRotate(90f)
   ExifInterface.ORIENTATION_TRANSVERSE -> { matriz.setRotate(-90f); matriz.postScale(-1f,1f) }
   ExifInterface.ORIENTATION_ROTATE_270 -> matriz.setRotate(-90f)
  }
  val imagen = if(matriz.isIdentity) original else Bitmap.createBitmap(original,0,0,original.width,original.height,matriz,true)
  val token = "local:${UUID.randomUUID()}.jpg"
  val destino = archivo(context,token)
  try { destino.outputStream().use { require(imagen.compress(Bitmap.CompressFormat.JPEG,88,it)) }; return token }
  catch(e: Exception) { destino.delete(); throw e }
  finally { if(imagen !== original) imagen.recycle(); original.recycle() }
 }
 fun cargar(context: Context, token: String): Bitmap? {
  val file = archivo(context,token)
  if(!file.exists()) return null
  return BitmapFactory.decodeFile(file.absolutePath)
 }
}
