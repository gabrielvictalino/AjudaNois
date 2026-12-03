import { useSuspenseQuery } from '@tanstack/react-query';
import { Alert, Badge, Card, ListGroup } from 'react-bootstrap';
import { Link, useParams, type LoaderFunctionArgs } from 'react-router';
import { clienteConsultas } from '../../d5';
import { BadgeSituacaoEntrega } from './BadgeSituacaoEntrega';
import {
  caminhoAcompanhamento,
  caminhoAlteracao,
  caminhoAtividades,
  caminhoEntrega,
  caminhoEntregar,
  caminhoExclusao,
  consultaAtividade,
  deMarcar,
  descreverAtraso,
  formatarMomento,
  formatarNota,
  formatarNumero,
  ROTULOS_TIPO,
} from './api';
import { Voltar } from './Voltar';

export const loader = ({ params }: LoaderFunctionArgs) =>
  clienteConsultas.ensureQueryData(consultaAtividade(params['id']!));

/** Página da atividade (RN005 e RN013): o aluno não vê o gabarito. */
export function AtividadeVisualizacao() {
  const { id = '' } = useParams();
  const { data: atividade } = useSuspenseQuery(consultaAtividade(id));
  const gerencia = atividade.autorizacoes.gerenciar;
  const entrega = atividade.minhaEntrega;

  return (
    <div>
      <Voltar para={caminhoAtividades(atividade.sala)} rotulo="Atividades da sala" />
      <div className="d-flex flex-wrap justify-content-between align-items-start gap-3 mb-3">
        <div>
          <h1 className="h3 mb-1">{atividade.titulo}</h1>
          <p className="text-secondary mb-0">
            {atividade.nomeSala} · publicada por {atividade.autor.nome} em{' '}
            {formatarMomento(atividade.publicadaEm)}
            {atividade.editadaEm && ` · editada em ${formatarMomento(atividade.editadaEm)}`}
          </p>
        </div>
        <div className="d-flex flex-wrap gap-2">
          {gerencia && (
            <Link to={caminhoAcompanhamento(id)} className="btn btn-primary">
              Acompanhar entregas
            </Link>
          )}
          {atividade.autorizacoes.alterar && (
            <Link to={caminhoAlteracao(id)} className="btn btn-outline-secondary">
              Editar
            </Link>
          )}
          {atividade.autorizacoes.excluir && !atividade.possuiEntregas && (
            <Link to={caminhoExclusao(id)} className="btn btn-outline-danger">
              Excluir
            </Link>
          )}
        </div>
      </div>

      <Card className="shadow-sm mb-3">
        <Card.Body>
          <dl className="row mb-0">
            <dt className="col-sm-3">Prazo</dt>
            <dd className="col-sm-9">
              {formatarMomento(atividade.prazo)}
              {atividade.prazoTerminou && <Badge bg="secondary" className="ms-2">Prazo encerrado</Badge>}
            </dd>
            <dt className="col-sm-3">Total</dt>
            <dd className="col-sm-9">
              {formatarNumero(atividade.totalPontos)} pontos em {atividade.questoes.length}{' '}
              {atividade.questoes.length === 1 ? 'questão' : 'questões'}
              {atividade.correcaoAutomatica && ' · correção automática'}
            </dd>
            <dt className="col-sm-3">Atraso</dt>
            <dd className="col-sm-9 mb-0">{descreverAtraso(atividade.atraso)}</dd>
          </dl>
          {atividade.instrucoes && (
            <p className="mt-3 mb-0" style={{ whiteSpace: 'pre-wrap' }}>
              {atividade.instrucoes}
            </p>
          )}
        </Card.Body>
      </Card>

      {atividade.minhaSituacao && (
        <Alert variant={entrega ? 'light' : atividade.recebeEntregas ? 'info' : 'secondary'}>
          <div className="d-flex flex-wrap align-items-center gap-2">
            <span>Sua situação:</span>
            <BadgeSituacaoEntrega situacao={atividade.minhaSituacao} atrasada={entrega?.atrasada ?? false} />
            {entrega?.nota && <span className="fw-semibold">Nota {formatarNota(entrega.nota.valor)}</span>}
            {entrega ? (
              <Link to={caminhoEntrega(entrega.identificador)} className="ms-auto">
                Ver minha entrega
              </Link>
            ) : atividade.recebeEntregas ? (
              <Link to={caminhoEntregar(id)} className="btn btn-primary btn-sm ms-auto">
                Responder atividade
              </Link>
            ) : (
              <span className="ms-auto text-secondary">O prazo para entregar terminou.</span>
            )}
          </div>
          {!entrega && atividade.recebeEntregas && atividade.prazoTerminou && (
            <div className="small mt-1">A entrega agora será marcada como atrasada.</div>
          )}
        </Alert>
      )}

      <h2 className="h5">Questões</h2>
      {atividade.questoes.map((questao) => (
        <Card key={questao.numero} className="shadow-sm mb-2">
          <Card.Body>
            <div className="d-flex justify-content-between gap-2">
              <p className="fw-semibold mb-1" style={{ whiteSpace: 'pre-wrap' }}>
                {questao.numero}. {questao.enunciado}
              </p>
              <span className="text-nowrap text-secondary">{formatarNumero(questao.pontos)} pts</span>
            </div>
            <p className="small text-secondary mb-2">{ROTULOS_TIPO[questao.tipo]}</p>
            {deMarcar(questao.tipo) && (
              <ListGroup>
                {questao.opcoes.map((opcao, indice) => (
                  <ListGroup.Item
                    key={indice}
                    variant={gerencia && questao.gabarito.includes(indice) ? 'success' : undefined}
                  >
                    {opcao}
                    {gerencia && questao.gabarito.includes(indice) && (
                      <span className="small ms-2">(correta)</span>
                    )}
                  </ListGroup.Item>
                ))}
              </ListGroup>
            )}
          </Card.Body>
        </Card>
      ))}
    </div>
  );
}
