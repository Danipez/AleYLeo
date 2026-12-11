package cl.aleyleo.model
object CodigoProducto {
 fun crear(id: Int): String {
  require(id > 0) { "El producto necesita un identificador válido." }
  return "aleyleo://producto/$id"
 }
 fun obtenerId(contenido: String): Int? {
  if(contenido.length > 64) return null
  val valor = Regex("aleyleo://producto/([1-9][0-9]*)",RegexOption.IGNORE_CASE).matchEntire(contenido.trim()) ?: return null
  return valor.groupValues[1].toIntOrNull()?.takeIf { it > 0 }
 }
}
