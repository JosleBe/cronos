// Cliente HTTP mínimo para la API REST de Cronos.
// Adjunta el JWT de la sesión y, si la API responde 401, avisa que la sesión expiró.
// Los errores del backend llegan como { error, details[] } y se lanzan tal cual.

// localStorage se comparte por dominio: prod (/front2/) y test (/front-test2/) viven en el mismo,
// así que la clave incluye la ruta base para que cada ambiente tenga su propia sesión.
const CLAVE_SESION = `cronos.sesion:${import.meta.env.BASE_URL}`;
export const EVENTO_SESION_EXPIRADA = 'cronos:sesion-expirada';
// En prod la API vive bajo /front2/api; en local, /api (proxy de Vite).
const API_BASE = (import.meta.env.VITE_API_BASE_URL || '/api').replace(/\/$/, '');

export function leerSesion() {
  try {
    const s = JSON.parse(localStorage.getItem(CLAVE_SESION));
    return s && new Date(s.expira) > new Date() ? s : null;
  } catch {
    return null;
  }
}

export function guardarSesion(sesion) {
  if (sesion) localStorage.setItem(CLAVE_SESION, JSON.stringify(sesion));
  else localStorage.removeItem(CLAVE_SESION);
}

export async function api(ruta, { method = 'GET', body } = {}) {
  const headers = {};
  if (body) headers['Content-Type'] = 'application/json';
  const token = leerSesion()?.token;
  if (token) headers.Authorization = `Bearer ${token}`;

  const res = await fetch(`${API_BASE}/${ruta}`, {
    method,
    headers,
    body: body ? JSON.stringify(body) : undefined,
  });
  if (res.status === 204) return null;
  let data;
  try {
    data = await res.json();
  } catch {
    data = { error: `Error ${res.status} al comunicarse con el servidor.` };
  }
  if (res.status === 401 && token) window.dispatchEvent(new Event(EVENTO_SESION_EXPIRADA));
  if (!res.ok) throw data;
  return data;
}

export const mensajesError = (err) =>
  err?.details?.length ? err.details : [err?.error || 'Ocurrió un error inesperado.'];
