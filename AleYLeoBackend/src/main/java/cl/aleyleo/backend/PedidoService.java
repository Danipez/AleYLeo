package cl.aleyleo.backend;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.*;
@Service public class PedidoService {
 private final ProductoRepository productos;private final PedidoRepository pedidos;private final UsuarioRepository usuarios;
 public PedidoService(ProductoRepository p,PedidoRepository d,UsuarioRepository u){productos=p;pedidos=d;usuarios=u;}
 @Transactional public Pedido crear(String cliente,Contratos.Solicitud solicitud){
  var existente=pedidos.findByClave(solicitud.clave());if(existente.isPresent()){if(!existente.get().cliente.equals(cliente))throw new IllegalArgumentException("Clave de solicitud no válida");return existente.get();}
  Usuario u=usuarios.findByMail(cliente).orElseThrow(()->new IllegalArgumentException("Cuenta no disponible"));
  Pedido pedido=new Pedido();pedido.cliente=cliente;pedido.usuarioId=u.id;pedido.clienteNombre=u.nombre;pedido.clave=solicitud.clave();pedido.direccion=solicitud.direccion().trim();pedido.notas=solicitud.notas()==null?"":solicitud.notas().trim();
  var lineas=new TreeMap<Long,Integer>();for(var linea:solicitud.lineas()){if(linea.cantidad()<1)throw new IllegalArgumentException("Cantidad inválida");lineas.merge(linea.productoId(),linea.cantidad(),Math::addExact);}if(lineas.isEmpty())throw new IllegalArgumentException("Carro vacío");
  for(var linea:lineas.entrySet()){
   if(linea.getValue()>100)throw new IllegalArgumentException("Máximo 100 unidades por producto");
   Producto p=productos.bloquear(linea.getKey()).orElseThrow(()->new NoSuchElementException("Producto no encontrado"));if(p.stock<linea.getValue())throw new IllegalArgumentException("Stock insuficiente para "+p.nombre);
   p.stock-=linea.getValue();pedido.total=Math.addExact(pedido.total,Math.multiplyExact(p.precio,linea.getValue()));pedido.detalles.add(new Pedido.Detalle(p,linea.getValue()));
  }
  return pedidos.save(pedido);
 }
 public List<Pedido> listar(String cliente){return pedidos.findByClienteOrderByFechaDesc(cliente);}
 public Pedido detalle(Long id,String cliente){return pedidos.findById(id).filter(p->p.cliente.equals(cliente)).orElseThrow(()->new NoSuchElementException("Pedido no encontrado"));}
 @Transactional public Pedido estado(Long id,String estado){
  Pedido p=pedidos.findById(id).orElseThrow(()->new NoSuchElementException("Pedido no encontrado"));
  boolean valido=(p.estado.equals("RECIBIDA")&&estado.equals("EN PREPARACIÓN"))||(p.estado.equals("EN PREPARACIÓN")&&estado.equals("FINALIZADA"));if(!valido)throw new IllegalArgumentException("Transición de estado inválida");p.estado=estado;return p;
 }
}
