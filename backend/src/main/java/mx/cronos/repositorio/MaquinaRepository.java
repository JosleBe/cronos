package mx.cronos.repositorio;

import java.util.List;
import mx.cronos.dominio.Maquina;
import org.springframework.data.jpa.repository.JpaRepository;

public interface MaquinaRepository extends JpaRepository<Maquina, Long> {

    List<Maquina> findAllByOrderByIdDesc();
}
