package cl.aleyleo.backend;

import org.springframework.context.annotation.*;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.core.userdetails.*;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.http.HttpMethod;
@Configuration
public class SeguridadConfig {
 @Bean PasswordEncoder encoder() { return new BCryptPasswordEncoder(); }
 @Bean UserDetailsService usuarios(UsuarioRepository repository) { return mail -> repository.findByMail(mail.toLowerCase(java.util.Locale.ROOT)).map(u -> User.withUsername(u.mail).password(u.hash).roles(u.rol).build()).orElseThrow(() -> new UsernameNotFoundException("Credenciales inválidas")); }
 @Bean SecurityFilterChain seguridad(HttpSecurity http) throws Exception {
  return http.csrf(c -> c.disable()).sessionManagement(s -> s.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
   .authorizeHttpRequests(a -> a.requestMatchers(HttpMethod.POST,"/api/auth/registro").permitAll().requestMatchers(HttpMethod.GET,"/api/productos/**","/api/categorias","/api/imagenes/**","/api/salud").permitAll().requestMatchers("/api/pedidos/**").hasRole("CLIENTE").requestMatchers("/api/admin/**").hasRole("ADMIN").anyRequest().authenticated())
   .httpBasic(Customizer.withDefaults()).build();
 }
}
