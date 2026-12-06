package mx.cronos.repositorio;

import java.util.List;
import mx.cronos.dominio.Viajero;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ViajeroRepository extends JpaRepository<Viajero, Long> {

    List<Viajero> findAllByOrderByIdDesc();

    List<Viajero> findTop5ByOrderByExperienciaDesc();
}
