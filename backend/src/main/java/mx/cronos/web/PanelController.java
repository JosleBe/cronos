package mx.cronos.web;

import java.util.List;
import java.util.Map;
import mx.cronos.dominio.Catalogos;
import mx.cronos.dominio.EventoBitacora;
import mx.cronos.servicio.BitacoraService;
import mx.cronos.servicio.EstadisticasService;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/** Endpoints de solo lectura: catálogos, estadísticas y bitácora. */
@RestController
@RequestMapping("/api")
public class PanelController {

    private final EstadisticasService estadisticas;
    private final BitacoraService bitacora;
    private final int anioActual;

    public PanelController(EstadisticasService estadisticas, BitacoraService bitacora,
            @Value("${cronos.anio-actual}") int anioActual) {
        this.estadisticas = estadisticas;
        this.bitacora = bitacora;
        this.anioActual = anioActual;
    }

    @GetMapping("/catalogos")
    public Map<String, Object> catalogos() {
        return Catalogos.comoMapa(anioActual);
    }

    @GetMapping("/stats")
    public EstadisticasService.Resumen stats() {
        return estadisticas.resumen();
    }

    @GetMapping("/bitacora")
    public List<EventoBitacora> bitacora(@RequestParam(required = false) Long expedicionId,
            @RequestParam(defaultValue = "100") int limit) {
        return expedicionId != null ? bitacora.deExpedicion(expedicionId) : bitacora.recientes(limit);
    }
}
