import { useSuspenseQuery } from '@tanstack/react-query';
import { Card } from 'react-bootstrap';
import { Link } from 'react-router';
import {
  caminhoAcompanhamento,
  caminhoPostar,
  caminhoResposta,
  consultaAvaliacaoNoMural,
  formatarData,
} from './api';
import { BadgeSituacaoPostada } from './BadgeSituacaoPostada';

/**
 * Cartão da avaliação postada (F13) no mural da sala (F06). O aluno responde por "Avaliar
 * monitor"; o professor e a coordenação acompanham as respostas ou postam a avaliação da sala.
 */
export function AvaliacaoNoMural({ sala, aluno }: { sala: string; aluno: boolean }) {
  const { data: avaliacao } = useSuspenseQuery(consultaAvaliacaoNoMural(sala, aluno));
  if (!avaliacao) {
    return null;
  }
  if (!avaliacao.identificador) {
    return (
      <Card className="shadow-sm mb-3 border-start border-4 border-warning">
        <Card.Body className="d-flex flex-wrap align-items-center justify-content-between gap-2">
          <span>A sala ainda não tem a avaliação dos monitores.</span>
          <Link to={caminhoPostar(sala)} className="btn btn-outline-primary btn-sm">
            Postar avaliação
          </Link>
        </Card.Body>
      </Card>
    );
  }
  const id = avaliacao.identificador;
  return (
    <Card className="shadow-sm mb-3 border-start border-4 border-warning">
      <Card.Body className="d-flex flex-wrap align-items-center justify-content-between gap-2">
        <div>
          <div className="fw-semibold">
            {avaliacao.titulo} <BadgeSituacaoPostada situacao={avaliacao.situacao} />
          </div>
          <div className="small text-secondary">
            Avaliação dos monitores · prazo {formatarData(avaliacao.prazo)}
            {avaliacao.respostas && ` · ${avaliacao.respostas}`}
          </div>
        </div>
        {aluno && avaliacao.respondida && <Link to={caminhoResposta(id)}>✓ Resposta enviada</Link>}
        {aluno && !avaliacao.respondida && avaliacao.situacao === 'ABERTA' && (
          <Link to={caminhoResposta(id)} className="btn btn-primary btn-sm">
            Avaliar monitor
          </Link>
        )}
        {!aluno && (
          <Link to={caminhoAcompanhamento(id)} className="btn btn-outline-primary btn-sm">
            Acompanhar
          </Link>
        )}
      </Card.Body>
    </Card>
  );
}
