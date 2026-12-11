package cl.aleyleo.backend;

import org.springframework.web.bind.annotation.*;
import org.springframework.http.HttpStatus;
import jakarta.validation.Valid;
import java.security.Principal;
import java.util.List;
@RestController @RequestMapping("/api/pedidos")
public class PedidoController {
 private final PedidoService service;
 public PedidoController(PedidoService service) { this.service=service; }
 @GetMapping public List<Pedido> listar(Principal p) { return service.listar(p.getName()); }
 @GetMapping("/{id}") public Pedido detalle(@PathVariable Long id,Principal p) { return service.detalle(id,p.getName()); }
 @PostMapping @ResponseStatus(HttpStatus.CREATED) public Pedido crear(Principal p,@Valid @RequestBody Contratos.Solicitud solicitud) { return service.crear(p.getName(),solicitud); }
}
