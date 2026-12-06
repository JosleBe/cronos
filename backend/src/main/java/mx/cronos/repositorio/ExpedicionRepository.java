package mx.cronos.repositorio;

import java.util.Collection;
import java.util.List;
import java.util.Optional;
import mx.cronos.dominio.Expedicion;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ExpedicionRepository extends JpaRepository<Expedicion, Long> {

    @EntityGraph(attributePaths = {"viajero", "maquina", "epoca"})
    List<Expedicion> findAllByOrderByIdDesc();

    @EntityGraph(attributePaths = {"viajero", "maquina", "epoca"})
    List<Expedicion> findByViajeroIdOrderByIdDesc(Long viajeroId);

    @EntityGraph(attributePaths = {"viajero", "maquina", "epoca"})
    List<Expedicion> findByMaquinaIdOrderByIdDesc(Long maquinaId);

    @EntityGraph(attributePaths = {"viajero", "maquina", "epoca"})
    List<Expedicion> findByEpocaIdOrderByIdDesc(Long epocaId);

    @EntityGraph(attributePaths = {"viajero", "maquina", "epoca"})
    List<Expedicion> findByEstadoInOrderByEstadoDescFechaSalidaAsc(Collection<String> estados);

    @EntityGraph(attributePaths = {"viajero", "maquina", "epoca"})
    Optional<Expedicion> findWithRelacionesById(Long id);

    boolean existsByCodigoAndIdNot(String codigo, Long id);

    boolean existsByCodigo(String codigo);

    long countByViajeroId(Long viajeroId);

    long countByMaquinaId(Long maquinaId);

    long countByEpocaId(Long epocaId);

    Optional<Expedicion> findFirstByEstadoAndIdNotAndMaquinaId(String estado, Long id, Long maquinaId);

    Optional<Expedicion> findFirstByEstadoAndIdNotAndViajeroId(String estado, Long id, Long viajeroId);

    Optional<Expedicion> findFirstByEstadoAndViajeroId(String estado, Long viajeroId);

    Optional<Expedicion> findFirstByEstadoAndMaquinaId(String estado, Long maquinaId);
}
