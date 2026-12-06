package mx.cronos.repositorio;

import java.util.List;
import mx.cronos.dominio.EventoBitacora;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

public interface BitacoraRepository extends JpaRepository<EventoBitacora, Long> {

    List<EventoBitacora> findAllByOrderByIdDesc(Pageable pageable);

    List<EventoBitacora> findByExpedicionIdOrderByIdDesc(Long expedicionId);
}
