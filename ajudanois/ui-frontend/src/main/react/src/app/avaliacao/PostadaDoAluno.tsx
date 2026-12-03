import { Card } from 'react-bootstrap';
import { Link } from 'react-router';
import { caminhoResposta, formatarData, type PostadaParaAluno } from './api';
import { BadgeSituacaoPostada } from './BadgeSituacaoPostada';

interface Props {
  postada: PostadaParaAluno | null;
  alunoDaSala: boolean;
}

/**
 * A avaliação postada pelo professor, como o aluno a vê (RN005). Fica aqui até o mural da F06
 * mostrar o cartão da postagem "Avaliação".
 */
export function PostadaDoAluno({ postada, alunoDaSala }: Props) {
  return (
    <Card className="shadow-sm">
      <Card.Header className="bg-white fw-semibold">Avaliação postada pelo professor</Card.Header>
      <Card.Body>
        {!postada && (
          <p className="text-secondary mb-0">O professor ainda não postou a avaliação desta sala.</p>
        )}
        {postada && (
          <>
            <h3 className="h6 mb-1">
              {postada.titulo} <BadgeSituacaoPostada situacao={postada.situacao} />
            </h3>
            <p className="small text-secondary mb-2">Prazo: {formatarData(postada.prazo)}</p>
            {postada.instrucoes && <p style={{ whiteSpace: 'pre-wrap' }}>{postada.instrucoes}</p>}
            {alunoDaSala && postada.respondida && (
              <p className="mb-2">
                ✓ Sua resposta foi enviada.{' '}
                <Link to={caminhoResposta(postada.identificador)}>Ver minha resposta</Link>
              </p>
            )}
            {alunoDaSala && !postada.respondida && postada.situacao === 'ABERTA' && (
              <Link to={caminhoResposta(postada.identificador)} className="btn btn-primary">
                Avaliar monitor
              </Link>
            )}
            {!postada.respondida && postada.situacao === 'ENCERRADA' && (
              <p className="text-secondary mb-0">A avaliação está encerrada e não recebe mais respostas.</p>
            )}
          </>
        )}
      </Card.Body>
    </Card>
  );
}
