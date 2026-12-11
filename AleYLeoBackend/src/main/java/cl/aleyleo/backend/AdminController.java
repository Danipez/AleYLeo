package cl.aleyleo.backend;

import org.springframework.web.bind.annotation.*;
import jakarta.validation.Valid;
import java.util.List;
@RestController @RequestMapping("/api/admin/pedidos")
public class AdminController {
 private final PedidoRepository pedidos;private final PedidoService service;
 public AdminController(PedidoRepository pedidos,PedidoService service) { this.pedidos=pedidos;this.service=service; }
 @GetMapping public List<Pedido> listar() { return pedidos.findAll(); }
 @PatchMapping("/{id}/estado") public Pedido estado(@PathVariable Long id,@Valid @RequestBody Contratos.Estado estado) { return service.estado(id,estado.estado()); }
}
