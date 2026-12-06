package mx.cronos.simulacion;

import java.text.NumberFormat;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.concurrent.ThreadLocalRandom;
import mx.cronos.dominio.Artefacto;
import mx.cronos.dominio.Catalogos;
import mx.cronos.dominio.Expedicion;
import mx.cronos.dominio.Maquina;
import mx.cronos.dominio.Paradoja;
import mx.cronos.dominio.Viajero;
import mx.cronos.error.NoEncontradoException;
import mx.cronos.error.ReglaNegocioException;
import mx.cronos.repositorio.ArtefactoRepository;
import mx.cronos.repositorio.ExpedicionRepository;
import mx.cronos.repositorio.MaquinaRepository;
import mx.cronos.repositorio.ParadojaRepository;
import mx.cronos.repositorio.ViajeroRepository;
import mx.cronos.servicio.BitacoraService;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Motor de la agencia: cada acción cambia el estado del mundo y deja rastro en la bitácora.
 */
@Service
@Transactional
public class SimulacionService {

    private static final NumberFormat NUM = NumberFormat.getIntegerInstance(Locale.forLanguageTag("es-MX"));

    private final ExpedicionRepository expediciones;
    private final ViajeroRepository viajeros;
    private final MaquinaRepository maquinas;
    private final ParadojaRepository paradojas;
    private final ArtefactoRepository artefactos;
    private final BitacoraService bitacora;
    private final int anioActual;

    public SimulacionService(ExpedicionRepository expediciones, ViajeroRepository viajeros, MaquinaRepository maquinas,
            ParadojaRepository paradojas, ArtefactoRepository artefactos, BitacoraService bitacora,
            @Value("${cronos.anio-actual}") int anioActual) {
        this.expediciones = expediciones;
        this.viajeros = viajeros;
        this.maquinas = maquinas;
        this.paradojas = paradojas;
        this.artefactos = artefactos;
        this.bitacora = bitacora;
        this.anioActual = anioActual;
    }

    public static String formatoAnio(int anio) {
        return anio < 0 ? NUM.format(Math.abs((long) anio)) + " a.C." : anio + " d.C.";
    }

    private Expedicion expedicion(Long id) {
        return expediciones.findWithRelacionesById(id).orElseThrow(() -> new NoEncontradoException("Expedición no encontrada."));
    }

    // ---------- Lanzar: Planeada → En curso ----------
    public Informe.Accion lanzar(Long id) {
        Expedicion e = expedicion(id);
        Viajero v = e.getViajero();
        Maquina m = e.getMaquina();
        if (!Catalogos.PLANEADA.equals(e.getEstado())) {
            throw new ReglaNegocioException("Solo se pueden lanzar expediciones planeadas (esta está \"" + e.getEstado() + "\").");
        }
        if (!v.isActivo()) throw new ReglaNegocioException(v.getNombre() + " no está activo.");
        if (!Catalogos.OPERATIVA.equals(m.getEstado())) {
            throw new ReglaNegocioException("La máquina \"" + m.getModelo() + "\" no está operativa (" + m.getEstado() + ").");
        }
        if (m.getIntegridad() < 20) {
            throw new ReglaNegocioException("La integridad de \"" + m.getModelo() + "\" es demasiado baja ("
                    + m.getIntegridad() + "%). Repárala antes del salto.");
        }
        expediciones.findFirstByEstadoAndIdNotAndMaquinaId(Catalogos.EN_CURSO, id, m.getId())
                .or(() -> expediciones.findFirstByEstadoAndIdNotAndViajeroId(Catalogos.EN_CURSO, id, v.getId()))
                .ifPresent(otra -> {
                    throw new ReglaNegocioException("La máquina o el viajero ya están en tránsito con " + otra.getCodigo() + ".");
                });

        e.setEstado(Catalogos.EN_CURSO);
        bitacora.registrar("lanzamiento", e.getCodigo() + " partió hacia " + formatoAnio(e.getEpoca().getAnio()) + " ("
                + e.getEpoca().getNombre() + ") con " + v.getNombre() + " a bordo de " + m.getModelo() + ".", id);
        return new Informe.Accion(true, e.getCodigo() + " inició el salto temporal hacia " + e.getEpoca().getNombre() + ".", null);
    }

    // ---------- Regresar: En curso → Completada / Abortada ----------
    public Informe.Regreso regresar(Long id) {
        ThreadLocalRandom azar = ThreadLocalRandom.current();
        Expedicion e = expedicion(id);
        if (!Catalogos.EN_CURSO.equals(e.getEstado())) {
            throw new ReglaNegocioException("Solo pueden regresar las expediciones en curso.");
        }
        Viajero v = e.getViajero();
        Maquina m = e.getMaquina();
        var epoca = e.getEpoca();
        int riesgo = Catalogos.factorRiesgo(epoca.getNivelRiesgo());
        long distancia = Math.abs((long) anioActual - epoca.getAnio());

        double probExito = Probabilidades.exitoMision(v.getNivelAutorizacion(), riesgo, v.getExperiencia());
        double tirada = azar.nextDouble();
        boolean exito = tirada < probExito;
        boolean critico = !exito && tirada > 1 - 0.04 * riesgo;

        List<String> eventos = new ArrayList<>();
        List<Informe.ArtefactoRecuperado> recuperados = new ArrayList<>();
        List<Informe.ParadojaGenerada> generadas = new ArrayList<>();

        // 1) Resultado
        e.setEstado(exito ? Catalogos.COMPLETADA : Catalogos.ABORTADA);
        eventos.add(exito
                ? v.getNombre() + " cumplió el objetivo en " + epoca.getNombre() + "."
                : "La misión en " + epoca.getNombre() + " fracasó y se ordenó la extracción de emergencia.");

        // 2) Artefactos
        if (exito) {
            int cuantos = 1 + (azar.nextDouble() < 0.3 * riesgo ? 1 : 0);
            List<String> objetos = Botin.objetosPara(epoca.getAnio());
            for (int i = 0; i < cuantos; i++) {
                Artefacto a = new Artefacto();
                a.setNombre(objetos.get(azar.nextInt(objetos.size())));
                a.setExpedicion(e);
                a.setRareza(Probabilidades.rareza(azar.nextDouble(), riesgo));
                a.setUbicacion("Bóveda " + "ABCD".charAt(azar.nextInt(4)) + "-" + String.format("%02d", azar.nextInt(1, 41)));
                a.setNotas("Recuperado en " + epoca.getNombre() + " (" + formatoAnio(epoca.getAnio()) + ").");
                artefactos.save(a);
                recuperados.add(new Informe.ArtefactoRecuperado(a.getNombre(), a.getRareza(), a.getUbicacion()));
            }
        }

        // 3) Paradojas
        if (azar.nextDouble() < Probabilidades.paradoja(riesgo, exito)) {
            List<String> tipos = Catalogos.TIPOS_PARADOJA;
            String tipo = tipos.get(azar.nextInt(tipos.size()));
            List<String> descripciones = Botin.PARADOJAS.get(tipo);
            Paradoja p = new Paradoja();
            p.setExpedicion(e);
            p.setTipo(tipo);
            p.setSeveridad((int) Probabilidades.acotar(azar.nextInt(1, 4) + riesgo + (exito ? 0 : 2), 1, 10));
            p.setDescripcion(descripciones.get(azar.nextInt(descripciones.size())));
            paradojas.save(p);
            generadas.add(new Informe.ParadojaGenerada(tipo, p.getSeveridad(), p.getDescripcion()));
            bitacora.registrar("paradoja", e.getCodigo() + " provocó una paradoja: " + tipo + " (severidad " + p.getSeveridad() + ").", id);
        }

        // 4) Desgaste de la máquina
        int desgaste = Probabilidades.desgaste(riesgo, distancia, exito, azar.nextInt(2, 7));
        int integridad = Math.max(0, m.getIntegridad() - desgaste);
        String estadoMaquina = Probabilidades.estadoMaquina(integridad, riesgo);
        m.setIntegridad(integridad);
        m.setEstado(estadoMaquina);
        if (!Catalogos.OPERATIVA.equals(estadoMaquina)) {
            eventos.add(m.getModelo() + " quedó en estado \"" + estadoMaquina + "\" (integridad " + integridad + "%).");
            bitacora.registrar("alerta", m.getModelo() + " quedó en estado \"" + estadoMaquina + "\" tras " + e.getCodigo() + ".", id);
        }

        // 5) Experiencia del viajero
        int xp = exito ? 20 * riesgo : 5;
        String rangoAnterior = v.getRango();
        v.setExperiencia(v.getExperiencia() + xp);
        boolean ascenso = !rangoAnterior.equals(v.getRango());
        if (ascenso) {
            eventos.add(v.getNombre() + " ascendió al rango " + v.getRango() + ".");
            bitacora.registrar("ascenso", v.getNombre() + " ascendió al rango " + v.getRango() + ".", id);
        }

        // 6) Viajero varado
        if (critico) {
            v.setActivo(false);
            eventos.add(v.getNombre() + " quedó varado en " + epoca.getNombre() + " (" + formatoAnio(epoca.getAnio()) + ") y fue marcado como inactivo.");
            bitacora.registrar("alerta", v.getNombre() + " quedó varado en " + epoca.getNombre() + " (" + formatoAnio(epoca.getAnio()) + ").", id);
        }

        bitacora.registrar("regreso", exito
                ? e.getCodigo() + " regresó con éxito. " + recuperados.size() + " artefacto(s) recuperado(s)."
                : e.getCodigo() + " fue abortada durante el regreso.", id);

        return new Informe.Regreso(e.getCodigo(), exito, Probabilidades.porcentaje(probExito), eventos, recuperados, generadas,
                new Informe.EstadoMaquina(m.getModelo(), desgaste, integridad, estadoMaquina),
                new Informe.EstadoViajero(v.getNombre(), xp, v.getRango(), ascenso), critico);
    }

    // ---------- Abortar ----------
    public Informe.Accion abortar(Long id) {
        Expedicion e = expedicion(id);
        String estado = e.getEstado();
        if (!Catalogos.PLANEADA.equals(estado) && !Catalogos.EN_CURSO.equals(estado)) {
            throw new ReglaNegocioException("Esta expedición ya terminó.");
        }
        e.setEstado(Catalogos.ABORTADA);
        boolean enTransito = Catalogos.EN_CURSO.equals(estado);
        if (enTransito) {
            Maquina m = e.getMaquina();
            m.setIntegridad(Math.max(0, m.getIntegridad() - 15));
            m.setEstado(m.getIntegridad() < 35 ? Catalogos.AVERIADA : Catalogos.OPERATIVA);
        }
        bitacora.registrar("aborto", e.getCodigo() + " fue abortada"
                + (enTransito ? " en tránsito (extracción forzada)." : " antes de partir."), id);
        return new Informe.Accion(true, e.getCodigo() + " abortada.", null);
    }

    // ---------- Resolver paradoja ----------
    public Informe.Accion resolverParadoja(Long paradojaId, Long agenteId) {
        Paradoja p = paradojas.findById(paradojaId).orElseThrow(() -> new NoEncontradoException("Paradoja no encontrada."));
        if (p.isResuelta()) throw new ReglaNegocioException("Esta paradoja ya fue resuelta.");
        Viajero a = viajeros.findById(agenteId).orElseThrow(() -> new ReglaNegocioException("El agente seleccionado no existe."));
        if (!a.isActivo()) throw new ReglaNegocioException(a.getNombre() + " no está activo.");
        expediciones.findFirstByEstadoAndViajeroId(Catalogos.EN_CURSO, agenteId).ifPresent(e -> {
            throw new ReglaNegocioException(a.getNombre() + " está en tránsito con " + e.getCodigo() + ".");
        });

        ThreadLocalRandom azar = ThreadLocalRandom.current();
        String codigo = p.getExpedicion().getCodigo();
        Long expedicionId = p.getExpedicion().getId();
        double prob = Probabilidades.resolverParadoja(a.getNivelAutorizacion(), a.esAgenteCorreccion(), a.getExperiencia(), p.getSeveridad());
        int porcentaje = Probabilidades.porcentaje(prob);

        if (azar.nextDouble() < prob) {
            int xp = p.getSeveridad() * 5;
            p.setResuelta(true);
            a.setExperiencia(a.getExperiencia() + xp);
            bitacora.registrar("resolucion", a.getNombre() + " resolvió la paradoja \"" + p.getTipo() + "\" de " + codigo + ". +" + xp + " XP.", expedicionId);
            return new Informe.Accion(true, "Paradoja corregida por " + a.getNombre() + ". +" + xp + " XP.", porcentaje);
        }
        int nueva = Math.min(10, p.getSeveridad() + 1);
        p.setSeveridad(nueva);
        bitacora.registrar("alerta", a.getNombre() + " no logró corregir \"" + p.getTipo() + "\" de " + codigo + ". Severidad: " + nueva + ".", expedicionId);
        return new Informe.Accion(false, a.getNombre() + " no logró corregirla. La severidad aumentó a " + nueva + ".", porcentaje);
    }

    // ---------- Reparar / rescatar máquina ----------
    public Informe.Accion reparar(Long maquinaId) {
        Maquina m = maquinas.findById(maquinaId).orElseThrow(() -> new NoEncontradoException("Máquina no encontrada."));
        expediciones.findFirstByEstadoAndMaquinaId(Catalogos.EN_CURSO, maquinaId).ifPresent(e -> {
            throw new ReglaNegocioException("\"" + m.getModelo() + "\" está en uso por " + e.getCodigo() + ".");
        });

        if (Catalogos.PERDIDA.equals(m.getEstado())) {
            if (ThreadLocalRandom.current().nextDouble() < 0.4) {
                m.setEstado(Catalogos.AVERIADA);
                m.setIntegridad(30);
                bitacora.registrar("reparacion", "Se rescató \"" + m.getModelo() + "\" del flujo temporal. Requiere reparación.");
                return new Informe.Accion(true, "\"" + m.getModelo() + "\" fue rescatada. Estado: averiada, requiere reparación.", 40);
            }
            bitacora.registrar("alerta", "Falló el intento de rescate de \"" + m.getModelo() + "\".");
            return new Informe.Accion(false, "El rescate falló. \"" + m.getModelo() + "\" sigue perdida en el tiempo.", 40);
        }
        if (m.getIntegridad() == 100 && Catalogos.OPERATIVA.equals(m.getEstado())) {
            throw new ReglaNegocioException("\"" + m.getModelo() + "\" ya está en perfectas condiciones.");
        }
        int anterior = m.getIntegridad();
        m.setIntegridad(100);
        m.setEstado(Catalogos.OPERATIVA);
        bitacora.registrar("reparacion", "\"" + m.getModelo() + "\" fue reparada (integridad " + anterior + "% → 100%).");
        return new Informe.Accion(true, "\"" + m.getModelo() + "\" reparada y operativa.", null);
    }
}
