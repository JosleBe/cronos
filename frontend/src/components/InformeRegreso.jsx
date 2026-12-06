import { Alert, Button, Card, Col, ListGroup, Modal, Row } from 'react-bootstrap';
import Barra from './Barra';
import EstadoBadge from './EstadoBadge';

/** Informe que se muestra al regresar una expedición. */
export default function InformeRegreso({ informe, onClose }) {
  const r = informe;
  const variante = r?.varado ? 'danger' : r?.exito ? 'success' : 'warning';
  return (
    <Modal show={!!r} onHide={onClose} size="lg">
      {r && (
        <>
          <Modal.Header closeButton><Modal.Title as="h5">Informe de regreso · {r.codigo}</Modal.Title></Modal.Header>
          <Modal.Body>
            <Alert variant={variante} className="d-flex justify-content-between align-items-center">
              <strong>{r.exito ? 'Misión cumplida' : 'Misión fallida'}</strong>
              <small>Probabilidad estimada de éxito: {r.probExito}%</small>
            </Alert>
            <ul>{r.eventos.map((e) => <li key={e}>{e}</li>)}</ul>
            <Row className="g-3">
              <Col md={6}>
                <Card className="h-100">
                  <Card.Header className="bg-body small"><i className="bi bi-archive" /> Artefactos recuperados</Card.Header>
                  <ListGroup variant="flush">
                    {r.artefactos.length ? r.artefactos.map((a, i) => (
                      <ListGroup.Item key={i} className="d-flex justify-content-between align-items-center">
                        <div>{a.nombre}<div className="small text-body-secondary">{a.ubicacion}</div></div>
                        <EstadoBadge valor={a.rareza} />
                      </ListGroup.Item>
                    )) : <ListGroup.Item className="text-body-secondary">Ninguno</ListGroup.Item>}
                  </ListGroup>
                </Card>
              </Col>
              <Col md={6}>
                <Card className="h-100">
                  <Card.Header className="bg-body small"><i className="bi bi-exclamation-octagon" /> Paradojas generadas</Card.Header>
                  <ListGroup variant="flush">
                    {r.paradojas.length ? r.paradojas.map((p, i) => (
                      <ListGroup.Item key={i}>
                        <div className="d-flex justify-content-between"><strong>{p.tipo}</strong><EstadoBadge valor={`Severidad ${p.severidad}`} tono="danger" /></div>
                        <div className="small text-body-secondary">{p.descripcion}</div>
                      </ListGroup.Item>
                    )) : <ListGroup.Item className="text-body-secondary">Sin alteraciones detectadas</ListGroup.Item>}
                  </ListGroup>
                </Card>
              </Col>
              <Col md={6}>
                <Card className="h-100">
                  <Card.Header className="bg-body small"><i className="bi bi-cpu" /> {r.maquina.modelo}</Card.Header>
                  <Card.Body>
                    <div className="d-flex justify-content-between mb-2">
                      <span>Desgaste: −{r.maquina.desgaste}%</span><EstadoBadge valor={r.maquina.estado} />
                    </div>
                    <Barra valor={r.maquina.integridad} />
                  </Card.Body>
                </Card>
              </Col>
              <Col md={6}>
                <Card className="h-100">
                  <Card.Header className="bg-body small"><i className="bi bi-person-badge" /> {r.viajero.nombre}</Card.Header>
                  <Card.Body>
                    <div>+{r.viajero.xp} XP</div>
                    <div className="text-body-secondary">Rango: {r.viajero.rango}{r.viajero.ascenso && ' (ascenso)'}</div>
                  </Card.Body>
                </Card>
              </Col>
            </Row>
          </Modal.Body>
          <Modal.Footer><Button onClick={onClose}>Cerrar informe</Button></Modal.Footer>
        </>
      )}
    </Modal>
  );
}
