import { useApp } from '../context/app-context';
import { ROLES } from '../context/sesion-context';
import { fmtNumero, rango } from '../util/formato';
import Barra from './Barra';
import EstadoBadge from './EstadoBadge';

/** Representa el valor de un campo según su tipo (tabla o ficha). */
export default function Valor({ campo, registro, enTabla = true }) {
  const { catalogos, abrirDetalle } = useApp();
  const v = registro[campo.name];

  if (v === null || v === undefined || v === '') return <span className="text-body-secondary">—</span>;
  if (campo.format === 'rango') {
    return <>{rango(catalogos.rangos, v)} <small className="text-body-secondary">{v} XP</small></>;
  }
  if (campo.format === 'rol') return <EstadoBadge valor={ROLES[v]?.label ?? v} tono={ROLES[v]?.tono} />;
  if (campo.format === 'integridad') return <Barra valor={v} />;
  if (campo.format === 'severidad') return <Barra valor={v} tipo="severidad" />;

  switch (campo.type) {
    case 'bool':
      return v ? <EstadoBadge valor="Sí" tono="success" /> : <EstadoBadge valor="No" tono="secondary" />;
    case 'select':
      return <EstadoBadge valor={v} />;
    case 'ref':
      return (
        <a
          href="#"
          className="link-offset-1 link-underline link-underline-opacity-25 link-underline-opacity-100-hover"
          onClick={(e) => { e.preventDefault(); e.stopPropagation(); abrirDetalle(campo.ref, v); }}
        >
          {registro[campo.etiqueta] ?? `#${v}`}
        </a>
      );
    case 'number':
      return <span className="font-monospace">{fmtNumero(campo.name, v)}</span>;
    case 'textarea':
      return enTabla ? <span className="text-body-secondary texto-2-lineas">{v}</span> : <>{v}</>;
    default:
      return enTabla ? <span className="text-nowrap">{v}</span> : <>{v}</>;
  }
}
