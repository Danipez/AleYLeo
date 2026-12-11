package cl.aleyleo.backend;
import org.springframework.stereotype.Service;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.web.multipart.MultipartFile;
import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.nio.file.*;
import java.io.*;
import java.util.*;
@Service public class ImagenService {
 private final Path carpeta;
 public ImagenService(@Value("${app.archivos}") String ruta) throws IOException {carpeta=Path.of(ruta).toAbsolutePath().normalize();Files.createDirectories(carpeta);}
 public String guardar(MultipartFile archivo) throws IOException {
  if(archivo.isEmpty()||archivo.getSize()>8*1024*1024) throw new IllegalArgumentException("Selecciona una fotografía de hasta 8 MB.");
  BufferedImage imagen;
  try(var stream=ImageIO.createImageInputStream(archivo.getInputStream())) {
   var lectores=ImageIO.getImageReaders(stream);if(!lectores.hasNext())throw new IllegalArgumentException("Fotografía no válida");
   var lector=lectores.next();try {lector.setInput(stream);if(lector.getWidth(0)>6000||lector.getHeight(0)>6000)throw new IllegalArgumentException("Fotografía demasiado grande");imagen=lector.read(0);}finally{lector.dispose();}
  }
  if(imagen==null)throw new IllegalArgumentException("Fotografía no válida");
  BufferedImage rgb=new BufferedImage(imagen.getWidth(),imagen.getHeight(),BufferedImage.TYPE_INT_RGB);var g=rgb.createGraphics();g.drawImage(imagen,0,0,null);g.dispose();
  String nombre=UUID.randomUUID()+".jpg";ImageIO.write(rgb,"jpg",carpeta.resolve(nombre).toFile());return "/api/imagenes/"+nombre;
 }
 public Path obtener(String nombre){if(!nombre.matches("[a-f0-9-]{36}\\.jpg"))throw new java.util.NoSuchElementException("Imagen no disponible");Path p=carpeta.resolve(nombre);if(!Files.isRegularFile(p))throw new java.util.NoSuchElementException("Imagen no disponible");return p;}
 public void validarReferencia(String referencia){if(List.of("tazon","cuenco","aros","pulsera","telar","bolso","macetero","bandeja").contains(referencia))return;if(!referencia.startsWith("/api/imagenes/"))throw new IllegalArgumentException("Fotografía no válida");obtener(referencia.substring("/api/imagenes/".length()));}
}
