import { Alert, Button, Card, Col, ListGroup, ProgressBar, Row, Table } from 'react-bootstrap';
import { Link } from 'react-router-dom';
import AccionesRegistro from '../components/AccionesRegistro';
import Encabezado from '../components/Encabezado';
import EstadoBadge from '../components/EstadoBadge';
import Feed from '../components/Feed';
import LineaTiempo from '../components/LineaTiempo';
import { RECURSOS } from '../config/recursos';
import { useApp } from '../context/app-context';
import { fmtAnio, tonoEstabilidad } from '../util/formato';

export default function Panel() {
  const { stats: s, abrirDetalle } = useApp();
  if (!s) return <div className="spinner-border text-primary" role="status" />;

  const t = tonoEstabilidad(s.estabilidad);
  const veredicto = s.estabilidad > 70 ? 'Línea temporal estable'
    : s.estabilidad > 40 ? 'Fluctuaciones detectadas' : 'Estabilidad crítica';

  return (
    <>
      <Encabezado titulo="Centro de control" descripcion="Resumen operativo de la agencia." />

      {s.estabilidad <= 40 && (
        <Alert variant="danger" className="d-flex gap-2">
          <i className="bi bi-exclamation-triangle-fill" />
          <div><strong>Estabilidad crítica ({s.estabilidad}%).</strong> Se recomienda asignar agentes a las paradojas abiertas.</div>
        </Alert>
      )}
      {s.alertas.length > 0 && (
        <Alert variant="warning">
          <div className="fw-semibold mb-1"><i className="bi bi-exclamation-triangle" /> Alertas activas</div>
          <ul className="mb-0">
            {s.alertas.map((a) => (
              <li key={`${a.recurso}-${a.id}`}>
                <Alert.Link href="#" onClick={(e) => { e.preventDefault(); abrirDetalle(a.recurso, a.id); }}>{a.texto}</Alert.Link>
              </li>
            ))}
          </ul>
        </Alert>
      )}

      <Row xs={2} md={3} xl={6} className="g-3 mb-2">
        {Object.entries(RECURSOS).filter(([, r]) => !r.soloAdmin).map(([k, r]) => (
          <Col key={k}>
            <Card as={Link} to={`/${k}`} className="h-100 text-decoration-none">
              <Card.Body>
                <div className="text-body-secondary small"><i className={`bi ${r.icon}`} /> {r.label}</div>
                <div className="fs-3 fw-semibold">{s.counts[k]}</div>
              </Card.Body>
            </Card>
          </Col>
        ))}
      </Row>

      <Row className="g-3 mb-3">
        <Col lg={4}>
          <Card className="h-100">
            <Card.Header className="bg-body">Estabilidad temporal</Card.Header>
            <Card.Body>
              <div className="d-flex align-items-baseline gap-2">
                <span className={`display-5 fw-semibold text-${t}-emphasis`}>{s.estabilidad}%</span>
                <span className="text-body-secondary">{veredicto}</span>
              </div>
              <ProgressBar now={s.estabilidad} variant={t} className="my-3" style={{ height: 10 }} />
              <dl className="row small mb-0">
                <dt className="col-7 fw-normal text-body-secondary">Paradojas abiertas</dt>
                <dd className="col-5 text-end mb-1">{s.paradojasAbiertas}</dd>
                <dt className="col-7 fw-normal text-body-secondary">Operaciones activas</dt>
                <dd className="col-5 text-end mb-0">{s.activas.length}</dd>
              </dl>
            </Card.Body>
            {s.paradojasAbiertas > 0 && (
              <Card.Footer className="bg-body">
                <Button as={Link} to="/paradojas" size="sm" variant="outline-primary">Gestionar paradojas</Button>
              </Card.Footer>
            )}
          </Card>
        </Col>
        <Col lg={8}>
          <Card className="h-100">
            <Card.Header className="bg-body d-flex justify-content-between">
              <span>Línea del tiempo de destinos</span>
              <small className="text-body-secondary">Escala logarítmica respecto al presente</small>
            </Card.Header>
            <Card.Body><LineaTiempo puntos={s.linea} /></Card.Body>
          </Card>
        </Col>
      </Row>

      <Card className="mb-3">
        <Card.Header className="bg-body">Operaciones en marcha</Card.Header>
        {s.activas.length ? (
          <Table hover responsive className="align-middle mb-0 tabla-clickable">
            <thead>
              <tr><th>Código</th><th>Destino</th><th>Año</th><th>Riesgo</th><th>Viajero</th><th>Máquina</th><th>Estado</th><th className="text-end">Acciones</th></tr>
            </thead>
            <tbody>
              {s.activas.map((e) => (
                <tr key={e.id} onClick={() => abrirDetalle('expediciones', e.id)}>
                  <td className="fw-semibold">{e.codigo}</td>
                  <td>{e.epocaNombre}</td>
                  <td className="font-monospace small text-nowrap">{fmtAnio(e.epocaAnio)}</td>
                  <td><EstadoBadge valor={e.nivelRiesgo} /></td>
                  <td>{e.viajeroNombre}</td>
                  <td>{e.maquinaModelo}</td>
                  <td><EstadoBadge valor={e.estado} /></td>
                  <td className="text-end text-nowrap"><AccionesRegistro recurso="expediciones" registro={e} /></td>
                </tr>
              ))}
            </tbody>
          </Table>
        ) : (
          <Card.Body className="text-body-secondary">
            No hay expediciones planeadas ni en curso. <Link to="/expediciones">Ir a expediciones</Link>.
          </Card.Body>
        )}
      </Card>

      <Row className="g-3">
        <Col lg={5}>
          <Card className="h-100">
            <Card.Header className="bg-body">Cuadro de honor</Card.Header>
            <ListGroup variant="flush">
              {s.ranking.map((v, i) => (
                <ListGroup.Item key={v.id} action className="d-flex align-items-center gap-3" onClick={() => abrirDetalle('viajeros', v.id)}>
                  <span className={`badge rounded-pill ${i === 0 ? 'text-bg-primary' : 'text-bg-light border'}`}>{i + 1}</span>
                  <div className="me-auto">
                    <div className="fw-semibold">{v.nombre} {!v.activo && <EstadoBadge valor="Inactivo" tono="secondary" />}</div>
                    <small className="text-body-secondary">{v.especialidad}</small>
                  </div>
                  <div className="text-end small">
                    <div className="fw-semibold">{v.rango}</div>
                    <div className="text-body-secondary">{v.experiencia} XP</div>
                  </div>
                </ListGroup.Item>
              ))}
            </ListGroup>
          </Card>
        </Col>
        <Col lg={7}>
          <Card className="h-100">
            <Card.Header className="bg-body d-flex justify-content-between">
              <span>Bitácora reciente</span>
              <Link to="/bitacora" className="small">Ver completa</Link>
            </Card.Header>
            <Feed eventos={s.bitacora.slice(0, 8)} />
          </Card>
        </Col>
      </Row>
    </>
  );
}
