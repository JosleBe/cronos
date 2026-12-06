package mx.cronos.servicio;

import java.util.ArrayList;
import java.util.List;
import mx.cronos.dominio.Catalogos;
import mx.cronos.dominio.Paradoja;
import mx.cronos.error.NoEncontradoException;
import mx.cronos.error.ReglaNegocioException;
import mx.cronos.repositorio.ExpedicionRepository;
import mx.cronos.repositorio.ParadojaRepository;
import mx.cronos.web.dto.ParadojaRequest;
import mx.cronos.web.dto.ParadojaResponse;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional
public class ParadojaService {

    private final ParadojaRepository repo;
    private final ExpedicionRepository expediciones;
    private final BitacoraService bitacora;

    public ParadojaService(ParadojaRepository repo, ExpedicionRepository expediciones, BitacoraService bitacora) {
        this.repo = repo;
        this.expediciones = expediciones;
        this.bitacora = bitacora;
    }

    @Transactional(readOnly = true)
    public List<ParadojaResponse> listar(Long expedicionId) {
        List<Paradoja> lista = expedicionId != null
                ? repo.findByExpedicionIdOrderByIdDesc(expedicionId)
                : repo.findAllByOrderByIdDesc();
        return lista.stream().map(ParadojaResponse::de).toList();
    }

    @Transactional(readOnly = true)
    public ParadojaResponse obtener(Long id) {
        return ParadojaResponse.de(buscar(id));
    }

    Paradoja buscar(Long id) {
        return repo.findById(id).orElseThrow(() -> new NoEncontradoException("Paradoja no encontrada."));
    }

    public ParadojaResponse crear(ParadojaRequest req) {
        Paradoja p = aplicar(new Paradoja(), req);
        repo.save(p);
        bitacora.registrar("paradoja", "Se reportó manualmente una paradoja: " + p.getTipo()
                + " en " + p.getExpedicion().getCodigo() + " (severidad " + p.getSeveridad() + ").", p.getExpedicion().getId());
        return ParadojaResponse.de(p);
    }

    public ParadojaResponse actualizar(Long id, ParadojaRequest req) {
        return ParadojaResponse.de(aplicar(buscar(id), req));
    }

    public void eliminar(Long id) {
        Paradoja p = buscar(id);
        repo.delete(p);
        bitacora.registrar("registro", "Se eliminó la paradoja \"" + p.getTipo() + "\" de " + p.getExpedicion().getCodigo() + ".");
    }

    private Paradoja aplicar(Paradoja p, ParadojaRequest req) {
        List<String> errores = new ArrayList<>();
        Validaciones.enCatalogo(req.tipo(), Catalogos.TIPOS_PARADOJA, "Tipo", errores);
        var expedicion = expediciones.findById(req.expedicionId()).orElse(null);
        if (expedicion == null) errores.add("La expedición seleccionada no existe.");
        if (!errores.isEmpty()) throw new ReglaNegocioException(errores);
        p.setExpedicion(expedicion);
        p.setTipo(req.tipo());
        p.setSeveridad(req.severidad());
        p.setDescripcion(req.descripcion().trim());
        return p;
    }
}
