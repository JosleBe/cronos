package mx.cronos.servicio;

import java.text.NumberFormat;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import mx.cronos.dominio.Catalogos;
import mx.cronos.dominio.Epoca;
import mx.cronos.dominio.Expedicion;
import mx.cronos.dominio.Maquina;
import mx.cronos.dominio.Viajero;
import mx.cronos.error.ConflictoException;
import mx.cronos.error.NoEncontradoException;
import mx.cronos.error.ReglaNegocioException;
import mx.cronos.repositorio.ArtefactoRepository;
import mx.cronos.repositorio.EpocaRepository;
import mx.cronos.repositorio.ExpedicionRepository;
import mx.cronos.repositorio.MaquinaRepository;
import mx.cronos.repositorio.ParadojaRepository;
import mx.cronos.repositorio.ViajeroRepository;
import mx.cronos.web.dto.ExpedicionRequest;
import mx.cronos.web.dto.ExpedicionResponse;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional
public class ExpedicionService {

    private static final NumberFormat NUM = NumberFormat.getIntegerInstance(Locale.forLanguageTag("es-MX"));

    private final ExpedicionRepository repo;
    private final ViajeroRepository viajeros;
    private final MaquinaRepository maquinas;
    private final EpocaRepository epocas;
    private final ParadojaRepository paradojas;
    private final ArtefactoRepository artefactos;
    private final BitacoraService bitacora;
    private final int anioActual;

    public ExpedicionService(ExpedicionRepository repo, ViajeroRepository viajeros, MaquinaRepository maquinas,
            EpocaRepository epocas, ParadojaRepository paradojas, ArtefactoRepository artefactos,
            BitacoraService bitacora, @Value("${cronos.anio-actual}") int anioActual) {
        this.repo = repo;
        this.viajeros = viajeros;
        this.maquinas = maquinas;
        this.epocas = epocas;
        this.paradojas = paradojas;
        this.artefactos = artefactos;
        this.bitacora = bitacora;
        this.anioActual = anioActual;
    }

    /** Lista con filtros opcionales por viajero, máquina o época. */
    @Transactional(readOnly = true)
    public List<ExpedicionResponse> listar(Long viajeroId, Long maquinaId, Long epocaId) {
        List<Expedicion> lista;
        if (viajeroId != null) lista = repo.findByViajeroIdOrderByIdDesc(viajeroId);
        else if (maquinaId != null) lista = repo.findByMaquinaIdOrderByIdDesc(maquinaId);
        else if (epocaId != null) lista = repo.findByEpocaIdOrderByIdDesc(epocaId);
        else lista = repo.findAllByOrderByIdDesc();
        return lista.stream().map(ExpedicionResponse::de).toList();
    }

    @Transactional(readOnly = true)
    public ExpedicionResponse obtener(Long id) {
        return ExpedicionResponse.de(buscar(id));
    }

    Expedicion buscar(Long id) {
        return repo.findWithRelacionesById(id).orElseThrow(() -> new NoEncontradoException("Expedición no encontrada."));
    }

    public ExpedicionResponse crear(ExpedicionRequest req) {
        Expedicion e = aplicar(new Expedicion(), req, null);
        repo.save(e);
        bitacora.registrar("registro", "Nueva expedición planeada: " + e.getCodigo() + ".", e.getId());
        return ExpedicionResponse.de(e);
    }

    public ExpedicionResponse actualizar(Long id, ExpedicionRequest req) {
        Expedicion e = buscar(id);
        if (!Catalogos.PLANEADA.equals(e.getEstado())) {
            throw new ReglaNegocioException(Catalogos.EN_CURSO.equals(e.getEstado())
                    ? "La expedición ya está en tránsito: no se puede modificar hasta que regrese."
                    : "Las expediciones finalizadas forman parte del registro histórico y no se pueden modificar.");
        }
        return ExpedicionResponse.de(aplicar(e, req, id));
    }

    public void eliminar(Long id) {
        Expedicion e = buscar(id);
        if (Catalogos.EN_CURSO.equals(e.getEstado())) {
            throw new ConflictoException("No se puede eliminar una expedición en tránsito. Abórtala primero.");
        }
        long dependientes = paradojas.countByExpedicionId(id) + artefactos.countByExpedicionId(id);
        if (dependientes > 0) {
            throw new ConflictoException("No se puede eliminar " + e.getCodigo()
                    + ": tiene paradojas o artefactos asociados.");
        }
        repo.delete(e);
        bitacora.registrar("registro", "Se eliminó la expedición " + e.getCodigo() + ".");
    }

    private Expedicion aplicar(Expedicion e, ExpedicionRequest req, Long id) {
        List<String> errores = new ArrayList<>();
        String codigo = req.codigo().trim().toUpperCase(Locale.ROOT);
        boolean duplicado = id == null ? repo.existsByCodigo(codigo) : repo.existsByCodigoAndIdNot(codigo, id);
        if (duplicado) errores.add("Ya existe una expedición con el código " + codigo + ".");

        Viajero viajero = viajeros.findById(req.viajeroId()).orElse(null);
        Maquina maquina = maquinas.findById(req.maquinaId()).orElse(null);
        Epoca epoca = epocas.findById(req.epocaId()).orElse(null);
        if (viajero == null) errores.add("El viajero seleccionado no existe.");
        if (maquina == null) errores.add("La máquina seleccionada no existe.");
        if (epoca == null) errores.add("La época seleccionada no existe.");

        if (maquina != null && epoca != null) {
            long salto = Math.abs((long) anioActual - epoca.getAnio());
            if (salto > maquina.getAutonomiaAnios()) {
                errores.add("La máquina \"" + maquina.getModelo() + "\" solo salta " + NUM.format(maquina.getAutonomiaAnios())
                        + " años, pero \"" + epoca.getNombre() + "\" está a " + NUM.format(salto) + ".");
            }
        }
        if (maquina != null && Catalogos.PERDIDA.equals(maquina.getEstado())) {
            errores.add("La máquina \"" + maquina.getModelo() + "\" está perdida en el tiempo; primero hay que rescatarla.");
        }
        if (viajero != null && !viajero.isActivo()) {
            errores.add(viajero.getNombre() + " no está activo.");
        }
        if (viajero != null && epoca != null && Catalogos.EXTREMO.equals(epoca.getNivelRiesgo())
                && viajero.getNivelAutorizacion() < 4) {
            errores.add("Los destinos de riesgo Extremo requieren autorización nivel 4 o superior.");
        }
        if (!errores.isEmpty()) throw new ReglaNegocioException(errores);

        e.setCodigo(codigo);
        e.setViajero(viajero);
        e.setMaquina(maquina);
        e.setEpoca(epoca);
        e.setFechaSalida(req.fechaSalida());
        e.setObjetivo(Validaciones.limpiar(req.objetivo()));
        return e;
    }
}
