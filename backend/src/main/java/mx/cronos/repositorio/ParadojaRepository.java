package mx.cronos.repositorio;

import java.util.List;
import mx.cronos.dominio.Paradoja;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

public interface ParadojaRepository extends JpaRepository<Paradoja, Long> {

    @EntityGraph(attributePaths = "expedicion")
    List<Paradoja> findAllByOrderByIdDesc();

    @EntityGraph(attributePaths = "expedicion")
    List<Paradoja> findByExpedicionIdOrderByIdDesc(Long expedicionId);

    @EntityGraph(attributePaths = "expedicion")
    List<Paradoja> findByResueltaFalseAndSeveridadGreaterThanEqual(int severidad);

    long countByResueltaFalse();

    long countByExpedicionId(Long expedicionId);

    @Query("select coalesce(sum(p.severidad), 0) from Paradoja p where p.resuelta = false")
    long sumarSeveridadAbierta();
}
