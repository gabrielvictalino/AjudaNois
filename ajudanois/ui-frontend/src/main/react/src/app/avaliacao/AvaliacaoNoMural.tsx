import { useSuspenseQuery } from '@tanstack/react-query';
import { Card } from 'react-bootstrap';
import { Link } from 'react-router';
import { EtiquetaTipoSistema } from '../tipo-postagem/EtiquetaTipoSistema';
import { useTipoSistema } from '../tipo-postagem/useTipoSistema';
import {
  caminhoAcompanhamento,
  caminhoPostar,
  caminhoResposta,
  consultaAvaliacaoNoMural,
  formatarData,
} from './api';
import { BadgeSituacaoPostada } from './BadgeSituacaoPostada';
import { ComentariosNoCartao, referenciaComentarios } from '../conversa/ComentariosNoCartao';

/**
 * Cartão da avaliação postada (F13) no mural da sala (F06), com a etiqueta e a cor do tipo
 * "Avaliação" (F01, RN005). O aluno responde por "Avaliar
 * monitor"; o professor e a coordenação acompanham as respostas, e só o professor da sala posta a avaliação.
 */
export function AvaliacaoNoMural({ sala, aluno }: { sala: string; aluno: boolean }) {
  const { data: avaliacao } = useSuspenseQuery(consultaAvaliacaoNoMural(sala, aluno));
  const tipo = useTipoSistema('AVALIACAO', 'Avaliação');
  const borda = { borderLeft: `4px solid ${tipo.cor}` };
  if (!avaliacao) {
    return null;
  }
  if (!avaliacao.identificador) {
    return (
      <Card className="shadow-sm mb-3" style={borda}>
        <Card.Body className="d-flex flex-wrap align-items-center justify-content-between gap-2">
          <div className="d-flex flex-wrap align-items-center gap-2">
            <EtiquetaTipoSistema sistema="AVALIACAO" nomePadrao="Avaliação" />
            <span>A sala ainda não tem a avaliação dos monitores.</span>
          </div>
          <Link to={caminhoPostar(sala)} className="btn btn-outline-primary btn-sm">
            Postar avaliação
          </Link>
        </Card.Body>
      </Card>
    );
  }
  const id = avaliacao.identificador;
  return (
    <Card className="shadow-sm mb-3" style={borda}>
      <Card.Body className="d-flex flex-wrap align-items-center justify-content-between gap-2">
        <div>
          <div className="d-flex flex-wrap align-items-center gap-2 mb-1">
            <EtiquetaTipoSistema sistema="AVALIACAO" nomePadrao="Avaliação" />
            <BadgeSituacaoPostada situacao={avaliacao.situacao} />
          </div>
          <div className="fw-semibold">{avaliacao.titulo}</div>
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
      <ComentariosNoCartao sala={sala} postagem={referenciaComentarios.avaliacao(id)} />
    </Card>
  );
}
