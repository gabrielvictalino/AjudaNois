import { Card, Table } from 'react-bootstrap';
import { Link } from 'react-router';
import { caminhoAcompanhamento, formatarData, formatarMedia, type PostadaResumo } from './api';
import { BadgeSituacaoPostada } from './BadgeSituacaoPostada';

interface Props {
  postada: PostadaResumo;
  comSala?: boolean;
  /** Mostra o botão para o acompanhamento; some na própria página de acompanhamento. */
  comLink?: boolean;
}

/** Resumo da avaliação postada pelo professor (RN007), com o link para o acompanhamento. */
export function CartaoPostada({ postada, comSala = false, comLink = true }: Props) {
  return (
    <Card className="shadow-sm mb-3">
      <Card.Body>
        <div className="d-flex flex-wrap justify-content-between align-items-start gap-2 mb-2">
          <div>
            <h3 className="h6 mb-1">
              {postada.titulo} <BadgeSituacaoPostada situacao={postada.situacao} />
            </h3>
            <small className="text-secondary">
              {comSala && `${postada.salaNome} · `}Prazo: {formatarData(postada.prazo)} ·{' '}
              {postada.respondentes} de {postada.alunosAtivos} alunos responderam
            </small>
          </div>
          {comLink && (
            <Link to={caminhoAcompanhamento(postada.identificador)} className="btn btn-sm btn-outline-primary">
              Acompanhar
            </Link>
          )}
        </div>
        {postada.medias.length > 0 && (
          <Table size="sm" className="mb-0 align-middle">
            <thead className="table-light">
              <tr>
                <th>Monitor</th>
                <th>Média das estrelas</th>
                <th>Respostas</th>
              </tr>
            </thead>
            <tbody>
              {postada.medias.map((media) => (
                <tr key={media.monitor.email}>
                  <td>{media.monitor.nome}</td>
                  <td>{formatarMedia(media.media)}</td>
                  <td>{media.respostas}</td>
                </tr>
              ))}
            </tbody>
          </Table>
        )}
      </Card.Body>
    </Card>
  );
}
