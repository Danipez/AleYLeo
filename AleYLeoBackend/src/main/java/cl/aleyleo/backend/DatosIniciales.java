package cl.aleyleo.backend;

import org.springframework.context.annotation.*;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import java.util.List;
@Configuration
public class DatosIniciales {
 @Bean CommandLineRunner iniciar(ProductoRepository productos,UsuarioRepository usuarios,PasswordEncoder encoder,InicializacionRepository inicializacion, @org.springframework.beans.factory.annotation.Value("${app.admin.mail}") String adminMail,@org.springframework.beans.factory.annotation.Value("${app.admin.password}") String adminPass) { return args -> {
  if(!inicializacion.existsById(1)) { if(productos.count()==0) productos.saveAll(List.of(
   new Producto("Tazón Tierra","Pieza modelada y esmaltada a mano. Cada acabado es único.","Cerámica esmaltada","Cerámica","tazon",8500,8),
   new Producto("Cuenco del Valle","Un pequeño cuenco para tu mesa","Greda torneada","Cerámica","cuenco",6500,6),
   new Producto("Aros de Cobre","Aros ligeros inspirados en hojas","Cobre martillado","Accesorios","aros",12000,5),
   new Producto("Pulsera Semilla","Pulsera tejida con cuentas","Algodón y madera","Accesorios","pulsera",4500,12),
   new Producto("Telar Amanecer","Textura para tu hogar","Lana y algodón","Textiles","telar",22000,3),
   new Producto("Bolso Trama","Bolso tejido para cada día","Algodón tejido","Textiles","bolso",18000,4),
   new Producto("Macetero Raíz","Planta no incluida","Cerámica artesanal","Decoración","macetero",14000,7),
   new Producto("Bandeja Nativa","Terminación artesanal","Madera recuperada","Decoración","bandeja",16000,0)
  )); inicializacion.save(new Inicializacion(1)); }
  if(usuarios.findByMail(adminMail).isEmpty()) { Usuario u=new Usuario();u.nombre="Propietaria";u.mail=adminMail;u.direccion="Calle Ficticia 123";u.hash=encoder.encode(adminPass);u.rol="ADMIN";usuarios.save(u); }
 }; }
}
