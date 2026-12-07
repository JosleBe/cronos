import { Button, ButtonGroup } from 'react-bootstrap';
import { useApp } from '../context/app-context';
import { useSesion } from '../context/sesion-context';

const detener = (fn) => (e) => { e.stopPropagation(); fn(); };

/** Botones de acción de la simulación según el recurso y el estado del registro. */
export default function AccionesRegistro({ recurso, registro, size = 'sm' }) {
  const { ejecutar } = useApp();
  const { puede } = useSesion();
  const id = registro.id;

  if (!puede.operar) return null;

  if (recurso === 'expediciones') {
    if (registro.estado === 'Planeada') {
      return (
        <ButtonGroup size={size}>
          <Button variant="primary" onClick={detener(() => ejecutar('lanzar', id))}>
            <i className="bi bi-rocket-takeoff" /> Lanzar
          </Button>
          <Button variant="outline-secondary" onClick={detener(() => ejecutar('abortar', id))}>Cancelar</Button>
        </ButtonGroup>
      );
    }
    if (registro.estado === 'En curso') {
      return (
        <ButtonGroup size={size}>
          <Button variant="success" onClick={detener(() => ejecutar('regresar', id))}>
            <i className="bi bi-arrow-return-left" /> Regresar
          </Button>
          <Button variant="outline-danger" onClick={detener(() => ejecutar('abortar', id))}>Abortar</Button>
        </ButtonGroup>
      );
    }
  }
  if (recurso === 'paradojas' && !registro.resuelta) {
    return (
      <Button size={size} variant="primary" onClick={detener(() => ejecutar('resolver', id))}>
        <i className="bi bi-shield-check" /> Resolver
      </Button>
    );
  }
  if (recurso === 'maquinas') {
    if (registro.estado === 'Perdida en el tiempo') {
      return (
        <Button size={size} variant="warning" onClick={detener(() => ejecutar('reparar', id))}>
          <i className="bi bi-broadcast" /> Rescatar
        </Button>
      );
    }
    if (registro.integridad < 100 || registro.estado !== 'Operativa') {
      return (
        <Button size={size} variant="outline-primary" onClick={detener(() => ejecutar('reparar', id))}>
          <i className="bi bi-wrench" /> Reparar
        </Button>
      );
    }
  }
  return null;
}
