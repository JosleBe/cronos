package mx.cronos.repositorio;

import java.util.List;
import mx.cronos.dominio.Artefacto;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ArtefactoRepository extends JpaRepository<Artefacto, Long> {

    @EntityGraph(attributePaths = "expedicion")
    List<Artefacto> findAllByOrderByIdDesc();

    @EntityGraph(attributePaths = "expedicion")
    List<Artefacto> findByExpedicionIdOrderByIdDesc(Long expedicionId);

    long countByExpedicionId(Long expedicionId);
}
