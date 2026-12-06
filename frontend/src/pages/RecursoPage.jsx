import { useEffect, useState } from 'react';
import { Button, ButtonGroup, Card, Form, InputGroup, Table } from 'react-bootstrap';
import { Navigate, useParams } from 'react-router-dom';
import { api } from '../api/cliente';
import AccionesRegistro from '../components/AccionesRegistro';
import Encabezado from '../components/Encabezado';
import Valor from '../components/Valor';
import { RECURSOS } from '../config/recursos';
import { useApp } from '../context/app-context';

/** Ruta /:recurso. La clave reinicia el estado al cambiar de recurso. */
export default function RecursoRoute() {
  const { recurso } = useParams();
  if (!RECURSOS[recurso]) return <Navigate to="/" replace />;
  return <RecursoPage key={recurso} recurso={recurso} />;
}

function RecursoPage({ recurso }) {
  const { version, abrirDetalle, abrirFormulario, eliminar, notificar } = useApp();
  const config = RECURSOS[recurso];
  const [filas, setFilas] = useState(null);
  const [busqueda, setBusqueda] = useState('');

  useEffect(() => {
    api(recurso).then(setFilas).catch(() => notificar('No se pudo cargar la información.', 'danger'));
  }, [recurso, version, notificar]);

  const q = busqueda.trim().toLowerCase();
  const visibles = (filas || []).filter((f) => !q || config.campos.some((c) => {
    const v = c.type === 'ref' ? f[c.etiqueta] : f[c.name];
    return String(v ?? '').toLowerCase().includes(q);
  }));

  return (
    <>
      <Encabezado titulo={config.label} icono={config.icon} descripcion={config.descripcion}>
        <InputGroup>
          <InputGroup.Text><i className="bi bi-search" /></InputGroup.Text>
          <Form.Control type="search" placeholder="Buscar" value={busqueda} onChange={(e) => setBusqueda(e.target.value)} />
        </InputGroup>
        <Button className="text-nowrap" onClick={() => abrirFormulario(recurso)}>
          <i className="bi bi-plus-lg" /> {config.singular}
        </Button>
      </Encabezado>

      <Card>
        {!filas ? (
          <Card.Body className="text-center py-5"><div className="spinner-border text-primary" role="status" /></Card.Body>
        ) : visibles.length === 0 ? (
          <Card.Body className="text-center text-body-secondary py-5">
            {q ? 'Sin resultados para la búsqueda.' : `No hay registros en ${config.label.toLowerCase()}.`}
          </Card.Body>
        ) : (
          <>
            <Table hover responsive className="align-middle mb-0 tabla-clickable">
              <thead className="table-light">
                <tr>
                  <th>#</th>
                  {config.campos.map((c) => <th key={c.name} className="text-nowrap">{c.label}</th>)}
                  <th className="text-end">Acciones</th>
                </tr>
              </thead>
              <tbody>
                {visibles.map((f) => (
                  <tr key={f.id} onClick={() => abrirDetalle(recurso, f.id)}>
                    <td className="text-body-secondary">{f.id}</td>
                    {config.campos.map((c) => <td key={c.name}><Valor campo={c} registro={f} /></td>)}
                    <td className="text-end text-nowrap">
                      <AccionesRegistro recurso={recurso} registro={f} />
                      <ButtonGroup size="sm" className="ms-1">
                        <Button variant="outline-secondary" title="Editar" onClick={(e) => { e.stopPropagation(); abrirFormulario(recurso, f); }}>
                          <i className="bi bi-pencil" />
                        </Button>
                        <Button variant="outline-danger" title="Eliminar" onClick={(e) => { e.stopPropagation(); eliminar(recurso, f); }}>
                          <i className="bi bi-trash" />
                        </Button>
                      </ButtonGroup>
                    </td>
                  </tr>
                ))}
              </tbody>
            </Table>
            <Card.Footer className="bg-body small text-body-secondary">{visibles.length} de {filas.length} registros</Card.Footer>
          </>
        )}
      </Card>
    </>
  );
}
