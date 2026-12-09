import { useState } from 'react';
import { Alert, Button, Card, Form, Spinner } from 'react-bootstrap';
import { mensajesError } from '../api/cliente';
import { useSesion } from '../context/sesion-context';

export default function Login() {
  const { iniciarSesion, aviso } = useSesion();
  const [username, setUsername] = useState('');
  const [password, setPassword] = useState('');
  const [error, setError] = useState(null);
  const [enviando, setEnviando] = useState(false);

  const enviar = async (e) => {
    e.preventDefault();
    setEnviando(true);
    setError(null);
    try {
      await iniciarSesion(username, password);
    } catch (err) {
      setError(mensajesError(err)[0]);
      setEnviando(false);
    }
  };

  return (
    <div className="min-vh-100 d-flex align-items-center justify-content-center bg-body-tertiary p-5">
      <Card className="shadow-sm login-card">
        <Card.Body className="p-4">
          <div className="text-center mb-4">
            <i className="bi bi-hourglass-split fs-1 text-primary" />
            <h1 className="h4 mt-2 mb-0">Cronos</h1>
            <small className="text-body-secondary">Agencia de Viajes en el Tiempo</small>
          </div>
          {aviso && !error && <Alert variant="warning" className="py-2 small">{aviso}</Alert>}
          {error && <Alert variant="danger" className="py-2 small">{error}</Alert>}
          <Form onSubmit={enviar}>
            <Form.Group className="mb-3" controlId="login-usuario">
              <Form.Label>Usuario</Form.Label>
              <Form.Control
                autoFocus autoComplete="username" required
                value={username} onChange={(e) => setUsername(e.target.value)}
              />
            </Form.Group>
            <Form.Group className="mb-4" controlId="login-password">
              <Form.Label>Contraseña</Form.Label>
              <Form.Control
                type="password" autoComplete="current-password" required
                value={password} onChange={(e) => setPassword(e.target.value)}
              />
            </Form.Group>
            <Button type="submit" className="w-100" disabled={enviando}>
              {enviando ? <><Spinner size="sm" /> Verificando…</> : <><i className="bi bi-box-arrow-in-right" /> Iniciar sesión</>}
            </Button>
          </Form>
        </Card.Body>
      </Card>
    </div>
  );
}
