package mx.cronos.servicio;

import java.util.List;

final class Validaciones {

    private Validaciones() {
    }

    static void enCatalogo(String valor, List<String> permitidos, String campo, List<String> errores) {
        if (valor != null && !permitidos.contains(valor)) {
            errores.add("\"" + campo + "\" debe ser uno de: " + String.join(", ", permitidos) + ".");
        }
    }

    static String limpiar(String valor) {
        if (valor == null) return null;
        String v = valor.trim();
        return v.isEmpty() ? null : v;
    }
}
