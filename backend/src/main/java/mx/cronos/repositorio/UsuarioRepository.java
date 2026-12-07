package mx.cronos.repositorio;

import java.util.List;
import java.util.Optional;
import mx.cronos.dominio.Rol;
import mx.cronos.dominio.Usuario;
import org.springframework.data.jpa.repository.JpaRepository;

public interface UsuarioRepository extends JpaRepository<Usuario, Long> {

    Optional<Usuario> findByUsername(String username);

    boolean existsByUsername(String username);

    List<Usuario> findAllByOrderByIdAsc();

    long countByRolAndActivoTrue(Rol rol);
}
