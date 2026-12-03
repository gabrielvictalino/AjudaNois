import { useSuspenseQuery } from '@tanstack/react-query';
import { Alert, Card } from 'react-bootstrap';
import { Link, useParams, type LoaderFunctionArgs } from 'react-router';
import { clienteConsultas } from '../../d5';
import { BadgeSituacaoEntrega } from './BadgeSituacaoEntrega';
import {
  caminhoAcompanhamento,
  caminhoAtividade,
  caminhoCorrecao,
  consultaEntrega,
  descreverAtraso,
  formatarMomento,
  formatarNota,
  formatarNumero,
} from './api';
import { RespostaEntregue } from './RespostaEntregue';
import { Voltar } from './Voltar';

export const loader = ({ params }: LoaderFunctionArgs) =>
  clienteConsultas.ensureQueryData(consultaEntrega(params['id']!));

/** A entrega, para o próprio aluno e para quem gerencia (RN007, RN013 e RN015). */
export function EntregaVisualizacao() {
  const { id = '' } = useParams();
  const { data: entrega } = useSuspenseQuery(consultaEntrega(id));
  const gerencia = entrega.autorizacoes.corrigir;
  const nota = entrega.nota;

  return (
    <div>
      <Voltar
        para={gerencia ? caminhoAcompanhamento(entrega.atividade) : caminhoAtividade(entrega.atividade)}
        rotulo={gerencia ? 'Entregas da atividade' : 'Atividade'}
      />
      <div className="d-flex flex-wrap justify-content-between align-items-start gap-3 mb-3">
        <div>
          <h1 className="h3 mb-1">{gerencia ? `Entrega de ${entrega.aluno.nome}` : 'Minha entrega'}</h1>
          <p className="text-secondary mb-0">
            <Link to={caminhoAtividade(entrega.atividade)}>{entrega.tituloAtividade}</Link> ·{' '}
            {entrega.nomeSala}
          </p>
        </div>
        {gerencia && (
          <Link to={caminhoCorrecao(id)} className="btn btn-primary">
            {entrega.situacao === 'CORRIGIDA' ? 'Revisar correção' : 'Corrigir'}
          </Link>
        )}
      </div>

      <Card className="shadow-sm mb-3">
        <Card.Body>
          <dl className="row mb-0">
            <dt className="col-sm-3">Situação</dt>
            <dd className="col-sm-9">
              <BadgeSituacaoEntrega situacao={entrega.situacao} atrasada={entrega.atrasada} />
            </dd>
            <dt className="col-sm-3">Entregue em</dt>
            <dd className="col-sm-9">
              {formatarMomento(entrega.entregueEm)} (prazo {formatarMomento(entrega.prazo)})
            </dd>
            {entrega.atrasada && (
              <>
                <dt className="col-sm-3">Regra de atraso</dt>
                <dd className="col-sm-9">{descreverAtraso(entrega.atraso)}</dd>
              </>
            )}
            <dt className="col-sm-3">Pontos</dt>
            <dd className="col-sm-9">
              {formatarNumero(entrega.pontosObtidos)} de {formatarNumero(entrega.totalPontos)}
            </dd>
            <dt className="col-sm-3">Nota</dt>
            <dd className="col-sm-9 mb-0">
              {nota ? (
                <>
                  <span className="fw-semibold">{formatarNota(nota.valor)}</span>
                  {Number(nota.desconto) > 0 && (
                    <span className="text-secondary">
                      {' '}
                      (calculada {formatarNota(nota.calculada)}, desconto de {formatarNota(nota.desconto)} por{' '}
                      {nota.diasAtraso} {nota.diasAtraso === 1 ? 'dia' : 'dias'} de atraso)
                    </span>
                  )}
                </>
              ) : (
                <span className="text-secondary">Aguardando correção</span>
              )}
            </dd>
          </dl>
        </Card.Body>
      </Card>

      {entrega.comentario && (
        <Alert variant="light" className="border">
          <div className="small text-secondary mb-1">
            Comentário da correção{entrega.corrigidaEm && ` · ${formatarMomento(entrega.corrigidaEm)}`}
          </div>
          <div style={{ whiteSpace: 'pre-wrap' }}>{entrega.comentario}</div>
        </Alert>
      )}

      <h2 className="h5">Respostas</h2>
      {entrega.respostas.map((resposta) => (
        <Card key={resposta.numero} className="shadow-sm mb-2">
          <Card.Body>
            <div className="d-flex justify-content-between gap-2 mb-2">
              <p className="fw-semibold mb-0" style={{ whiteSpace: 'pre-wrap' }}>
                {resposta.numero}. {resposta.enunciado}
              </p>
              <span className="text-nowrap text-secondary">
                {resposta.pontos === null ? '—' : formatarNumero(resposta.pontos)} /{' '}
                {formatarNumero(resposta.valor)} pts
              </span>
            </div>
            <RespostaEntregue entrega={id} resposta={resposta} />
          </Card.Body>
        </Card>
      ))}
    </div>
  );
}
