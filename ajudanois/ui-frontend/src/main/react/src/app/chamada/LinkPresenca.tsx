import { Button, Card, Form, InputGroup } from 'react-bootstrap';
import { useNotificacoes } from '../../d5';
import { linkPresenca } from './api';

/** Link de presença para copiar e enviar aos alunos (RN003). */
export function LinkPresenca({ codigo }: { codigo: string }) {
  const { publicar } = useNotificacoes();
  const link = linkPresenca(codigo);
  const copiar = async () => {
    try {
      await navigator.clipboard.writeText(link);
      publicar('sucesso', 'Link de presença copiado.');
    } catch {
      publicar('erro', 'Não foi possível copiar. Selecione o link e copie à mão.');
    }
  };
  return (
    <Card className="shadow-sm">
      <Card.Header className="bg-white fw-semibold">Link de presença</Card.Header>
      <Card.Body>
        <p className="small text-secondary">
          Envie o link aos alunos no chat da sala, num comunicado ou na chamada de vídeo. Cada aluno
          abre o link na própria conta e clica em “Estou presente”.
        </p>
        <InputGroup>
          <Form.Control readOnly value={link} aria-label="Link de presença" />
          <Button variant="outline-primary" onClick={copiar}>
            Copiar
          </Button>
        </InputGroup>
        <p className="small mb-0 mt-2">
          Código: <strong>{codigo}</strong>
        </p>
      </Card.Body>
    </Card>
  );
}
