import { useSuspenseQuery } from '@tanstack/react-query';
import { Button, Card, Col, ListGroup, Row } from 'react-bootstrap';
import { Link, useParams, type LoaderFunctionArgs } from 'react-router';
import { clienteConsultas, useAutenticacao } from '../../d5';
import {
  AGREGADO as AGREGADO_INSCRICAO,
  CAMINHO_PROCESSOS_ABERTOS,
  caminhoFormularioInscricao,
  caminhoMinhaInscricao,
  type AutorizacoesInscricao,
} from '../inscricao/api';
import {
  TIPOS_PERGUNTA,
  caminhoAlteracao,
  caminhoExclusao,
  caminhoFormulario,
  caminhoInscricoes,
  cancelarProcesso,
  consultaProcesso,
  finalizarInscricoes,
  finalizarProcesso,
  formatarData,
} from './api';
import { agoraLocal } from '../postagem/api';
import { BadgeSituacao } from './BadgeSituacao';
import { useAcao } from './useAcao';
import { Voltar } from './Voltar';

export const loader = ({ params }: LoaderFunctionArgs) =>
  clienteConsultas.ensureQueryData(consultaProcesso(params['id']!));

/**
 * Detalhes do processo, com as ações que a situação dele permite. Quem gerencia o processo vê os
 * candidatos e as ações da F02; o aluno vê o "Inscrever-se" e a própria inscrição (F03).
 */
export function ProcessoVisualizacao() {
  const { id = '' } = useParams();
  const { data: processo } = useSuspenseQuery(consultaProcesso(id));
  const cancelar = useAcao(
    () => cancelarProcesso(id),
    'Processo seletivo cancelado. Os candidatos foram avisados.',
  );
  const fecharInscricoes = useAcao(
    () => finalizarInscricoes(id),
    'Inscrições finalizadas. O processo passou para a avaliação dos candidatos.',
  );
  const finalizar = useAcao(
    () => finalizarProcesso(id),
    'Processo seletivo finalizado. Os candidatos receberam o resultado.',
  );
  const { autorizacoesDe } = useAutenticacao();
  const inscricao = autorizacoesDe<AutorizacoesInscricao>(AGREGADO_INSCRICAO);
  const { autorizacoes, situacao, minhaInscricao } = processo;
  const encerrado = situacao === 'FINALIZADO' || situacao === 'CANCELADO';
  const gerencia = autorizacoes.avaliar;
  // F02, RN003: as inscrições só são finalizadas a partir da data de início.
  const jaComecou = processo.inicio <= agoraLocal().slice(0, 10);
  const podeSeInscrever =
    Boolean(inscricao?.inscrever) &&
    situacao === 'INSCRICOES_ABERTAS' &&
    processo.versaoFormulario > 0 &&
    (!minhaInscricao || minhaInscricao.situacao === 'CANCELADO');

  const confirmar = (pergunta: string, acao: () => void) => {
    if (window.confirm(pergunta)) acao();
  };

  return (
    <div>
      {gerencia ? (
        <Voltar />
      ) : (
        <Voltar para={CAMINHO_PROCESSOS_ABERTOS} rotulo="Processos abertos" />
      )}
      <div className="d-flex flex-wrap justify-content-between align-items-start gap-3 mb-4">
        <div>
          <h1 className="h3 mb-1">{processo.titulo}</h1>
          <div className="d-flex gap-2 align-items-center text-secondary">
            <BadgeSituacao situacao={situacao} />
            <span>
              {processo.materiaCodigo} - {processo.materiaNome} · {processo.semestre}
            </span>
          </div>
        </div>
        <div className="d-flex flex-wrap gap-2">
          {gerencia && (
            <Link to={caminhoInscricoes(id)} className="btn btn-primary">
              Candidatos ({processo.candidatos})
            </Link>
          )}
          {minhaInscricao && (
            <Link
              to={caminhoMinhaInscricao(minhaInscricao.identificador)}
              className="btn btn-outline-primary"
            >
              Ver minha inscrição
            </Link>
          )}
          {podeSeInscrever && (
            <Link to={caminhoFormularioInscricao(id)} className="btn btn-primary">
              {minhaInscricao ? 'Inscrever-se de novo' : 'Inscrever-se'}
            </Link>
          )}
          {autorizacoes.montarFormulario && (
            <Link to={caminhoFormulario(id)} className="btn btn-outline-primary">
              Formulário de inscrição
            </Link>
          )}
          {autorizacoes.alterar && !encerrado && (
            <Link to={caminhoAlteracao(id)} className="btn btn-outline-primary">
              Editar
            </Link>
          )}
          {autorizacoes.finalizar && situacao === 'INSCRICOES_ABERTAS' && jaComecou && (
            <Button
              variant="outline-success"
              disabled={fecharInscricoes.isPending}
              onClick={() =>
                confirmar('Finalizar as inscrições agora? Ninguém mais poderá se inscrever.', () =>
                  fecharInscricoes.mutate(undefined),
                )
              }
            >
              Finalizar inscrições
            </Button>
          )}
          {autorizacoes.finalizar && situacao === 'EM_AVALIACAO' && (
            <Button
              variant="success"
              disabled={finalizar.isPending}
              onClick={() =>
                confirmar('Finalizar o processo e enviar o resultado aos candidatos?', () =>
                  finalizar.mutate(undefined),
                )
              }
            >
              Finalizar
            </Button>
          )}
          {autorizacoes.cancelar && !encerrado && (
            <Button
              variant="outline-warning"
              disabled={cancelar.isPending}
              onClick={() =>
                confirmar('Cancelar o processo? Os candidatos serão avisados por e-mail.', () =>
                  cancelar.mutate(undefined),
                )
              }
            >
              Cancelar processo
            </Button>
          )}
          {autorizacoes.excluir && situacao !== 'FINALIZADO' && (
            <Link to={caminhoExclusao(id)} className="btn btn-outline-danger">
              Excluir
            </Link>
          )}
        </div>
      </div>

      <Row className="g-3">
        <Col lg={7}>
          <Card className="shadow-sm h-100">
            <Card.Header className="bg-white fw-semibold">Dados do processo</Card.Header>
            <Card.Body>
              <dl className="row mb-0">
                <dt className="col-sm-4">Inscrições</dt>
                <dd className="col-sm-8">
                  {formatarData(processo.inicio)} a {formatarData(processo.fim)}
                </dd>
                <dt className="col-sm-4">Vagas</dt>
                <dd className="col-sm-8">
                  {processo.vagas}
                  {gerencia &&
                    ` (${processo.vagasPreenchidas} preenchidas, ${processo.aguardando} candidatos aguardando avaliação)`}
                </dd>
                <dt className="col-sm-4">Nota mínima</dt>
                <dd className="col-sm-8">{processo.notaMinima ?? '—'}</dd>
                <dt className="col-sm-4">Responsável</dt>
                <dd className="col-sm-8">{processo.responsavel.nome}</dd>
                <dt className="col-sm-4">Descrição</dt>
                <dd className="col-sm-8">{processo.descricao ?? '—'}</dd>
              </dl>
            </Card.Body>
          </Card>
        </Col>
        <Col lg={5}>
          <Card className="shadow-sm h-100">
            <Card.Header className="bg-white fw-semibold">Salas do Classroom</Card.Header>
            <ListGroup variant="flush">
              {processo.salas.map((sala) => (
                <ListGroup.Item key={sala.identificador} className="d-flex justify-content-between">
                  <span>
                    {sala.nome}
                    {!sala.ativa && <span className="text-secondary"> (inativa)</span>}
                  </span>
                  <span className="text-secondary">
                    {sala.monitores}/{sala.maximoMonitores} monitores
                  </span>
                </ListGroup.Item>
              ))}
            </ListGroup>
          </Card>
        </Col>
        <Col xs={12}>
          <Card className="shadow-sm">
            <Card.Header className="bg-white fw-semibold">
              Formulário de inscrição{' '}
              {processo.versaoFormulario > 0 && `(versão ${processo.versaoFormulario})`}
            </Card.Header>
            <Card.Body>
              {processo.perguntas.length === 0 && (
                <p className="text-secondary mb-0">
                  {gerencia
                    ? 'O formulário ainda não foi montado. Sem ele, os alunos não conseguem se inscrever.'
                    : 'O formulário de inscrição ainda não foi montado pelo professor.'}
                </p>
              )}
              <ol className="mb-0">
                {processo.perguntas.map((pergunta) => (
                  <li key={pergunta.numero}>
                    {pergunta.enunciado}{' '}
                    <span className="text-secondary small">
                      ({TIPOS_PERGUNTA.find((tipo) => tipo.valor === pergunta.tipo)?.rotulo}
                      {pergunta.obrigatoria ? ', obrigatória' : ''}
                      {pergunta.opcoes.length > 0 ? `: ${pergunta.opcoes.join(', ')}` : ''})
                    </span>
                  </li>
                ))}
              </ol>
            </Card.Body>
          </Card>
        </Col>
      </Row>
    </div>
  );
}
