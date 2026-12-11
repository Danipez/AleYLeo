package cl.aleyleo.database
import cl.aleyleo.model.Producto
// Catálogo inicial disponible sin conexión.
object CatalogoInicial {
 val productos = listOf(
  Producto(1,"Tazón Tierra", "Pieza modelada y esmaltada a mano. Cada acabado es único.","Cerámica esmaltada","Cerámica",8500,8,"tazon"),
  Producto(2,"Cuenco del Valle", "Un pequeño cuenco para acompañar tu mesa.","Cerámica esmaltada","Cerámica",6500,6,"cuenco"),
  Producto(3,"Aros Aurora", "Aros ligeros inspirados en las hojas del bosque.","Metal trabajado","Accesorios",12000,5,"aros"),
  Producto(4,"Pulsera Destello", "Un detalle luminoso para combinar y regalar.","Metal y cuentas decorativas","Accesorios",4500,12,"pulsera"),
  Producto(5,"Macramé Amanecer", "Textura y tonos cálidos para un rincón de tu hogar.","Algodón anudado","Textiles",22000,3,"telar"),
  Producto(6,"Bolso Trama", "Bolso tejido para llevar lo esencial cada día.","Algodón tejido","Textiles",18000,4,"bolso"),
  Producto(7,"Macetero Raíz", "Macetero decorativo, planta no incluida.","Cerámica artesanal","Decoración",14000,7,"macetero"),
  Producto(8,"Bandeja Nativa", "Bandeja decorativa con acabado envejecido para tu hogar.","Acabado artesanal","Decoración",16000,0,"bandeja")
 )
}
