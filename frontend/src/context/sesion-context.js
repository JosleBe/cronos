import { createContext, useContext } from 'react';

export const SesionContext = createContext(null);

export const ROLES = {
  ADMINISTRADOR: { label: 'Administrador', tono: 'primary' },
  OPERADOR: { label: 'Operador', tono: 'success' },
  OBSERVADOR: { label: 'Observador', tono: 'secondary' },
};

/** Qué puede hacer cada rol en la interfaz (el backend aplica las mismas reglas). */
export function permisosDe(rol) {
  const admin = rol === 'ADMINISTRADOR';
  const escribe = admin || rol === 'OPERADOR';
  return { crear: escribe, editar: escribe, operar: escribe, eliminar: admin, administrar: admin };
}

/** Usuario autenticado, permisos y acciones de sesión. */
export const useSesion = () => useContext(SesionContext);
