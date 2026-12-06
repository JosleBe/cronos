import { useEffect, useState } from 'react';
import { Button, ButtonGroup, Card } from 'react-bootstrap';
import { api } from '../api/cliente';
import Encabezado from '../components/Encabezado';
import Feed from '../components/Feed';
import { BITACORA } from '../config/recursos';
import { useApp } from '../context/app-context';

export default function Bitacora() {
  const { version } = useApp();
  const [eventos, setEventos] = useState([]);
  const [filtro, setFiltro] = useState('');

  useEffect(() => {
    api('bitacora?limit=300').then(setEventos);
  }, [version]);

  const tipos = [...new Set(eventos.map((e) => e.tipo))];
  const visibles = filtro ? eventos.filter((e) => e.tipo === filtro) : eventos;

  return (
    <>
      <Encabezado titulo="Bitácora" icono="bi-journal-text" descripcion="Registro de eventos del sistema. Solo lectura." />
      <ButtonGroup className="flex-wrap mb-3">
        <Button size="sm" variant={!filtro ? 'secondary' : 'outline-secondary'} onClick={() => setFiltro('')}>
          Todos ({eventos.length})
        </Button>
        {tipos.map((t) => (
          <Button key={t} size="sm" variant={filtro === t ? 'secondary' : 'outline-secondary'} onClick={() => setFiltro(t)}>
            <i className={`bi ${BITACORA[t]?.icon || 'bi-dot'}`} /> {BITACORA[t]?.label || t}
          </Button>
        ))}
      </ButtonGroup>
      <Card><Feed eventos={visibles} /></Card>
    </>
  );
}
