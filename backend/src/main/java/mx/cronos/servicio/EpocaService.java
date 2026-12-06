package mx.cronos.servicio;

import java.util.ArrayList;
import java.util.List;
import mx.cronos.dominio.Catalogos;
import mx.cronos.dominio.Epoca;
import mx.cronos.error.ConflictoException;
import mx.cronos.error.NoEncontradoException;
import mx.cronos.error.ReglaNegocioException;
import mx.cronos.repositorio.EpocaRepository;
import mx.cronos.repositorio.ExpedicionRepository;
import mx.cronos.web.dto.EpocaRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional
public class EpocaService {

    private final EpocaRepository repo;
    private final ExpedicionRepository expediciones;
    private final BitacoraService bitacora;

    public EpocaService(EpocaRepository repo, ExpedicionRepository expediciones, BitacoraService bitacora) {
        this.repo = repo;
        this.expediciones = expediciones;
        this.bitacora = bitacora;
    }

    @Transactional(readOnly = true)
    public List<Epoca> listar() {
        return repo.findAllByOrderByIdDesc();
    }

    @Transactional(readOnly = true)
    public Epoca obtener(Long id) {
        return repo.findById(id).orElseThrow(() -> new NoEncontradoException("Época no encontrada."));
    }

    public Epoca crear(EpocaRequest req) {
        Epoca e = aplicar(new Epoca(), req);
        repo.save(e);
        bitacora.registrar("registro", "Nuevo registro en Épocas: " + e.getNombre() + ".");
        return e;
    }

    public Epoca actualizar(Long id, EpocaRequest req) {
        return aplicar(obtener(id), req);
    }

    public void eliminar(Long id) {
        Epoca e = obtener(id);
        long n = expediciones.countByEpocaId(id);
        if (n > 0) {
            throw new ConflictoException("No se puede eliminar \"" + e.getNombre() + "\": tiene " + n + " expedición(es) asociada(s).");
        }
        repo.delete(e);
        bitacora.registrar("registro", "Se eliminó de Épocas: " + e.getNombre() + ".");
    }

    private Epoca aplicar(Epoca e, EpocaRequest req) {
        List<String> errores = new ArrayList<>();
        Validaciones.enCatalogo(req.nivelRiesgo(), Catalogos.NIVELES_RIESGO, "Nivel de riesgo", errores);
        if (!errores.isEmpty()) throw new ReglaNegocioException(errores);
        e.setNombre(req.nombre().trim());
        e.setAnio(req.anio());
        e.setRegion(req.region().trim());
        e.setNivelRiesgo(req.nivelRiesgo());
        e.setDescripcion(Validaciones.limpiar(req.descripcion()));
        return e;
    }
}
