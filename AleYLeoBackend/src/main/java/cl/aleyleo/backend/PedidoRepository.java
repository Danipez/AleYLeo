package cl.aleyleo.backend;

import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
public interface PedidoRepository extends JpaRepository<Pedido,Long> {
 java.util.Optional<Pedido> findByClave(String clave);
 @org.springframework.data.jpa.repository.Query("select count(p) from Pedido p join p.detalles d where d.productoId=:id and p.estado<>'FINALIZADA'")
 long pendientes(@org.springframework.data.repository.query.Param("id") Long id);
 List<Pedido> findByClienteOrderByFechaDesc(String cliente);
}
