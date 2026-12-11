package cl.aleyleo.backend;
import org.springframework.web.bind.annotation.*;
import org.springframework.http.*;
import org.springframework.core.io.FileSystemResource;
import org.springframework.web.multipart.MultipartFile;
import java.util.Map;
@RestController public class ImagenController {
 private final ImagenService imagenes;public ImagenController(ImagenService i){imagenes=i;}
 @PostMapping("/api/admin/imagenes") public Map<String,String> subir(@RequestParam("archivo") MultipartFile archivo)throws java.io.IOException{return Map.of("imagen",imagenes.guardar(archivo));}
 @GetMapping("/api/imagenes/{nombre}") public ResponseEntity<FileSystemResource> descargar(@PathVariable String nombre){return ResponseEntity.ok().contentType(MediaType.IMAGE_JPEG).cacheControl(CacheControl.maxAge(java.time.Duration.ofDays(30))).body(new FileSystemResource(imagenes.obtener(nombre)));}
 @GetMapping("/api/salud") public Map<String,String> salud(){return Map.of("estado","Disponible","servicio","Ale y Leo");}
}
