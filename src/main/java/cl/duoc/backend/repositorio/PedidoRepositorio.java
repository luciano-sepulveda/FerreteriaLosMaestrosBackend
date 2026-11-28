package cl.duoc.backend.repositorio;

import cl.duoc.backend.modelo.Pedido;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface PedidoRepositorio extends JpaRepository<Pedido, Long> {

	List<Pedido> findAllByUsuarioId(Long usuarioId);
}
