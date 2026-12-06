import { Toast, ToastContainer } from 'react-bootstrap';

export default function Notificaciones({ toasts, onClose }) {
  return (
    <ToastContainer position="bottom-end" className="p-3 position-fixed">
      {toasts.map((t) => (
        <Toast key={t.id} bg={t.tipo} autohide delay={4500} onClose={() => onClose(t.id)}>
          <div className="d-flex">
            <Toast.Body className={t.tipo === 'warning' ? '' : 'text-white'}>{t.mensaje}</Toast.Body>
            <button
              type="button"
              className={`btn-close me-2 m-auto ${t.tipo === 'warning' ? '' : 'btn-close-white'}`}
              aria-label="Cerrar"
              onClick={() => onClose(t.id)}
            />
          </div>
        </Toast>
      ))}
    </ToastContainer>
  );
}
