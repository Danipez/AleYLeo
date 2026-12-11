package cl.aleyleo.backend;

import org.springframework.web.bind.annotation.*;
import org.springframework.http.*;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.dao.DataIntegrityViolationException;
import java.util.*;
@RestControllerAdvice
public class ErroresController {
 @ExceptionHandler(NoSuchElementException.class) ResponseEntity<?> noEncontrado(Exception e) { return ResponseEntity.status(404).body(Map.of("mensaje",e.getMessage())); }
 @ExceptionHandler({IllegalArgumentException.class,ArithmeticException.class}) ResponseEntity<?> negocio(Exception e) { return ResponseEntity.badRequest().body(Map.of("mensaje",e.getMessage())); }
 @ExceptionHandler(MethodArgumentNotValidException.class) ResponseEntity<?> validacion(Exception e) { return ResponseEntity.badRequest().body(Map.of("mensaje","Revisa los campos de la solicitud")); }
 @ExceptionHandler(DataIntegrityViolationException.class) ResponseEntity<?> duplicado(Exception e) { return ResponseEntity.status(409).body(Map.of("mensaje","El registro ya existe o contiene datos inválidos")); }
}
