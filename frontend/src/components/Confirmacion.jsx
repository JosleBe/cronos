import { Button, Modal } from 'react-bootstrap';

export default function Confirmacion({ datos, onClose }) {
  return (
    <Modal show={!!datos} onHide={() => onClose(false)} centered>
      <Modal.Header closeButton>
        <Modal.Title as="h5">{datos?.titulo || 'Confirmar'}</Modal.Title>
      </Modal.Header>
      <Modal.Body>{datos?.mensaje}</Modal.Body>
      <Modal.Footer>
        <Button variant="outline-secondary" onClick={() => onClose(false)}>Cancelar</Button>
        <Button variant="danger" onClick={() => onClose(true)}>{datos?.boton || 'Confirmar'}</Button>
      </Modal.Footer>
    </Modal>
  );
}
