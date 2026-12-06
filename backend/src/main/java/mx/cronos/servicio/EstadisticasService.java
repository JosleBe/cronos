package mx.cronos.servicio;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;
import mx.cronos.dominio.Catalogos;
import mx.cronos.dominio.EventoBitacora;
import mx.cronos.dominio.Expedicion;
import mx.cronos.repositorio.ArtefactoRepository;
import mx.cronos.repositorio.EpocaRepository;
import mx.cronos.repositorio.ExpedicionRepository;
import mx.cronos.repositorio.MaquinaRepository;
import mx.cronos.repositorio.ParadojaRepository;
import mx.cronos.repositorio.ViajeroRepository;
import mx.cronos.simulacion.Probabilidades;
import mx.cronos.web.dto.ExpedicionResponse;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional(readOnly = true)
public class EstadisticasService {

    public record Alerta(String recurso, Long id, String texto) {
    }

    public record PuntoLinea(Long id, String nombre, int anio, String nivelRiesgo, long expediciones, long enCurso) {
    }

    public record Ranking(Long id, String nombre, String especialidad, int experiencia, String rango, boolean activo) {
    }

    public record Resumen(Map<String, Long> counts, long paradojasAbiertas, int estabilidad,
            List<ExpedicionResponse> activas, List<Ranking> ranking, List<PuntoLinea> linea,
            List<Alerta> alertas, List<EventoBitacora> bitacora) {
    }

    private final ViajeroRepository viajeros;
    private final MaquinaRepository maquinas;
    private final EpocaRepository epocas;
    private final ExpedicionRepository expediciones;
    private final ParadojaRepository paradojas;
    private final ArtefactoRepository artefactos;
    private final BitacoraService bitacora;

    public EstadisticasService(ViajeroRepository viajeros, MaquinaRepository maquinas, EpocaRepository epocas,
            ExpedicionRepository expediciones, ParadojaRepository paradojas, ArtefactoRepository artefactos,
            BitacoraService bitacora) {
        this.viajeros = viajeros;
        this.maquinas = maquinas;
        this.epocas = epocas;
        this.expediciones = expediciones;
        this.paradojas = paradojas;
        this.artefactos = artefactos;
        this.bitacora = bitacora;
    }

    public Resumen resumen() {
        Map<String, Long> counts = new LinkedHashMap<>();
        counts.put("viajeros", viajeros.count());
        counts.put("maquinas", maquinas.count());
        counts.put("epocas", epocas.count());
        counts.put("expediciones", expediciones.count());
        counts.put("paradojas", paradojas.count());
        counts.put("artefactos", artefactos.count());

        List<ExpedicionResponse> activas = expediciones
                .findByEstadoInOrderByEstadoDescFechaSalidaAsc(List.of(Catalogos.PLANEADA, Catalogos.EN_CURSO))
                .stream().map(ExpedicionResponse::de).toList();

        List<Ranking> ranking = viajeros.findTop5ByOrderByExperienciaDesc().stream()
                .map(v -> new Ranking(v.getId(), v.getNombre(), v.getEspecialidad(), v.getExperiencia(), v.getRango(), v.isActivo()))
                .toList();

        Map<Long, List<Expedicion>> porEpoca = expediciones.findAll().stream()
                .collect(Collectors.groupingBy(x -> x.getEpoca().getId()));
        List<PuntoLinea> linea = epocas.findAllByOrderByAnioAsc().stream().map(ep -> {
            List<Expedicion> lista = porEpoca.getOrDefault(ep.getId(), List.of());
            long enCurso = lista.stream().filter(x -> Catalogos.EN_CURSO.equals(x.getEstado())).count();
            return new PuntoLinea(ep.getId(), ep.getNombre(), ep.getAnio(), ep.getNivelRiesgo(), lista.size(), enCurso);
        }).toList();

        List<Alerta> alertas = new ArrayList<>();
        maquinas.findAll().stream()
                .filter(m -> !Catalogos.OPERATIVA.equals(m.getEstado()) || m.getIntegridad() < 35)
                .forEach(m -> alertas.add(new Alerta("maquinas", m.getId(),
                        m.getModelo() + ": " + m.getEstado().toLowerCase() + " (integridad " + m.getIntegridad() + "%)")));
        paradojas.findByResueltaFalseAndSeveridadGreaterThanEqual(7)
                .forEach(p -> alertas.add(new Alerta("paradojas", p.getId(),
                        p.getTipo() + " crítica en " + p.getExpedicion().getCodigo() + " (severidad " + p.getSeveridad() + ")")));

        return new Resumen(counts, paradojas.countByResueltaFalse(),
                Probabilidades.estabilidad(paradojas.sumarSeveridadAbierta()),
                activas, ranking, linea, alertas, bitacora.recientes(15));
    }
}
