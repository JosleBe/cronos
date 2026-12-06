export const fmtAnio = (a) =>
  a < 0 ? `${Math.abs(a).toLocaleString('es-MX')} a.C.` : `${a} d.C.`;

export const fmtNumero = (campo, v) => {
  if (campo === 'anio' || campo === 'epocaAnio') return fmtAnio(v);
  if (campo.startsWith('anio')) return String(v);
  return Number(v).toLocaleString('es-MX');
};

export const fmtMomento = (iso) => (iso ? iso.replace('T', ' ') : '');

// Color de Bootstrap según el valor de un campo de catálogo
const TONOS = {
  success: ['Operativa', 'Completada', 'Bajo', 'Común'],
  warning: ['En mantenimiento', 'Planeada', 'Medio', 'Raro'],
  danger: ['Averiada', 'Abortada', 'Alto', 'Perdida en el tiempo'],
  dark: ['Extremo'],
  primary: ['En curso', 'Único', 'Imposible'],
};
export const tono = (v) => Object.keys(TONOS).find((k) => TONOS[k].includes(v)) || 'secondary';

export const tonoEstabilidad = (e) => (e > 70 ? 'success' : e > 40 ? 'warning' : 'danger');

export const rango = (rangos, xp) => rangos.find((r) => xp >= r.minimo)?.nombre ?? '';
export const siguienteRango = (rangos, xp) => [...rangos].reverse().find((r) => r.minimo > xp);

// Estimación de la probabilidad de corregir una paradoja (misma fórmula que el backend)
export const probResolver = (agente, severidad) => {
  const p = 0.35 + agente.nivelAutorizacion * 0.1
    + (agente.especialidad === 'Agente de corrección' ? 0.2 : 0)
    + Math.min(0.1, agente.experiencia / 2000) - severidad * 0.05;
  return Math.round(Math.min(0.95, Math.max(0.05, p)) * 100);
};
