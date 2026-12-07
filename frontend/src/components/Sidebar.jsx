import { Badge, Button, Nav, ProgressBar } from 'react-bootstrap';
import { NavLink } from 'react-router-dom';
import { RECURSOS } from '../config/recursos';
import { useApp } from '../context/app-context';
import { ROLES, useSesion } from '../context/sesion-context';
import { tonoEstabilidad } from '../util/formato';

export default function Sidebar() {
  const { stats, catalogos } = useApp();
  const { usuario, puede, cerrarSesion } = useSesion();
  const items = [
    { to: '/', icon: 'bi-speedometer2', label: 'Centro de control' },
    ...Object.entries(RECURSOS).filter(([, r]) => !r.soloAdmin || puede.administrar).map(([k, r]) => ({ to: `/${k}`, icon: r.icon, label: r.label, n: stats?.counts?.[k] })),
    { to: '/bitacora', icon: 'bi-journal-text', label: 'Bitácora' },
  ];
  const estabilidad = stats?.estabilidad ?? 100;

  return (
    <aside className="sidebar bg-body border-end d-flex flex-column p-3">
      <div className="d-flex align-items-center gap-2 mb-4 px-2">
        <i className="bi bi-hourglass-split fs-4 text-primary" />
        <div>
          <div className="fw-semibold lh-1">Cronos</div>
          <small className="text-body-secondary">Agencia de Viajes en el Tiempo</small>
        </div>
      </div>
      <Nav variant="pills" className="flex-column gap-1">
        {items.map((it) => (
          <Nav.Link as={NavLink} to={it.to} end key={it.to} className="d-flex align-items-center gap-2">
            <i className={`bi ${it.icon}`} /> <span>{it.label}</span>
            {it.n != null && <Badge bg="secondary" className="ms-auto">{it.n}</Badge>}
          </Nav.Link>
        ))}
      </Nav>
      <div className="mt-auto border-top pt-3 px-2">
        <div className="d-flex justify-content-between small mb-1">
          <span className="text-body-secondary">Estabilidad temporal</span>
          <span className="fw-semibold">{estabilidad}%</span>
        </div>
        <ProgressBar now={estabilidad} variant={tonoEstabilidad(estabilidad)} style={{ height: 6 }} />
        <div className="small text-body-secondary mt-2">Presente anclado: <span className="fw-semibold">{catalogos.anioActual}</span></div>
        <div className="d-flex align-items-center gap-2 border-top mt-3 pt-3">
          <i className="bi bi-person-circle fs-4 text-body-secondary" />
          <div className="lh-sm flex-grow-1 text-truncate">
            <div className="fw-semibold small text-truncate">{usuario.nombre}</div>
            <Badge bg={ROLES[usuario.rol]?.tono} className="fw-normal">{ROLES[usuario.rol]?.label}</Badge>
          </div>
          <Button variant="outline-secondary" size="sm" title="Cerrar sesión" onClick={() => cerrarSesion()}>
            <i className="bi bi-box-arrow-right" />
          </Button>
        </div>
      </div>
    </aside>
  );
}
