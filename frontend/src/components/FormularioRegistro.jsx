import { useEffect, useState } from 'react';
import { Alert, Button, Col, Form, Modal, Row } from 'react-bootstrap';
import { api, mensajesError } from '../api/cliente';
import { RECURSOS } from '../config/recursos';
import { useApp } from '../context/app-context';
import { ROLES } from '../context/sesion-context';
import { fmtAnio } from '../util/formato';

// Texto adicional en las opciones de referencia para decidir mejor al planear
const detalleOpcion = {
  maquinas: (x) => ` — ${x.estado}, autonomía ${x.autonomiaAnios.toLocaleString('es-MX')} años`,
  epocas: (x) => ` — ${fmtAnio(x.anio)}, riesgo ${x.nivelRiesgo.toLowerCase()}`,
  viajeros: (x) => ` — nivel ${x.nivelAutorizacion}${x.activo ? '' : ', inactivo'}`,
  expediciones: (x) => ` — ${x.epocaNombre}`,
};

function valoresIniciales(campos, registro, hoy) {
  return Object.fromEntries(campos.map((c) => {
    if (registro) return [c.name, registro[c.name] ?? (c.type === 'bool' ? false : '')];
    if (c.type === 'bool') return [c.name, true];
    if (c.type === 'date') return [c.name, hoy];
    return [c.name, ''];
  }));
}

export default function FormularioRegistro({ recurso, registro, hoy, onClose }) {
  const { catalogos, notificar, recargar } = useApp();
  const config = RECURSOS[recurso];
  const campos = config.campos.filter((c) => !c.auto);
  const [valores, setValores] = useState(() => valoresIniciales(campos, registro, hoy));
  const [opciones, setOpciones] = useState({});
  const [errores, setErrores] = useState([]);
  const [guardando, setGuardando] = useState(false);

  // Carga las listas de los campos de referencia y sugiere el siguiente código de expedición
  useEffect(() => {
    const refs = [...new Set(config.campos.filter((c) => c.type === 'ref').map((c) => c.ref))];
    Promise.all(refs.map((r) => api(r))).then((listas) => {
      setOpciones(Object.fromEntries(refs.map((r, i) => [r, listas[i]])));
    });
    if (recurso === 'expediciones' && !registro) {
      api('expediciones').then((lista) => {
        const max = Math.max(0, ...lista.map((x) => Number(x.codigo.match(/\d+/)?.[0] || 0)));
        const sugerido = `EXP-${String(max + 1).padStart(3, '0')}`;
        setValores((v) => (v.codigo ? v : { ...v, codigo: sugerido }));
      });
    }
  }, [config, recurso, registro]);

  const cambiar = (nombre, valor) => setValores((v) => ({ ...v, [nombre]: valor }));

  const guardar = async (e) => {
    e.preventDefault();
    const body = Object.fromEntries(campos.map((c) => {
      const v = valores[c.name];
      if (c.type === 'bool') return [c.name, Boolean(v)];
      if (v === '' || v === null || v === undefined) return [c.name, null];
      if (c.type === 'number' || c.type === 'ref') return [c.name, Number(v)];
      return [c.name, v];
    }));
    setGuardando(true);
    try {
      if (registro) await api(`${recurso}/${registro.id}`, { method: 'PUT', body });
      else await api(recurso, { method: 'POST', body });
      notificar(registro ? 'Cambios guardados.' : `Registro creado en ${config.label}.`);
      recargar();
      onClose();
    } catch (err) {
      setErrores(mensajesError(err));
      setGuardando(false);
    }
  };

  const control = (c) => {
    const requerido = c.required || (c.requeridoAlCrear && !registro);
    const comun = { id: `f-${c.name}`, required: requerido, value: valores[c.name] ?? '', onChange: (e) => cambiar(c.name, e.target.value) };
    switch (c.type) {
      case 'select':
        return (
          <Form.Select {...comun}>
            <option value="">Seleccionar…</option>
            {catalogos[c.catalogo].map((o) => <option key={o} value={o}>{c.format === 'rol' ? ROLES[o]?.label : o}</option>)}
          </Form.Select>
        );
      case 'ref': {
        const display = RECURSOS[c.ref].display;
        return (
          <Form.Select {...comun}>
            <option value="">{opciones[c.ref] ? 'Seleccionar…' : 'Cargando…'}</option>
            {(opciones[c.ref] || []).map((x) => (
              <option key={x.id} value={x.id}>{x[display]}{detalleOpcion[c.ref]?.(x)}</option>
            ))}
          </Form.Select>
        );
      }
      case 'textarea':
        return <Form.Control as="textarea" rows={3} {...comun} />;
      case 'number':
        return <Form.Control type="number" step={1} min={c.min} max={c.max} {...comun} />;
      case 'password':
        return <Form.Control type="password" autoComplete="new-password" {...comun} />;
      case 'date':
        return <Form.Control type="date" {...comun} />;
      default:
        return <Form.Control type="text" {...comun} />;
    }
  };

  return (
    <Modal show onHide={onClose} size="lg" scrollable>
      <Form noValidate onSubmit={guardar}>
        <Modal.Header closeButton>
          <Modal.Title as="h5">{registro ? 'Editar' : 'Registrar'} {config.singular.toLowerCase()}</Modal.Title>
        </Modal.Header>
        <Modal.Body>
          {errores.length > 0 && (
            <Alert variant="danger">
              <div className="fw-semibold mb-1">No se pudo guardar:</div>
              <ul className="mb-0">{errores.map((m) => <li key={m}>{m}</li>)}</ul>
            </Alert>
          )}
          <Row className="g-3">
            {campos.map((c) => (
              c.type === 'bool' ? (
                <Col md={6} key={c.name} className="d-flex align-items-end">
                  <Form.Check
                    type="switch" id={`f-${c.name}`} label={c.label} className="mb-2"
                    checked={Boolean(valores[c.name])} onChange={(e) => cambiar(c.name, e.target.checked)}
                  />
                </Col>
              ) : (
                <Col md={c.type === 'textarea' ? 12 : 6} key={c.name}>
                  <Form.Label htmlFor={`f-${c.name}`}>
                    {c.label}{(c.required || (c.requeridoAlCrear && !registro)) && <span className="text-danger"> *</span>}
                  </Form.Label>
                  {control(c)}
                  {c.ayuda && <Form.Text>{c.ayuda}</Form.Text>}
                </Col>
              )
            ))}
          </Row>
        </Modal.Body>
        <Modal.Footer>
          <Button variant="outline-secondary" onClick={onClose}>Cancelar</Button>
          <Button type="submit" disabled={guardando}>{guardando ? 'Guardando…' : 'Guardar'}</Button>
        </Modal.Footer>
      </Form>
    </Modal>
  );
}
