package cl.aleyleo
import cl.aleyleo.model.CodigoProducto
import org.junit.Test
import org.junit.Assert.*
class CodigoProductoTest {
 @Test fun conservaIdentificadorDelProducto() {
  for(id in listOf(1,8,9,250,Int.MAX_VALUE)) assertEquals(id,CodigoProducto.obtenerId(CodigoProducto.crear(id)))
 }
 @Test fun rechazaCodigosAjenosYManipulados() {
  for(valor in listOf("https://example.com","aleyleo://producto/0","aleyleo://producto/-1","aleyleo://producto/1/extra","aleyleo://producto/999999999999999","aleyleo://producto/1?destino=otro","","1")) assertNull(valor,CodigoProducto.obtenerId(valor))
 }
}
