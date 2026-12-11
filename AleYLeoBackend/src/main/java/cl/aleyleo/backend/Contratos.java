package cl.aleyleo.backend;
import jakarta.validation.constraints.*;
import jakarta.validation.Valid;
import java.util.List;
public class Contratos {
 public record Registro(@NotBlank @Size(min=2,max=80) String nombre,@Email @NotBlank @Size(max=120) String mail,@NotBlank @Size(min=5,max=200) String direccion,@Size(min=8,max=100) @NotBlank String pass) {}
 public record Linea(@NotNull @Positive Long productoId,@Min(1) @Max(100) int cantidad) {}
 public record Solicitud(@NotBlank @Size(min=5,max=200) String direccion,@Size(max=500) String notas,@NotEmpty @Size(max=100) List<@Valid Linea> lineas,@NotBlank @Pattern(regexp="[a-fA-F0-9-]{36}") String clave) {}
 public record Estado(@Pattern(regexp="EN PREPARACIÓN|FINALIZADA") @NotBlank String estado) {}
 public record Ficha(@NotBlank @Size(min=3,max=80) String nombre,@NotBlank @Size(min=10,max=1000) String descripcion,@NotBlank @Size(min=3,max=120) String material,@Pattern(regexp="Cerámica|Accesorios|Textiles|Decoración") @NotNull String categoria,@Min(1) @Max(10000000) int precio,@Min(0) @Max(10000) int stock,@NotBlank @Size(max=180) String imagen) {}
}
