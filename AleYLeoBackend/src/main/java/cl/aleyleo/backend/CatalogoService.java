package cl.aleyleo.backend;

import org.springframework.stereotype.Service;
import java.util.List;
@Service
public class CatalogoService {
 private final ProductoRepository productos;
 public CatalogoService(ProductoRepository productos) { this.productos=productos; }
 public List<Producto> listar() { return productos.findAll(); }
 public Producto detalle(Long id) { return productos.findById(id).orElseThrow(() -> new java.util.NoSuchElementException("Producto no encontrado")); }
 public List<String> categorias() { return listar().stream().map(p -> p.categoria).distinct().sorted().toList(); }
}
