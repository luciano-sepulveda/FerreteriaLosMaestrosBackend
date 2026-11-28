package cl.duoc.backend.repositorio;

import cl.duoc.backend.modelo.Rol;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface RolRepositorio extends JpaRepository<Rol, Long> {

	Optional<Rol> findByNombre(String nombre);
}
