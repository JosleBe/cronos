import { ProgressBar } from 'react-bootstrap';

/** Barra compacta para integridad (0-100) o severidad (1-10). */
export default function Barra({ valor, tipo = 'integridad' }) {
  const esSeveridad = tipo === 'severidad';
  const porcentaje = esSeveridad ? valor * 10 : valor;
  const variante = esSeveridad
    ? (valor >= 7 ? 'danger' : valor >= 4 ? 'warning' : 'success')
    : (valor >= 60 ? 'success' : valor >= 35 ? 'warning' : 'danger');
  return (
    <div className="d-flex align-items-center gap-2 text-nowrap">
      <ProgressBar now={porcentaje} variant={variante} className="barra-compacta" />
      <small className="text-body-secondary">{esSeveridad ? `${valor}/10` : `${valor}%`}</small>
    </div>
  );
}
