import { Route, Routes } from 'react-router-dom';
import Sidebar from './components/Sidebar';
import Bitacora from './pages/Bitacora';
import Panel from './pages/Panel';
import RecursoRoute from './pages/RecursoPage';

export default function App() {
  return (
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
  );
}
