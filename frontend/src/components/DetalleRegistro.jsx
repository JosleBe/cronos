import { useEffect, useState } from 'react';
import { Badge, Button, Card, Col, ListGroup, Offcanvas, Row } from 'react-bootstrap';
import { api } from '../api/cliente';
import { RECURSOS } from '../config/recursos';
import { useApp } from '../context/app-context';
import { useSesion } from '../context/sesion-context';
import { siguienteRango } from '../util/formato';
import AccionesRegistro from './AccionesRegistro';
import EstadoBadge from './EstadoBadge';
import Feed from './Feed';
import Valor from './Valor';

/** Ficha lateral con los datos del registro, sus relaciones y sus acciones. */
export default function DetalleRegistro({ detalle, onClose }) {
  const { catalogos, version, abrirDetalle, abrirFormulario, eliminar, notificar } = useApp();
  const { puede } = useSesion();
  const [datos, setDatos] = useState(null);

  useEffect(() => {
    if (!detalle) return;
    const config = RECURSOS[detalle.recurso];
    Promise.all([
      api(`${detalle.recurso}/${detalle.id}`),
      ...config.hijos.map((h) => api(`${h.recurso}?${h.filtro}=${detalle.id}`)),
      config.conBitacora ? api(`bitacora?expedicionId=${detalle.id}`) : Promise.resolve([]),
    ])
      .then(([registro, ...resto]) => {
        const bitacora = resto.pop();
        setDatos({ registro, hijos: resto, bitacora });
      })
      .catch((err) => {
        notificar(err.error || 'No se pudo cargar el registro.', 'danger');
        onClose();
      });
  }, [detalle, version, notificar, onClose]);

  const config = detalle ? RECURSOS[detalle.recurso] : null;
  const registro = datos?.registro;

  return (
    <Offcanvas show={!!detalle} onHide={onClose} placement="end" className="detalle-registro">
      {config && registro && (
        <>
          <Offcanvas.Header closeButton className="border-bottom">
            <div>
              <small className="text-body-secondary"><i className={`bi ${config.icon}`} /> {config.singular} #{registro.id}</small>
              <Offcanvas.Title as="h5">{registro[config.display]}</Offcanvas.Title>
            </div>
          </Offcanvas.Header>
          <Offcanvas.Body>
            <div className="mb-4"><AccionesRegistro recurso={detalle.recurso} registro={registro} /></div>

            {config.campos.some((c) => c.type === 'ref') && (
              <ListGroup className="mb-4">
                {config.campos.filter((c) => c.type === 'ref').map((c) => (
                  <ListGroup.Item
                    key={c.name} action
                    className="d-flex justify-content-between align-items-center"
                    onClick={() => abrirDetalle(c.ref, registro[c.name])}
                  >
                    <span className="small text-body-secondary"><i className={`bi ${RECURSOS[c.ref].icon}`} /> {c.label}</span>
                    <span className="fw-semibold">{registro[c.etiqueta]} <i className="bi bi-chevron-right small text-body-secondary" /></span>
                  </ListGroup.Item>
                ))}
              </ListGroup>
            )}

            <Row className="g-3">
              {config.campos.filter((c) => c.type !== 'ref' && !c.soloFormulario).map((c) => {
                const sig = c.format === 'rango' ? siguienteRango(catalogos.rangos, registro[c.name]) : null;
                return (
                  <Col xs={c.type === 'textarea' ? 12 : 6} key={c.name}>
                    <div className="small text-body-secondary">{c.label}</div>
                    <div><Valor campo={c} registro={registro} enTabla={false} /></div>
                    {sig && <div className="small text-body-secondary">Faltan {sig.minimo - registro[c.name]} XP para {sig.nombre}</div>}
                    {c.name === 'anio' && (
                      <div className="small text-body-secondary">
                        {Math.abs(catalogos.anioActual - registro.anio).toLocaleString('es-MX')} años de distancia
                      </div>
                    )}
                  </Col>
                );
              })}
            </Row>

            {config.hijos.map((h, i) => {
              const hijo = RECURSOS[h.recurso];
              const filas = datos.hijos[i] || [];
              return (
                <div key={h.recurso}>
                  <h6 className="mt-4 d-flex align-items-center gap-2">
                    <i className={`bi ${hijo.icon}`} /> {hijo.label} <Badge bg="light" text="dark" className="border">{filas.length}</Badge>
                  </h6>
                  {filas.length ? (
                    <ListGroup>
                      {filas.map((x) => (
                        <ListGroup.Item key={x.id} action className="d-flex align-items-center gap-2" onClick={() => abrirDetalle(h.recurso, x.id)}>
                          <span className="me-auto">{x[hijo.display]}</span>
                          {x.estado && <EstadoBadge valor={x.estado} />}
                          {x.rareza && <EstadoBadge valor={x.rareza} />}
                          {h.recurso === 'paradojas' && (x.resuelta
                            ? <EstadoBadge valor="Resuelta" tono="success" />
                            : <EstadoBadge valor={`Severidad ${x.severidad}`} tono="danger" />)}
                        </ListGroup.Item>
                      ))}
                    </ListGroup>
                  ) : <p className="text-body-secondary small">Sin registros.</p>}
                </div>
              );
            })}

            {config.conBitacora && datos.bitacora.length > 0 && (
              <>
                <h6 className="mt-4"><i className="bi bi-journal-text" /> Bitácora de la misión</h6>
                <Card><Feed eventos={datos.bitacora} /></Card>
              </>
            )}
          </Offcanvas.Body>
          {(puede.editar || puede.eliminar) && (
            <div className="border-top p-3 d-flex justify-content-end gap-2">
              {puede.editar && (
                <Button variant="outline-secondary" onClick={() => abrirFormulario(detalle.recurso, registro)}>
                  <i className="bi bi-pencil" /> Editar
                </Button>
              )}
              {puede.eliminar && (
                <Button variant="outline-danger" onClick={() => eliminar(detalle.recurso, registro)}>
                  <i className="bi bi-trash" /> Eliminar
                </Button>
              )}
            </div>
          )}
        </>
      )}
    </Offcanvas>
  );
}
