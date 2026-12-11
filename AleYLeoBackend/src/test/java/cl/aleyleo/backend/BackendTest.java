package cl.aleyleo.backend;
import org.junit.jupiter.api.*;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.mock.web.MockMultipartFile;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.*;
import static org.junit.jupiter.api.Assertions.*;
import java.util.*;
@SpringBootTest @AutoConfigureMockMvc @Transactional
class BackendTest {
 @Autowired MockMvc mvc;@Autowired PedidoService service;@Autowired ProductoRepository productos;@Autowired PedidoRepository pedidos;@Autowired UsuarioService usuarios;
 String correo;Producto pieza;
 @BeforeEach void datos(){correo="cliente"+UUID.randomUUID()+"@example.com";usuarios.registrar(new Contratos.Registro("Camila Rojas",correo,"Los Robles 123","Cliente2026!"));pieza=productos.save(new Producto("Cuenco Brisa","Cuenco de cerámica artesanal","Cerámica esmaltada","Cerámica","cuenco",12900,5));}
 Contratos.Solicitud solicitud(int cantidad){return new Contratos.Solicitud("Los Robles 123","Timbre azul",List.of(new Contratos.Linea(pieza.id,cantidad)),UUID.randomUUID().toString());}
 @Test void catalogoPublico()throws Exception{mvc.perform(get("/api/productos")).andExpect(status().isOk()).andExpect(jsonPath("$[0].nombre").exists());}
 @Test void pedidosRequierenIdentidad()throws Exception{mvc.perform(get("/api/pedidos")).andExpect(status().isUnauthorized());}
 @Test void permisosCliente()throws Exception{mvc.perform(delete("/api/admin/productos/"+pieza.id).with(httpBasic(correo,"Cliente2026!"))).andExpect(status().isForbidden());}
 @Test void perfilSinHash()throws Exception{mvc.perform(get("/api/auth/me").with(httpBasic(correo,"Cliente2026!"))).andExpect(status().isOk()).andExpect(jsonPath("$.rol").value("CLIENTE")).andExpect(jsonPath("$.hash").doesNotExist());}
 @Test void contrasenaIncorrecta()throws Exception{mvc.perform(get("/api/auth/me").with(httpBasic(correo,"incorrecta"))).andExpect(status().isUnauthorized());}
 @Test void duplicadoYValidacion()throws Exception{mvc.perform(post("/api/auth/registro").contentType("application/json").content("{\"nombre\":\"Camila\",\"mail\":\""+correo+"\",\"direccion\":\"Los Robles 123\",\"pass\":\"Cliente2026!\"}")).andExpect(status().isBadRequest());mvc.perform(post("/api/auth/registro").contentType("application/json").content("{}")).andExpect(status().isBadRequest());}
 @Test void totalStockYPrivacidad(){Pedido p=service.crear(correo,solicitud(2));assertEquals(25800,p.total);assertEquals(3,productos.findById(pieza.id).orElseThrow().stock);assertThrows(NoSuchElementException.class,()->service.detalle(p.id,"otro@example.com"));}
 @Test void reintentarNoDuplica(){var s=solicitud(1);Pedido p=service.crear(correo,s);Pedido repetido=service.crear(correo,s);assertEquals(p.id,repetido.id);assertEquals(4,productos.findById(pieza.id).orElseThrow().stock);}
 @Test void rechazoStock(){long antes=pedidos.count();assertThrows(IllegalArgumentException.class,()->service.crear(correo,solicitud(6)));assertEquals(antes,pedidos.count());}
 @Test void estadosInvalidos(){Pedido p=service.crear(correo,solicitud(1));assertThrows(IllegalArgumentException.class,()->service.estado(p.id,"FINALIZADA"));}
 @Test void pendientesBloqueanYFinalizadosConservanHistorial()throws Exception{
  Pedido p=service.crear(correo,solicitud(1));
  mvc.perform(delete("/api/admin/productos/"+pieza.id).with(httpBasic("propietaria@aleyleo.local","Artesania2026!"))).andExpect(status().isBadRequest());
  service.estado(p.id,"EN PREPARACIÓN");service.estado(p.id,"FINALIZADA");
  mvc.perform(delete("/api/admin/productos/"+pieza.id).with(httpBasic("propietaria@aleyleo.local","Artesania2026!"))).andExpect(status().isNoContent());
  assertFalse(productos.existsById(pieza.id));assertEquals("Cuenco Brisa",service.detalle(p.id,correo).detalles.getFirst().nombre);
 }
 @Test void productoInvalido()throws Exception{mvc.perform(post("/api/admin/productos").with(httpBasic("propietaria@aleyleo.local","Artesania2026!")).contentType("application/json").content("{\"nombre\":\"x\",\"precio\":-1,\"stock\":0}")).andExpect(status().isBadRequest());}
 @Test void noSubirArchivosQueNoSonFotos()throws Exception{mvc.perform(multipart("/api/admin/imagenes").file(new MockMultipartFile("archivo","texto.jpg","image/jpeg","no es una fotografía".getBytes())).with(httpBasic("propietaria@aleyleo.local","Artesania2026!"))).andExpect(status().isBadRequest());}
}
