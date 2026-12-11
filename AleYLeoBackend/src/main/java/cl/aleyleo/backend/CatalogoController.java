package cl.aleyleo.backend;

import org.springframework.web.bind.annotation.*;
import java.util.List;
@RestController @RequestMapping("/api")
public class CatalogoController {
 private final CatalogoService service;
 public CatalogoController(CatalogoService service) { this.service=service; }
 @GetMapping("/productos") public List<Producto> listar() { return service.listar(); }
 @GetMapping("/productos/{id}") public Producto detalle(@PathVariable Long id) { return service.detalle(id); }
 @GetMapping("/categorias") public List<String> categorias() { return service.categorias(); }
}
