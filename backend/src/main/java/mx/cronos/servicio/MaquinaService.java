package mx.cronos.servicio;

import java.util.ArrayList;
import java.util.List;
import mx.cronos.dominio.Catalogos;
import mx.cronos.dominio.Maquina;
import mx.cronos.error.ConflictoException;
import mx.cronos.error.NoEncontradoException;
import mx.cronos.error.ReglaNegocioException;
import mx.cronos.repositorio.ExpedicionRepository;
import mx.cronos.repositorio.MaquinaRepository;
import mx.cronos.web.dto.MaquinaRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional
public class MaquinaService {

    private final MaquinaRepository repo;
    private final ExpedicionRepository expediciones;
    private final BitacoraService bitacora;

    public MaquinaService(MaquinaRepository repo, ExpedicionRepository expediciones, BitacoraService bitacora) {
        this.repo = repo;
        this.expediciones = expediciones;
        this.bitacora = bitacora;
    }

    @Transactional(readOnly = true)
    public List<Maquina> listar() {
        return repo.findAllByOrderByIdDesc();
    }

    @Transactional(readOnly = true)
    public Maquina obtener(Long id) {
        return repo.findById(id).orElseThrow(() -> new NoEncontradoException("Máquina no encontrada."));
    }

    public Maquina crear(MaquinaRequest req) {
        Maquina m = aplicar(new Maquina(), req);
        repo.save(m);
        bitacora.registrar("registro", "Nuevo registro en Máquinas: " + m.getModelo() + ".");
        return m;
    }

    public Maquina actualizar(Long id, MaquinaRequest req) {
        return aplicar(obtener(id), req);
    }

    public void eliminar(Long id) {
        Maquina m = obtener(id);
        long n = expediciones.countByMaquinaId(id);
        if (n > 0) {
            throw new ConflictoException("No se puede eliminar \"" + m.getModelo() + "\": tiene " + n + " expedición(es) asociada(s).");
        }
        repo.delete(m);
        bitacora.registrar("registro", "Se eliminó de Máquinas: " + m.getModelo() + ".");
    }

    private Maquina aplicar(Maquina m, MaquinaRequest req) {
        List<String> errores = new ArrayList<>();
        Validaciones.enCatalogo(req.tipo(), Catalogos.TIPOS_MAQUINA, "Tipo", errores);
        Validaciones.enCatalogo(req.estado(), Catalogos.ESTADOS_MAQUINA, "Estado", errores);
        if (!errores.isEmpty()) throw new ReglaNegocioException(errores);
        m.setModelo(req.modelo().trim());
        m.setTipo(req.tipo());
        m.setCapacidad(req.capacidad());
        m.setAutonomiaAnios(req.autonomiaAnios());
        m.setEstado(req.estado());
        return m;
    }
}
