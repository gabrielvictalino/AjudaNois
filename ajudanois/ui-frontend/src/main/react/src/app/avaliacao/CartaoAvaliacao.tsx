import { Card } from 'react-bootstrap';
import { formatarDataHora, type AvaliacaoLida } from './api';
import { Estrelas } from './Estrelas';

interface Props {
  avaliacao: AvaliacaoLida;
  /** Mostra a sala, na lista de todas as salas. */
  comSala?: boolean;
}

/** Uma avaliação como o professor e a coordenação a veem: sem o autor (RN008). */
export function CartaoAvaliacao({ avaliacao, comSala = false }: Props) {
  const excluida = avaliacao.situacao === 'EXCLUIDA';
  return (
    <Card className={`shadow-sm mb-3 ${excluida ? 'bg-light' : ''}`}>
      <Card.Body>
        <div className="d-flex flex-wrap justify-content-between gap-2 mb-2">
          <div>
            <strong>{avaliacao.autor}</strong>
            <span className="text-secondary">
              {' '}
              sobre o monitor {avaliacao.monitor.nome}
              {comSala && ` · ${avaliacao.salaNome}`}
            </span>
          </div>
          <small className="text-secondary">{formatarDataHora(avaliacao.enviadaEm)}</small>
        </div>
        {excluida ? (
          <p className="text-secondary fst-italic mb-0">
            Avaliação excluída pelo aluno em {formatarDataHora(avaliacao.alteradaEm)}.
          </p>
        ) : (
          <>
            {avaliacao.estrelas !== null && (
              <div className="mb-1">
                <Estrelas quantidade={avaliacao.estrelas} />
              </div>
            )}
            <p className="mb-0" style={{ whiteSpace: 'pre-wrap' }}>
              {avaliacao.texto}
            </p>
            {avaliacao.situacao === 'EDITADA' && (
              <small className="text-secondary">
                Avaliação editada em {formatarDataHora(avaliacao.alteradaEm)}
              </small>
            )}
          </>
        )}
      </Card.Body>
    </Card>
  );
}
