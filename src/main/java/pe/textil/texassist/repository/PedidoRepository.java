package pe.textil.texassist.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import pe.textil.texassist.model.Pedido;
import java.util.List;
import java.util.Optional;

public interface PedidoRepository extends JpaRepository<Pedido, Long> {
    Optional<Pedido> findByCodigo(String codigo);
    List<Pedido> findAllByOrderByFechaEntregaAsc();
}
