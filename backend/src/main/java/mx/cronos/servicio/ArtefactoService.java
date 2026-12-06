package mx.cronos.servicio;

import java.util.ArrayList;
import java.util.List;
import mx.cronos.dominio.Artefacto;
import mx.cronos.dominio.Catalogos;
import mx.cronos.error.NoEncontradoException;
import mx.cronos.error.ReglaNegocioException;
import mx.cronos.repositorio.ArtefactoRepository;
import mx.cronos.repositorio.ExpedicionRepository;
import mx.cronos.web.dto.ArtefactoRequest;
import mx.cronos.web.dto.ArtefactoResponse;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional
public class ArtefactoService {

    private final ArtefactoRepository repo;
    private final ExpedicionRepository expediciones;
    private final BitacoraService bitacora;

    public ArtefactoService(ArtefactoRepository repo, ExpedicionRepository expediciones, BitacoraService bitacora) {
        this.repo = repo;
        this.expediciones = expediciones;
        this.bitacora = bitacora;
    }

    @Transactional(readOnly = true)
    public List<ArtefactoResponse> listar(Long expedicionId) {
        List<Artefacto> lista = expedicionId != null
                ? repo.findByExpedicionIdOrderByIdDesc(expedicionId)
                : repo.findAllByOrderByIdDesc();
        return lista.stream().map(ArtefactoResponse::de).toList();
    }

    @Transactional(readOnly = true)
    public ArtefactoResponse obtener(Long id) {
        return ArtefactoResponse.de(buscar(id));
    }

    private Artefacto buscar(Long id) {
        return repo.findById(id).orElseThrow(() -> new NoEncontradoException("Artefacto no encontrado."));
    }

    public ArtefactoResponse crear(ArtefactoRequest req) {
        Artefacto a = aplicar(new Artefacto(), req);
        repo.save(a);
        bitacora.registrar("registro", "Nuevo registro en Artefactos: " + a.getNombre() + ".", a.getExpedicion().getId());
        return ArtefactoResponse.de(a);
    }

    public ArtefactoResponse actualizar(Long id, ArtefactoRequest req) {
        return ArtefactoResponse.de(aplicar(buscar(id), req));
    }

    public void eliminar(Long id) {
        Artefacto a = buscar(id);
        repo.delete(a);
        bitacora.registrar("registro", "Se eliminó de Artefactos: " + a.getNombre() + ".");
    }

    private Artefacto aplicar(Artefacto a, ArtefactoRequest req) {
        List<String> errores = new ArrayList<>();
        Validaciones.enCatalogo(req.rareza(), Catalogos.RAREZAS, "Rareza", errores);
        var expedicion = expediciones.findById(req.expedicionId()).orElse(null);
        if (expedicion == null) errores.add("La expedición seleccionada no existe.");
        if (!errores.isEmpty()) throw new ReglaNegocioException(errores);
        a.setNombre(req.nombre().trim());
        a.setExpedicion(expedicion);
        a.setRareza(req.rareza());
        a.setUbicacion(Validaciones.limpiar(req.ubicacion()));
        a.setNotas(Validaciones.limpiar(req.notas()));
        return a;
    }
}
