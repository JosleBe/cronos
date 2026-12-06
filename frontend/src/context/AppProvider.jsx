import { useCallback, useEffect, useMemo, useState } from 'react';
import { api } from '../api/cliente';
import { RECURSOS } from '../config/recursos';
import { AppContext } from './app-context';
import Confirmacion from '../components/Confirmacion';
import DetalleRegistro from '../components/DetalleRegistro';
import FormularioRegistro from '../components/FormularioRegistro';
import InformeRegreso from '../components/InformeRegreso';
import Notificaciones from '../components/Notificaciones';
import ResolverParadoja from '../components/ResolverParadoja';

let siguienteToast = 1;

export default function AppProvider({ children }) {
  const [catalogos, setCatalogos] = useState(null);
  const [errorCarga, setErrorCarga] = useState(null);
  const [stats, setStats] = useState(null);
  const [version, setVersion] = useState(0);
  const [toasts, setToasts] = useState([]);
  const [confirmacion, setConfirmacion] = useState(null);
  const [formulario, setFormulario] = useState(null);
  const [detalle, setDetalle] = useState(null);
  const [informe, setInforme] = useState(null);
  const [resolverId, setResolverId] = useState(null);

  useEffect(() => {
    api('catalogos').then(setCatalogos).catch(() => setErrorCarga('No fue posible conectar con la API.'));
  }, []);

  useEffect(() => {
    api('stats').then(setStats).catch(() => {});
  }, [version]);

  /** Fuerza a todas las vistas a volver a consultar la API. */
  const recargar = useCallback(() => setVersion((v) => v + 1), []);

  const notificar = useCallback((mensaje, tipo = 'success') => {
    setToasts((t) => [...t, { id: siguienteToast++, mensaje, tipo }]);
  }, []);
  const quitarToast = useCallback((id) => setToasts((t) => t.filter((x) => x.id !== id)), []);

  const confirmar = useCallback((opciones) => new Promise((resolve) => {
    setConfirmacion({ ...opciones, resolve });
  }), []);
  const cerrarConfirmacion = (ok) => {
    confirmacion?.resolve(ok);
    setConfirmacion(null);
  };

  const abrirDetalle = useCallback((recurso, id) => setDetalle({ recurso, id }), []);
  const cerrarDetalle = useCallback(() => setDetalle(null), []);

  const abrirFormulario = useCallback((recurso, registro = null) => {
    setDetalle(null);
    setFormulario({ recurso, registro, hoy: new Date().toISOString().slice(0, 10), clave: Date.now() });
  }, []);

  const eliminar = useCallback(async (recurso, registro) => {
    const r = RECURSOS[recurso];
    const ok = await confirmar({
      titulo: `Eliminar ${r.singular.toLowerCase()}`,
      mensaje: `Se eliminará "${registro[r.display]}" de ${r.label.toLowerCase()}. Esta acción no se puede deshacer.`,
      boton: 'Eliminar',
    });
    if (!ok) return;
    try {
      await api(`${recurso}/${registro.id}`, { method: 'DELETE' });
      notificar(`Registro eliminado de ${r.label}.`);
      setDetalle((d) => (d?.recurso === recurso && d?.id === registro.id ? null : d));
      recargar();
    } catch (err) {
      notificar(err.error || 'No se pudo eliminar.', 'danger');
    }
  }, [confirmar, notificar, recargar]);

  /** Acciones de la simulación: lanzar, regresar, abortar, resolver y reparar. */
  const ejecutar = useCallback(async (accion, id) => {
    if (accion === 'resolver') {
      setResolverId(id);
      return;
    }
    if (accion === 'abortar') {
      const ok = await confirmar({
        titulo: 'Abortar expedición',
        mensaje: 'Se cancelará la expedición. Si ya está en tránsito, la extracción forzada reduce 15% la integridad de la máquina.',
        boton: 'Abortar',
      });
      if (!ok) return;
    }
    const recurso = accion === 'reparar' ? 'maquinas' : 'expediciones';
    try {
      const r = await api(`${recurso}/${id}/${accion}`, { method: 'POST' });
      if (accion === 'regresar') setInforme(r);
      else notificar(r.mensaje, r.exito ? 'success' : 'warning');
      recargar();
    } catch (err) {
      notificar(err.details?.[0] || err.error || 'No se pudo completar la acción.', 'danger');
    }
  }, [confirmar, notificar, recargar]);

  const valor = useMemo(() => ({
    catalogos, stats, version, recargar, notificar, confirmar,
    abrirDetalle, abrirFormulario, eliminar, ejecutar,
  }), [catalogos, stats, version, recargar, notificar, confirmar, abrirDetalle, abrirFormulario, eliminar, ejecutar]);

  if (errorCarga) {
    return <div className="container py-5"><div className="alert alert-danger">{errorCarga}</div></div>;
  }
  if (!catalogos) {
    return <div className="d-flex justify-content-center py-5"><div className="spinner-border text-primary" role="status" /></div>;
  }

  return (
    <AppContext.Provider value={valor}>
      {children}
      {formulario && (
        <FormularioRegistro key={formulario.clave} {...formulario} onClose={() => setFormulario(null)} />
      )}
      <DetalleRegistro
        key={detalle ? `${detalle.recurso}:${detalle.id}` : 'cerrado'}
        detalle={detalle}
        onClose={cerrarDetalle}
      />
      <InformeRegreso informe={informe} onClose={() => setInforme(null)} />
      {resolverId && <ResolverParadoja key={resolverId} paradojaId={resolverId} onClose={() => setResolverId(null)} />}
      <Confirmacion datos={confirmacion} onClose={cerrarConfirmacion} />
      <Notificaciones toasts={toasts} onClose={quitarToast} />
    </AppContext.Provider>
  );
}
