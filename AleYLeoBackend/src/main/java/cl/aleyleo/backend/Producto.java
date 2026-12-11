package cl.aleyleo.backend;

import jakarta.persistence.*;
@Entity
public class Producto {
 @Id @GeneratedValue(strategy=GenerationType.IDENTITY) public Long id;
 public String nombre;
 @Column(length=1000) public String descripcion;
 public String material;
 public String categoria;
 public String imagen;
 public int precio;
 public int stock;
 public Producto() {}
 public Producto(String nombre,String descripcion,String material,String categoria,String imagen,int precio,int stock) {
  this.nombre=nombre;this.descripcion=descripcion;this.material=material;this.categoria=categoria;this.imagen=imagen;this.precio=precio;this.stock=stock;
 }
}
