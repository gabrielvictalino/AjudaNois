import { Card } from 'react-bootstrap';
import { Link } from 'react-router';
import { EtiquetaTipoSistema } from '../tipo-postagem/EtiquetaTipoSistema';
import { useTipoSistema } from '../tipo-postagem/useTipoSistema';
import { BadgeSituacaoEntrega } from './BadgeSituacaoEntrega';
import {
  caminhoAtividade,
  caminhoAtividades,
  caminhoEntregar,
  descreverAtraso,
  formatarMomento,
  formatarNumero,
  type AtividadesDaSala,
  type ResumoAtividade,
} from './api';
import { ComentariosNoCartao, referenciaComentarios } from '../conversa/ComentariosNoCartao';

interface Props {
  sala: string;
  dados: AtividadesDaSala;
  atividade: ResumoAtividade;
}

/**
 * Atividade no mural da sala (F05, RN014), com a etiqueta do tipo "Atividade" (F01), o
 * prazo, as questões, o total de pontos e a regra de atraso. O aluno vê a própria situação e o
 * botão de responder; quem gerencia, quantos já entregaram.
 */
export function CartaoAtividade({ sala, dados, atividade }: Props) {
  const tipo = useTipoSistema('ATIVIDADE', 'Atividade');
  return (
    <Card className="shadow-sm mb-3" style={{ borderLeft: `4px solid ${tipo.cor}` }}>
      <Card.Body>
        <div className="d-flex flex-wrap align-items-center gap-2 mb-1">
          <EtiquetaTipoSistema sistema="ATIVIDADE" nomePadrao="Atividade" />
          {atividade.minhaSituacao && (
            <BadgeSituacaoEntrega
              situacao={atividade.minhaSituacao}
              atrasada={atividade.minhaEntrega?.atrasada ?? false}
            />
          )}
        </div>
        <Link to={caminhoAtividade(atividade.identificador)} className="h5 d-block mb-1">
          {atividade.titulo}
        </Link>
        <p className="small text-secondary mb-2">
          Prazo {formatarMomento(atividade.prazo)} · {atividade.quantidadeQuestoes}{' '}
          {atividade.quantidadeQuestoes === 1 ? 'questão' : 'questões'} ·{' '}
          {formatarNumero(atividade.totalPontos)} pontos · {descreverAtraso(atividade.atraso)}
        </p>
        <div className="d-flex flex-wrap align-items-center gap-2">
          {dados.gerencia ? (
            <span className="small">
              {atividade.entregas} de {dados.alunos} entregaram
              {atividade.aguardandoCorrecao > 0 &&
                ` · ${atividade.aguardandoCorrecao} aguardando correção`}
            </span>
          ) : (
            atividade.minhaSituacao === 'PENDENTE' &&
            atividade.recebeEntregas && (
              <Link
                to={caminhoEntregar(atividade.identificador)}
                className="btn btn-primary btn-sm"
              >
                Responder
              </Link>
            )
          )}
          <Link to={caminhoAtividades(sala)} className="ms-auto small">
            Todas as atividades
          </Link>
        </div>
      </Card.Body>
      <ComentariosNoCartao
        sala={sala}
        postagem={referenciaComentarios.atividade(atividade.identificador)}
      />
    </Card>
  );
}
