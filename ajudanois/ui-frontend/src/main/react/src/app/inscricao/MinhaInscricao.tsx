import { useMutation, useQueryClient, useSuspenseQuery } from '@tanstack/react-query';
import { Alert, Button, Card, Col, Row } from 'react-bootstrap';
import { Link, useParams, type LoaderFunctionArgs } from 'react-router';
import { clienteConsultas, mensagemErro, useNotificacoes } from '../../d5';
import { BadgeSituacao } from '../processo-seletivo/BadgeSituacao';
import { caminhoProcesso, chaveProcessos, formatarDataHora } from '../processo-seletivo/api';
import { cancelarInscricao, caminhoArquivo, chaveInscricoes, consultaInscricao } from './api';
import { BadgeSituacaoAluno } from './BadgeSituacaoAluno';
import { Voltar } from './Voltar';

export const loader = ({ params }: LoaderFunctionArgs) =>
  clienteConsultas.ensureQueryData(consultaInscricao(params['id']!));

/**
 * Minha inscrição (F03, RN013 e RN014): situação, respostas enviadas, salas em que o aprovado foi
 * alocado e o cancelamento, enquanto ainda não houve resultado.
 */
export function MinhaInscricao() {
  const { id = '' } = useParams();
  const { data: inscricao } = useSuspenseQuery(consultaInscricao(id));
  const consultas = useQueryClient();
  const { publicar } = useNotificacoes();
  const cancelar = useMutation({
    mutationFn: () => cancelarInscricao(id),
    onSuccess: async () => {
      await consultas.invalidateQueries({ queryKey: chaveInscricoes });
      await consultas.invalidateQueries({ queryKey: chaveProcessos });
      publicar('sucesso', 'Inscrição cancelada.');
    },
    onError: (erro) => publicar('erro', mensagemErro(erro)),
  });

  return (
    <div>
      <Voltar />
      <div className="d-flex flex-wrap justify-content-between align-items-start gap-3 mb-4">
        <div>
          <h1 className="h3 mb-1">Minha inscrição</h1>
          <div className="d-flex gap-2 align-items-center text-secondary">
            <BadgeSituacaoAluno situacao={inscricao.situacao} />
            <span>
              <Link to={caminhoProcesso(inscricao.processo)}>{inscricao.processoTitulo}</Link> ·{' '}
              {inscricao.materiaCodigo} - {inscricao.materiaNome} · {inscricao.semestre}
            </span>
          </div>
        </div>
        {inscricao.cancelavel && (
          <Button
            variant="outline-danger"
            disabled={cancelar.isPending}
            onClick={() => {
              if (window.confirm('Cancelar a sua inscrição neste processo?')) cancelar.mutate();
            }}
          >
            Cancelar inscrição
          </Button>
        )}
      </div>

      {inscricao.situacao === 'APROVADO' && (
        <Alert variant="success">
          Você foi aprovado e é monitor
          {inscricao.salas.length > 0 ? ` nas salas: ${inscricao.salas.join(', ')}.` : '.'}
        </Alert>
      )}
      {inscricao.situacao === 'REPROVADO' && (
        <Alert variant="secondary">
          Você não foi aprovado neste processo e está na lista de espera. Pode se inscrever em outro
          processo que esteja com inscrições abertas.
        </Alert>
      )}

      <Row className="g-3">
        <Col lg={8}>
          <Card className="shadow-sm">
            <Card.Header className="bg-white fw-semibold">
              Respostas (formulário versão {inscricao.versaoFormulario})
            </Card.Header>
            <Card.Body>
              {inscricao.respostas.map((resposta) => (
                <div key={resposta.numero} className="mb-3">
                  <div className="fw-semibold">
                    {resposta.numero}. {resposta.enunciado}
                  </div>
                  {resposta.valores.length === 0 && (
                    <span className="text-secondary">Sem resposta</span>
                  )}
                  {resposta.valores.length > 0 && resposta.tipo === 'ENVIO_ARQUIVO' && (
                    <a href={caminhoArquivo(inscricao.identificador, resposta.numero)} target="_blank" rel="noreferrer">
                      {resposta.valores[0]}
                    </a>
                  )}
                  {resposta.valores.length > 0 && resposta.tipo !== 'ENVIO_ARQUIVO' && (
                    <div style={{ whiteSpace: 'pre-wrap' }}>{resposta.valores.join(', ')}</div>
                  )}
                </div>
              ))}
            </Card.Body>
          </Card>
        </Col>
        <Col lg={4}>
          <Card className="shadow-sm">
            <Card.Header className="bg-white fw-semibold">Acompanhamento</Card.Header>
            <Card.Body>
              <dl className="mb-0">
                <dt>Inscrição feita em</dt>
                <dd>{formatarDataHora(inscricao.inscritaEm)}</dd>
                <dt>Processo</dt>
                <dd>
                  <BadgeSituacao situacao={inscricao.processoSituacao} />
                </dd>
                <dt>Salas</dt>
                <dd className="mb-0">
                  {inscricao.salas.length > 0 ? inscricao.salas.join(', ') : '—'}
                </dd>
              </dl>
            </Card.Body>
          </Card>
        </Col>
      </Row>
    </div>
  );
}
