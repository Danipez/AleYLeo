package cl.aleyleo.backend;

import org.springframework.web.bind.annotation.*;
import org.springframework.http.HttpStatus;
import jakarta.validation.Valid;
import java.security.Principal;
@RestController @RequestMapping("/api/auth")
public class UsuarioController {
 private final UsuarioService service;private final UsuarioRepository usuarios;
 public UsuarioController(UsuarioService service,UsuarioRepository usuarios) { this.service=service;this.usuarios=usuarios; }
 @PostMapping("/registro") @ResponseStatus(HttpStatus.CREATED) public Usuario registrar(@Valid @RequestBody Contratos.Registro registro) { return service.registrar(registro); }
 @GetMapping("/me") public Usuario perfil(Principal principal) { return usuarios.findByMail(principal.getName()).orElseThrow(); }
}
