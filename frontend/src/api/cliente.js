// Cliente HTTP mínimo para la API REST de Cronos.
// Los errores del backend llegan como { error, details[] } y se lanzan tal cual.
export async function api(ruta, { method = 'GET', body } = {}) {
  const res = await fetch(`/api/${ruta}`, {
    method,
    headers: body ? { 'Content-Type': 'application/json' } : undefined,
    body: body ? JSON.stringify(body) : undefined,
  });
  if (res.status === 204) return null;
  let data;
  try {
    data = await res.json();
  } catch {
    data = { error: `Error ${res.status} al comunicarse con el servidor.` };
  }
  if (!res.ok) throw data;
  return data;
}

export const mensajesError = (err) =>
  err?.details?.length ? err.details : [err?.error || 'Ocurrió un error inesperado.'];
