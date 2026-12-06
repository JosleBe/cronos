import { tono as tonoDe } from '../util/formato';

export default function EstadoBadge({ valor, tono }) {
  const t = tono || tonoDe(valor);
  return (
    <span className={`badge rounded-pill bg-${t}-subtle text-${t}-emphasis border border-${t}-subtle`}>
      {valor}
    </span>
  );
}
