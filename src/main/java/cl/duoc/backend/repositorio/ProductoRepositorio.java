package cl.duoc.backend.repositorio;

import cl.duoc.backend.modelo.Producto;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface ProductoRepositorio extends JpaRepository<Producto, Long> {

	List<Producto> findAllByActivoTrue();

	Optional<Producto> findByNombre(String nombre);

	boolean existsByNombre(String nombre);

	@Lock(LockModeType.PESSIMISTIC_WRITE)
	@Query("SELECT p FROM Producto p WHERE p.id = :id")
	Optional<Producto> findByIdConBloqueo(@Param("id") Long id);
}
