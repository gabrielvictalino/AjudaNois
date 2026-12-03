import { Button, Modal } from 'react-bootstrap';

interface ConfirmacaoProps {
  aberta: boolean;
  titulo: string;
  mensagem: string;
  rotuloConfirmar: string;
  perigosa?: boolean;
  aoConfirmar: () => void;
  aoCancelar: () => void;
}

/** Confirmação curta "tem certeza?" antes de uma ação. */
export function Confirmacao({
  aberta,
  titulo,
  mensagem,
  rotuloConfirmar,
  perigosa = false,
  aoConfirmar,
  aoCancelar,
}: ConfirmacaoProps) {
  return (
    <Modal show={aberta} onHide={aoCancelar} centered>
      <Modal.Header closeButton>
        <Modal.Title className="h5">{titulo}</Modal.Title>
      </Modal.Header>
      <Modal.Body>{mensagem}</Modal.Body>
      <Modal.Footer>
        <Button variant="outline-secondary" onClick={aoCancelar}>
          Cancelar
        </Button>
        <Button variant={perigosa ? 'danger' : 'primary'} onClick={aoConfirmar}>
          {rotuloConfirmar}
        </Button>
      </Modal.Footer>
    </Modal>
  );
}
