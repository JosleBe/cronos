package mx.cronos.web.dto;

import mx.cronos.dominio.Paradoja;

public record ParadojaResponse(
        Long id, Long expedicionId, String expedicionCodigo,
        String tipo, Integer severidad, String descripcion, boolean resuelta) {

    public static ParadojaResponse de(Paradoja p) {
        return new ParadojaResponse(p.getId(), p.getExpedicion().getId(), p.getExpedicion().getCodigo(),
                p.getTipo(), p.getSeveridad(), p.getDescripcion(), p.isResuelta());
    }
}
