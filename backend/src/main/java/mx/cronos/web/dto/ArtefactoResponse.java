package mx.cronos.web.dto;

import mx.cronos.dominio.Artefacto;

public record ArtefactoResponse(
        Long id, String nombre, Long expedicionId, String expedicionCodigo,
        String rareza, String ubicacion, String notas) {

    public static ArtefactoResponse de(Artefacto a) {
        return new ArtefactoResponse(a.getId(), a.getNombre(), a.getExpedicion().getId(), a.getExpedicion().getCodigo(),
                a.getRareza(), a.getUbicacion(), a.getNotas());
    }
}
