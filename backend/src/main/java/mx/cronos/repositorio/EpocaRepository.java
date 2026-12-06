package mx.cronos.repositorio;

import java.util.List;
import mx.cronos.dominio.Epoca;
import org.springframework.data.jpa.repository.JpaRepository;

public interface EpocaRepository extends JpaRepository<Epoca, Long> {

    List<Epoca> findAllByOrderByIdDesc();

    List<Epoca> findAllByOrderByAnioAsc();
}
