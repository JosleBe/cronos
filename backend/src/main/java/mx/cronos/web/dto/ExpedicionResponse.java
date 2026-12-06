package mx.cronos.web.dto;

import java.time.LocalDate;
import mx.cronos.dominio.Expedicion;

public record ExpedicionResponse(
        Long id, String codigo,
        Long viajeroId, String viajeroNombre,
        Long maquinaId, String maquinaModelo,
        Long epocaId, String epocaNombre, Integer epocaAnio, String nivelRiesgo,
        LocalDate fechaSalida, String estado, String objetivo) {

    public static ExpedicionResponse de(Expedicion e) {
        return new ExpedicionResponse(
                e.getId(), e.getCodigo(),
                e.getViajero().getId(), e.getViajero().getNombre(),
                e.getMaquina().getId(), e.getMaquina().getModelo(),
                e.getEpoca().getId(), e.getEpoca().getNombre(), e.getEpoca().getAnio(), e.getEpoca().getNivelRiesgo(),
                e.getFechaSalida(), e.getEstado(), e.getObjetivo());
    }
}
