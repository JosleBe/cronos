import { useCallback, useEffect, useMemo, useState } from 'react';
import { api, EVENTO_SESION_EXPIRADA, guardarSesion, leerSesion } from '../api/cliente';
import { permisosDe, SesionContext } from './sesion-context';

export default function SesionProvider({ children }) {
  const [sesion, setSesion] = useState(leerSesion);
  const [aviso, setAviso] = useState(null);

  const cerrarSesion = useCallback((mensaje = null) => {
    guardarSesion(null);
    setSesion(null);
    setAviso(mensaje);
  }, []);

  const iniciarSesion = useCallback(async (username, password) => {
    const nueva = await api('auth/login', { method: 'POST', body: { username, password } });
    guardarSesion(nueva);
    setAviso(null);
    setSesion(nueva);
  }, []);

  // Al recargar la página confirma que la cuenta sigue activa y actualiza su rol
  const token = sesion?.token;
  useEffect(() => {
    if (!token) return;
    api('auth/yo')
      .then((usuario) => setSesion((s) => {
        if (!s) return s;
        const actualizada = { ...s, usuario };
        guardarSesion(actualizada);
        return actualizada;
      }))
      .catch(() => {});
  }, [token]);

  // Cierre automático cuando el token expira o deja de ser válido
  useEffect(() => {
    const expirada = () => cerrarSesion('Tu sesión expiró. Inicia sesión de nuevo.');
    window.addEventListener(EVENTO_SESION_EXPIRADA, expirada);
    let temporizador;
    if (sesion) {
      const restante = new Date(sesion.expira) - Date.now();
      temporizador = setTimeout(expirada, Math.max(0, Math.min(restante, 2 ** 31 - 1)));
    }
    return () => {
      window.removeEventListener(EVENTO_SESION_EXPIRADA, expirada);
      clearTimeout(temporizador);
    };
  }, [sesion, cerrarSesion]);

  const valor = useMemo(() => ({
    usuario: sesion?.usuario ?? null,
    puede: permisosDe(sesion?.usuario?.rol),
    aviso,
    iniciarSesion,
    cerrarSesion,
  }), [sesion, aviso, iniciarSesion, cerrarSesion]);

  return <SesionContext.Provider value={valor}>{children}</SesionContext.Provider>;
}
