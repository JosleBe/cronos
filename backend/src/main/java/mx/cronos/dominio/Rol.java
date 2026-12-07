package mx.cronos.dominio;

/** Roles del sistema, de mayor a menor privilegio. */
public enum Rol {
    /** Acceso total, incluida la gestión de usuarios y la eliminación de registros. */
    ADMINISTRADOR,
    /** Crea y edita registros y ejecuta las acciones de la simulación. */
    OPERADOR,
    /** Solo lectura. */
    OBSERVADOR
}
