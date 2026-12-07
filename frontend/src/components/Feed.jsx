import { ListGroup } from 'react-bootstrap';
import { BITACORA } from '../config/recursos';
import { fmtMomento } from '../util/formato';

/** Lista de eventos de la bitácora. */
export default function Feed({ eventos }) {
  if (!eventos?.length) return <div className="card-body text-body-secondary">Sin actividad registrada.</div>;
  return (
    <ListGroup variant="flush">
      {eventos.map((b) => {
        const t = BITACORA[b.tipo] || { icon: 'bi-dot', tono: 'secondary' };
        return (
          <ListGroup.Item key={b.id} className="d-flex gap-3">
            <i className={`bi ${t.icon} text-${t.tono}-emphasis mt-1`} />
            <div>
              <div>{b.mensaje}</div>
              <small className="text-body-secondary">
                {fmtMomento(b.momento)}
                {b.usuario && <> · <i className="bi bi-person" /> {b.usuario}</>}
              </small>
            </div>
          </ListGroup.Item>
        );
      })}
    </ListGroup>
  );
}
