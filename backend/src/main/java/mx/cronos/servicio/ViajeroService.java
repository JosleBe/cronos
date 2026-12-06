package mx.cronos.servicio;

import java.util.ArrayList;
import java.util.List;
import mx.cronos.dominio.Catalogos;
import mx.cronos.dominio.Viajero;
import mx.cronos.error.ConflictoException;
import mx.cronos.error.NoEncontradoException;
import mx.cronos.error.ReglaNegocioException;
import mx.cronos.repositorio.ExpedicionRepository;
import mx.cronos.repositorio.ViajeroRepository;
import mx.cronos.web.dto.ViajeroRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional
public class ViajeroService {

    private final ViajeroRepository repo;
    private final ExpedicionRepository expediciones;
    private final BitacoraService bitacora;

    public ViajeroService(ViajeroRepository repo, ExpedicionRepository expediciones, BitacoraService bitacora) {
        this.repo = repo;
        this.expediciones = expediciones;
        this.bitacora = bitacora;
    }

    @Transactional(readOnly = true)
    public List<Viajero> listar() {
        return repo.findAllByOrderByIdDesc();
    }

    @Transactional(readOnly = true)
    public Viajero obtener(Long id) {
        return repo.findById(id).orElseThrow(() -> new NoEncontradoException("Viajero no encontrado."));
    }

    public Viajero crear(ViajeroRequest req) {
        Viajero v = aplicar(new Viajero(), req);
        repo.save(v);
        bitacora.registrar("registro", "Nuevo registro en Viajeros: " + v.getNombre() + ".");
        return v;
    }

    public Viajero actualizar(Long id, ViajeroRequest req) {
        return aplicar(obtener(id), req);
    }

    public void eliminar(Long id) {
        Viajero v = obtener(id);
        long n = expediciones.countByViajeroId(id);
        if (n > 0) {
            throw new ConflictoException("No se puede eliminar \"" + v.getNombre() + "\": tiene " + n + " expedición(es) asociada(s).");
        }
        repo.delete(v);
        bitacora.registrar("registro", "Se eliminó de Viajeros: " + v.getNombre() + ".");
    }

    private Viajero aplicar(Viajero v, ViajeroRequest req) {
        List<String> errores = new ArrayList<>();
        Validaciones.enCatalogo(req.especialidad(), Catalogos.ESPECIALIDADES, "Especialidad", errores);
        if (!errores.isEmpty()) throw new ReglaNegocioException(errores);
        v.setNombre(req.nombre().trim());
        v.setEspecialidad(req.especialidad());
        v.setNivelAutorizacion(req.nivelAutorizacion());
        v.setAnioOrigen(req.anioOrigen());
        v.setActivo(req.activo() == null || req.activo());
        return v;
    }
}
