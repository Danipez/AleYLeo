package cl.aleyleo.backend;

import jakarta.persistence.*;
import com.fasterxml.jackson.annotation.JsonIgnore;
@Entity
@Table(name="cliente")
public class Usuario {
 @Id @GeneratedValue(strategy=GenerationType.IDENTITY) public Long id;
 public String nombre;
 @Column(unique=true,nullable=false) public String mail;
 public String direccion;
 @JsonIgnore public String hash;
 public String rol="CLIENTE";
}
