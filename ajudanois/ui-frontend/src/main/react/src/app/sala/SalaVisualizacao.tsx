import { Alert, Card } from 'react-bootstrap';
import { useParams } from 'react-router';
import { AbasSala } from './AbasSala';

/**
 * Página da sala. Por enquanto mostra só as abas, que levam às páginas de cada funcionalidade da
 * sala; os dados da sala (nome, matéria, professores e monitores) entram com a F04.
 */
export function SalaVisualizacao() {
  const { id = '' } = useParams();

  return (
    <div>
      <AbasSala sala={id} />
      <h1 className="h3 mb-1">Sala</h1>
      <p className="text-secondary mb-4">F04 · Gerenciamento de salas</p>
      <Card className="shadow-sm" style={{ maxWidth: '44rem' }}>
        <Card.Body>
          <Alert variant="warning" className="mb-3">
            Página em construção. Nome, matéria, professores e monitores da sala entram na fase 1.
          </Alert>
          <p className="mb-0">
            Use as abas acima para ir às páginas da sala: mural, atividades, presença, chat,
            relatórios, avaliações e pessoas.
          </p>
        </Card.Body>
      </Card>
    </div>
  );
}
