package cl.aleyleo.util
import android.graphics.Bitmap
import android.graphics.Color
import cl.aleyleo.model.CodigoProducto
import com.google.zxing.BarcodeFormat
import com.google.zxing.EncodeHintType
import com.google.zxing.qrcode.QRCodeWriter
import com.google.zxing.qrcode.decoder.ErrorCorrectionLevel
object ImagenQr {
 fun generar(productoId: Int, lado: Int = 1024): Bitmap {
  require(lado in 128..2048)
  val matriz = QRCodeWriter().encode(CodigoProducto.crear(productoId),BarcodeFormat.QR_CODE,lado,lado,
   mapOf(EncodeHintType.MARGIN to 4, EncodeHintType.ERROR_CORRECTION to ErrorCorrectionLevel.M))
  val pixeles = IntArray(lado*lado)
  for(y in 0 until lado) for(x in 0 until lado) pixeles[y*lado+x] = if(matriz[x,y]) Color.BLACK else Color.WHITE
  return Bitmap.createBitmap(pixeles,lado,lado,Bitmap.Config.ARGB_8888)
 }
}
