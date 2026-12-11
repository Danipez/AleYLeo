package cl.aleyleo.util
import android.content.Context
import android.graphics.*
import android.os.*
import android.print.*
import android.print.pdf.PrintedPdfDocument
import android.text.Layout
import android.text.StaticLayout
import android.text.TextPaint
import cl.aleyleo.model.Producto
import java.io.FileOutputStream
class EtiquetaQrImpresion(private val context: Context, private val producto: Producto, private val codigo: Bitmap) : PrintDocumentAdapter() {
 private var atributos = PrintAttributes.Builder().setMediaSize(PrintAttributes.MediaSize.ISO_A4).build()
 fun crearDocumento(configuracion: PrintAttributes): PrintedPdfDocument {
  val documento = PrintedPdfDocument(context,configuracion)
  val pagina = documento.startPage(0)
  val canvas = pagina.canvas
  canvas.drawColor(Color.WHITE)
  val zona = pagina.info.contentRect
  canvas.translate(zona.left.toFloat(),zona.top.toFloat())
  val ancho = zona.width().toFloat()
  val texto = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.BLACK; textAlign = Paint.Align.CENTER; textSize = 24f; typeface = Typeface.create(Typeface.SERIF,Typeface.BOLD) }
  canvas.drawText("Ale y Leo",ancho/2,40f,texto)
  val nombre = StaticLayout.Builder.obtain(producto.nombre,0,producto.nombre.length,TextPaint(texto).apply { textSize = 21f; textAlign = Paint.Align.LEFT },ancho.toInt()).setAlignment(Layout.Alignment.ALIGN_CENTER).build()
  canvas.save();canvas.translate(0f,65f);nombre.draw(canvas);canvas.restore()
  val arriba = 85f+nombre.height
  val lado = minOf(ancho,380f)
  canvas.drawBitmap(codigo,null,RectF((ancho-lado)/2,arriba,(ancho+lado)/2,arriba+lado),Paint().apply { isFilterBitmap = false })
  texto.textSize=14f;texto.typeface=Typeface.DEFAULT
  canvas.drawText("Escanea con la app Ale y Leo",ancho/2,arriba+lado+32f,texto)
  texto.textSize=11f
  canvas.drawText("Fotografía · materiales · precio · disponibilidad",ancho/2,arriba+lado+54f,texto)
  documento.finishPage(pagina)
  return documento
 }
 override fun onLayout(oldAttributes: PrintAttributes?, newAttributes: PrintAttributes, cancellationSignal: CancellationSignal, callback: LayoutResultCallback, extras: Bundle?) {
  atributos = newAttributes
  if(cancellationSignal.isCanceled) { callback.onLayoutCancelled(); return }
  callback.onLayoutFinished(PrintDocumentInfo.Builder("Ale-y-Leo-producto-${producto.id}.pdf").setContentType(PrintDocumentInfo.CONTENT_TYPE_DOCUMENT).setPageCount(1).build(),oldAttributes != newAttributes)
 }
 override fun onWrite(pages: Array<out PageRange>, destination: ParcelFileDescriptor, cancellationSignal: CancellationSignal, callback: WriteResultCallback) {
  if(cancellationSignal.isCanceled) { callback.onWriteCancelled(); return }
  if(pages.none { it.start <= 0 && it.end >= 0 }) { callback.onWriteFinished(emptyArray()); return }
  try {
   val documento = crearDocumento(atributos)
   try {
    if(cancellationSignal.isCanceled) { callback.onWriteCancelled(); return }
    FileOutputStream(destination.fileDescriptor).use { documento.writeTo(it) }
   } finally { documento.close() }
   callback.onWriteFinished(arrayOf(PageRange(0,0)))
  } catch(e: Exception) { callback.onWriteFailed("No se pudo preparar la etiqueta para imprimir.") }
 }
}
