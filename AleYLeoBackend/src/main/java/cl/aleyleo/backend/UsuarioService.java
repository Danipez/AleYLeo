package cl.aleyleo.backend;

import org.springframework.stereotype.Service;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.transaction.annotation.Transactional;
@Service
public class UsuarioService {
 private final UsuarioRepository usuarios;
 private final PasswordEncoder encoder;
 public UsuarioService(UsuarioRepository usuarios,PasswordEncoder encoder) { this.usuarios=usuarios;this.encoder=encoder; }
 @Transactional
 public Usuario registrar(Contratos.Registro r) {
  String mail=r.mail().trim().toLowerCase(java.util.Locale.ROOT);
  if(usuarios.findByMail(mail).isPresent()) throw new IllegalArgumentException("Correo ya registrado");
  Usuario u=new Usuario();u.nombre=r.nombre().trim();u.mail=mail;u.direccion=r.direccion().trim();u.hash=encoder.encode(r.pass());return usuarios.save(u);
 }
}
