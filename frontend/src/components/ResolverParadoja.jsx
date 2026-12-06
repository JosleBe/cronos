import { useEffect, useState } from 'react';
import { Alert, Button, Form, Modal } from 'react-bootstrap';
import { api, mensajesError } from '../api/cliente';
import { useApp } from '../context/app-context';
import { probResolver } from '../util/formato';
import Barra from './Barra';

/** Asigna un agente a una paradoja y muestra la probabilidad estimada de éxito. */
export default function ResolverParadoja({ paradojaId, onClose }) {
  const { notificar, recargar } = useApp();
  const [datos, setDatos] = useState(null);
  const [agenteId, setAgenteId] = useState('');
  const [enviando, setEnviando] = useState(false);

  useEffect(() => {
    Promise.all([api(`paradojas/${paradojaId}`), api('viajeros'), api('expediciones')]).then(([paradoja, viajeros, expediciones]) => {
      const ocupados = new Set(expediciones.filter((e) => e.estado === 'En curso').map((e) => e.viajeroId));
      const disponibles = viajeros
        .filter((a) => a.activo && !ocupados.has(a.id))
        .map((a) => ({ ...a, prob: probResolver(a, paradoja.severidad) }))
        .sort((a, b) => b.prob - a.prob);
      setDatos({ paradoja, disponibles });
      setAgenteId(disponibles[0]?.id ?? '');
    });
  }, [paradojaId]);

  const enviar = async (e) => {
    e.preventDefault();
    if (!agenteId) return;
    setEnviando(true);
    try {
      const r = await api(`paradojas/${paradojaId}/resolver`, { method: 'POST', body: { agenteId: Number(agenteId) } });
      notificar(r.mensaje, r.exito ? 'success' : 'warning');
      recargar();
      onClose();
    } catch (err) {
      notificar(mensajesError(err)[0], 'danger');
      setEnviando(false);
    }
  };

  return (
    <Modal show onHide={onClose}>
      <Form onSubmit={enviar}>
        <Modal.Header closeButton><Modal.Title as="h5">Asignar agente a paradoja</Modal.Title></Modal.Header>
        <Modal.Body>
          {!datos ? <div className="text-center"><div className="spinner-border spinner-border-sm" /></div> : (
            <>
              <div className="d-flex justify-content-between align-items-center mb-1">
                <strong>{datos.paradoja.tipo}</strong><Barra valor={datos.paradoja.severidad} tipo="severidad" />
              </div>
              <p className="text-body-secondary small">{datos.paradoja.descripcion}</p>
              {datos.disponibles.length ? (
                <>
                  <Form.Label htmlFor="agente">Agente disponible</Form.Label>
                  <Form.Select id="agente" value={agenteId} onChange={(e) => setAgenteId(e.target.value)}>
                    {datos.disponibles.map((a) => (
                      <option key={a.id} value={a.id}>
                        {a.nombre} — {a.especialidad}, nivel {a.nivelAutorizacion} ({a.prob}% de éxito)
                      </option>
                    ))}
                  </Form.Select>
                  <Form.Text>Si el intento falla, la severidad aumenta un punto. Los agentes de corrección tienen +20% de probabilidad.</Form.Text>
                </>
              ) : <Alert variant="warning" className="mb-0">No hay agentes activos disponibles.</Alert>}
            </>
          )}
        </Modal.Body>
        <Modal.Footer>
          <Button variant="outline-secondary" onClick={onClose}>Cancelar</Button>
          <Button type="submit" disabled={!agenteId || enviando}>Asignar</Button>
        </Modal.Footer>
      </Form>
    </Modal>
  );
}
