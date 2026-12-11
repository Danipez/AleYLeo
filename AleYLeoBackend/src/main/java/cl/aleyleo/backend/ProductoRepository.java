package cl.aleyleo.backend;

import org.springframework.data.jpa.repository.*;
import org.springframework.data.repository.query.Param;
import jakarta.persistence.LockModeType;
import java.util.Optional;
public interface ProductoRepository extends JpaRepository<Producto,Long> {
 @Lock(LockModeType.PESSIMISTIC_WRITE) @Query("select p from Producto p where p.id=:id")
 Optional<Producto> bloquear(@Param("id") Long id);
}
