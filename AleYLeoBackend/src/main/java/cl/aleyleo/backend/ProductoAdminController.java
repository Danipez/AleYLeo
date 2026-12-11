package cl.aleyleo.backend;
import org.springframework.web.bind.annotation.*;
import org.springframework.http.HttpStatus;
import org.springframework.transaction.annotation.Transactional;
import jakarta.validation.Valid;
@RestController @RequestMapping("/api/admin/productos")
public class ProductoAdminController {
 private final ProductoRepository productos; private final PedidoRepository pedidos; private final ImagenService imagenes;
 public ProductoAdminController(ProductoRepository p,PedidoRepository d,ImagenService i){productos=p;pedidos=d;imagenes=i;}
 private void asignar(Producto p,Contratos.Ficha f) { imagenes.validarReferencia(f.imagen());p.nombre=f.nombre().trim();p.descripcion=f.descripcion().trim();p.material=f.material().trim();p.categoria=f.categoria();p.precio=f.precio();p.stock=f.stock();p.imagen=f.imagen(); }
 @PostMapping @ResponseStatus(HttpStatus.CREATED) @Transactional
 public Producto crear(@Valid @RequestBody Contratos.Ficha f){Producto p=new Producto();asignar(p,f);return productos.save(p);}
 @PutMapping("/{id}") @Transactional
 public Producto editar(@PathVariable Long id,@Valid @RequestBody Contratos.Ficha f){Producto p=productos.bloquear(id).orElseThrow(()->new java.util.NoSuchElementException("Producto no encontrado"));asignar(p,f);return p;}
 @DeleteMapping("/{id}") @ResponseStatus(HttpStatus.NO_CONTENT) @Transactional
 public void eliminar(@PathVariable Long id){Producto p=productos.bloquear(id).orElseThrow(()->new java.util.NoSuchElementException("Producto no encontrado"));if(pedidos.pendientes(id)>0)throw new IllegalArgumentException("El producto tiene solicitudes pendientes. Finalízalas antes de eliminarlo.");productos.delete(p);}
}
