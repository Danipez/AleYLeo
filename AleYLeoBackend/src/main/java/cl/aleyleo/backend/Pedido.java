package cl.aleyleo.backend;

import jakarta.persistence.*;
import java.util.*;
import java.time.Instant;
@Entity
public class Pedido {
 @Id @GeneratedValue(strategy=GenerationType.IDENTITY) public Long id;
 @Version public Long version;
 public String cliente;
 public Long usuarioId;
 public String clienteNombre;
 @Column(unique=true,nullable=false,length=36) public String clave;
 public String direccion;
 @Column(length=500) public String notas;
 public Instant fecha=Instant.now();
 public String estado="RECIBIDA";
 public String pago="SIMULADO";
 public int total;
 @ElementCollection(fetch=FetchType.EAGER)
 @CollectionTable(name="pedido_detalle")
 public List<Detalle> detalles=new ArrayList<>();
 @Embeddable
 public static class Detalle {
  public Long productoId; public String nombre; public int precio; public int cantidad;
  public Detalle() {}
  public Detalle(Producto p,int cantidad) { productoId=p.id;nombre=p.nombre;precio=p.precio;this.cantidad=cantidad; }
 }
}
