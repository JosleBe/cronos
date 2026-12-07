// Definición de los recursos administrables (usuarios solo para administradores).
// Las tablas, formularios y fichas de detalle se construyen a partir de esta configuración.
// "catalogo" apunta a una lista de /api/catalogos; "ref" apunta a otro recurso.

export const RECURSOS = {
  viajeros: {
    label: 'Viajeros',
    singular: 'Viajero',
    icon: 'bi-person-badge',
    display: 'nombre',
    descripcion: 'Personal de campo. Acumulan experiencia y rango con cada misión.',
    campos: [
      { name: 'nombre', label: 'Nombre', type: 'text', required: true },
      { name: 'especialidad', label: 'Especialidad', type: 'select', catalogo: 'especialidades', required: true },
      { name: 'nivelAutorizacion', label: 'Nivel de autorización', type: 'number', min: 1, max: 5, required: true },
      { name: 'anioOrigen', label: 'Año de origen', type: 'number', required: true },
      { name: 'activo', label: 'Activo', type: 'bool' },
      { name: 'experiencia', label: 'Rango', type: 'number', auto: true, format: 'rango' },
    ],
    hijos: [{ recurso: 'expediciones', filtro: 'viajeroId' }],
  },

  maquinas: {
    label: 'Máquinas',
    singular: 'Máquina',
    icon: 'bi-cpu',
    display: 'modelo',
    descripcion: 'Flota de transporte temporal. Cada salto reduce su integridad; por debajo de 20% no pueden despegar.',
    campos: [
      { name: 'modelo', label: 'Modelo', type: 'text', required: true },
      { name: 'tipo', label: 'Tipo', type: 'select', catalogo: 'tiposMaquina', required: true },
      { name: 'capacidad', label: 'Capacidad (personas)', type: 'number', min: 1, max: 20, required: true },
      { name: 'autonomiaAnios', label: 'Autonomía (años de salto)', type: 'number', min: 1, required: true },
      { name: 'estado', label: 'Estado', type: 'select', catalogo: 'estadosMaquina', required: true },
      { name: 'integridad', label: 'Integridad', type: 'number', auto: true, format: 'integridad' },
    ],
    hijos: [{ recurso: 'expediciones', filtro: 'maquinaId' }],
  },

  epocas: {
    label: 'Épocas',
    singular: 'Época',
    icon: 'bi-bank',
    display: 'nombre',
    descripcion: 'Destinos autorizados. A mayor nivel de riesgo, mayor probabilidad de incidentes.',
    campos: [
      { name: 'nombre', label: 'Nombre', type: 'text', required: true },
      { name: 'anio', label: 'Año (negativo = a.C.)', type: 'number', required: true },
      { name: 'region', label: 'Región', type: 'text', required: true },
      { name: 'nivelRiesgo', label: 'Nivel de riesgo', type: 'select', catalogo: 'nivelesRiesgo', required: true },
      { name: 'descripcion', label: 'Descripción', type: 'textarea' },
    ],
    hijos: [{ recurso: 'expediciones', filtro: 'epocaId' }],
  },

  expediciones: {
    label: 'Expediciones',
    singular: 'Expedición',
    icon: 'bi-send',
    display: 'codigo',
    descripcion: 'Flujo operativo: Planeada → Lanzar → Regresar. El resultado se determina al regreso.',
    campos: [
      { name: 'codigo', label: 'Código', type: 'text', required: true },
      { name: 'viajeroId', label: 'Viajero', type: 'ref', ref: 'viajeros', etiqueta: 'viajeroNombre', required: true },
      { name: 'maquinaId', label: 'Máquina', type: 'ref', ref: 'maquinas', etiqueta: 'maquinaModelo', required: true },
      { name: 'epocaId', label: 'Destino', type: 'ref', ref: 'epocas', etiqueta: 'epocaNombre', required: true },
      { name: 'fechaSalida', label: 'Fecha de salida', type: 'date', required: true },
      { name: 'estado', label: 'Estado', type: 'select', auto: true },
      { name: 'objetivo', label: 'Objetivo', type: 'textarea' },
    ],
    hijos: [
      { recurso: 'paradojas', filtro: 'expedicionId' },
      { recurso: 'artefactos', filtro: 'expedicionId' },
    ],
    conBitacora: true,
  },

  paradojas: {
    label: 'Paradojas',
    singular: 'Paradoja',
    icon: 'bi-exclamation-octagon',
    display: 'tipo',
    descripcion: 'Incidentes en la línea temporal. Cada punto de severidad abierto reduce 2% la estabilidad.',
    campos: [
      { name: 'expedicionId', label: 'Expedición', type: 'ref', ref: 'expediciones', etiqueta: 'expedicionCodigo', required: true },
      { name: 'tipo', label: 'Tipo', type: 'select', catalogo: 'tiposParadoja', required: true },
      { name: 'severidad', label: 'Severidad (1-10)', type: 'number', min: 1, max: 10, required: true, format: 'severidad' },
      { name: 'descripcion', label: 'Descripción', type: 'textarea', required: true },
      { name: 'resuelta', label: 'Resuelta', type: 'bool', auto: true },
    ],
    hijos: [],
  },

  artefactos: {
    label: 'Artefactos',
    singular: 'Artefacto',
    icon: 'bi-archive',
    display: 'nombre',
    descripcion: 'Inventario de objetos recuperados en expediciones.',
    campos: [
      { name: 'nombre', label: 'Nombre', type: 'text', required: true },
      { name: 'expedicionId', label: 'Recuperado en', type: 'ref', ref: 'expediciones', etiqueta: 'expedicionCodigo', required: true },
      { name: 'rareza', label: 'Rareza', type: 'select', catalogo: 'rarezas', required: true },
      { name: 'ubicacion', label: 'Ubicación en bóveda', type: 'text' },
      { name: 'notas', label: 'Notas', type: 'textarea' },
    ],
    hijos: [],
  },
};

RECURSOS.usuarios = {
  label: 'Usuarios',
  singular: 'Usuario',
  icon: 'bi-people',
  display: 'username',
  soloAdmin: true,
  descripcion: 'Cuentas de acceso. Administrador: todo · Operador: registra y opera · Observador: solo consulta.',
  campos: [
    { name: 'username', label: 'Usuario', type: 'text', required: true },
    { name: 'nombre', label: 'Nombre', type: 'text', required: true },
    { name: 'rol', label: 'Rol', type: 'select', catalogo: 'roles', format: 'rol', required: true },
    { name: 'activo', label: 'Activo', type: 'bool' },
    {
      name: 'password', label: 'Contraseña', type: 'password', soloFormulario: true, requeridoAlCrear: true,
      ayuda: 'Mínimo 8 caracteres. Al editar, déjala vacía para conservar la actual.',
    },
  ],
  hijos: [],
};

export const BITACORA = {
  lanzamiento: { icon: 'bi-rocket-takeoff', label: 'Lanzamiento', tono: 'primary' },
  regreso: { icon: 'bi-arrow-return-left', label: 'Regreso', tono: 'success' },
  paradoja: { icon: 'bi-exclamation-octagon', label: 'Paradoja', tono: 'danger' },
  alerta: { icon: 'bi-exclamation-triangle', label: 'Alerta', tono: 'warning' },
  reparacion: { icon: 'bi-wrench', label: 'Reparación', tono: 'secondary' },
  resolucion: { icon: 'bi-shield-check', label: 'Resolución', tono: 'success' },
  ascenso: { icon: 'bi-award', label: 'Ascenso', tono: 'primary' },
  aborto: { icon: 'bi-x-octagon', label: 'Aborto', tono: 'danger' },
  registro: { icon: 'bi-pencil-square', label: 'Registro', tono: 'secondary' },
};
