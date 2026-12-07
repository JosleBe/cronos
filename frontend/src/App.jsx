import { Route, Routes } from 'react-router-dom';
import Sidebar from './components/Sidebar';
import AppProvider from './context/AppProvider';
import { useSesion } from './context/sesion-context';
import Bitacora from './pages/Bitacora';
import Login from './pages/Login';
import Panel from './pages/Panel';
import RecursoRoute from './pages/RecursoPage';

export default function App() {
  const { usuario } = useSesion();
  if (!usuario) return <Login />;

  // La clave reinicia el estado global si cambia el usuario de la sesión
  return (
    <AppProvider key={usuario.username}>
      <div className="d-flex min-vh-100 layout">
        <Sidebar />
        <main className="flex-grow-1 p-4 overflow-auto">
          <Routes>
            <Route path="/" element={<Panel />} />
            <Route path="/bitacora" element={<Bitacora />} />
            <Route path="/:recurso" element={<RecursoRoute />} />
          </Routes>
        </main>
      </div>
    </AppProvider>
  );
}
