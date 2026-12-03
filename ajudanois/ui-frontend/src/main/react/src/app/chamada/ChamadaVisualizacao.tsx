import { useMutation, useQueryClient, useSuspenseQuery } from '@tanstack/react-query';
import { Badge, Button, Card, Col, Row } from 'react-bootstrap';
import { Link, useParams, type LoaderFunctionArgs } from 'react-router';
import { clienteConsultas, mensagemErro, useNotificacoes } from '../../d5';
import { BadgeSituacaoChamada } from './BadgeSituacaoChamada';
import { LinkPresenca } from './LinkPresenca';
import { ListaPresencas } from './ListaPresencas';
import {
  caminhoAlteracao,
  cancelarChamada,
  chaveChamadas,
  consultaChamada,
  encerrarChamada,
  formatarData,
  formatarMomento,
  ROTULOS_FORMA,
} from './api';
import { Voltar } from './Voltar';

export const loader = ({ params }: LoaderFunctionArgs) =>
  clienteConsultas.ensureQueryData(consultaChamada(params['id']!));

/** Página da chamada: dados, link de presença e a lista de presentes e ausentes (RN007, RN011). */
export function ChamadaVisualizacao() {
  const { id = '' } = useParams();
  const { data: chamada } = useSuspenseQuery(consultaChamada(id));
  const consultas = useQueryClient();
  const { publicar } = useNotificacoes();

  const acao = useMutation({
    mutationFn: ({ executar }: { executar: () => Promise<unknown>; sucesso: string }) => executar(),
    onSuccess: async (_r, { sucesso }) => {
      publicar('sucesso', sucesso);
      await consultas.invalidateQueries({ queryKey: chaveChamadas });
    },
    onError: (erro) => publicar('erro', mensagemErro(erro)),
  });

  const aberta = chamada.situacao === 'ABERTA';
  const cancelada = chamada.situacao === 'CANCELADA';
  const gerencia = chamada.autorizacoes.gerenciar;

  const encerrar = () => {
    if (window.confirm('Tem certeza que quer encerrar a chamada? Quem não tem presença fica ausente.')) {
      acao.mutate({ executar: () => encerrarChamada(id), sucesso: 'Chamada encerrada.' });
    }
  };
  const cancelar = () => {
    if (
      window.confirm(
        'Tem certeza que quer cancelar a chamada? Ela deixa de contar no percentual de presença.',
      )
    ) {
      acao.mutate({ executar: () => cancelarChamada(id), sucesso: 'Chamada cancelada.' });
    }
  };

  return (
    <div>
      <Voltar sala={chamada.sala} />
      <div className="d-flex flex-wrap justify-content-between align-items-start gap-3 mb-4">
        <div>
          <div className="d-flex flex-wrap align-items-center gap-2 mb-1">
            <h1 className="h3 mb-0">{chamada.titulo}</h1>
            <BadgeSituacaoChamada situacao={chamada.situacao} />
          </div>
          <p className="text-secondary mb-0">
            {chamada.nomeSala} · {formatarData(chamada.dia)}
          </p>
        </div>
        {gerencia && !cancelada && (
          <div className="d-flex flex-wrap gap-2">
            {chamada.autorizacoes.alterar && (
              <Link to={caminhoAlteracao(id)} className="btn btn-outline-primary">
                Editar título
              </Link>
            )}
            {aberta && (
              <Button variant="outline-secondary" disabled={acao.isPending} onClick={encerrar}>
                Encerrar chamada
              </Button>
            )}
            <Button variant="outline-danger" disabled={acao.isPending} onClick={cancelar}>
              Cancelar chamada
            </Button>
          </div>
        )}
      </div>

      <Row className="g-4">
        <Col lg={4}>
          <Card className="shadow-sm mb-4">
            <Card.Header className="bg-white fw-semibold">Dados da chamada</Card.Header>
            <Card.Body>
              <dl className="mb-0">
                <dt>Forma de registro</dt>
                <dd>{ROTULOS_FORMA[chamada.forma]}</dd>
                <dt>Aberta por</dt>
                <dd>
                  {chamada.abertaPor.nome} em {formatarMomento(chamada.abertaEm)}
                </dd>
                <dt>Encerramento</dt>
                <dd className="mb-0">
                  {chamada.encerradaEm
                    ? `Encerrada em ${formatarMomento(chamada.encerradaEm)}`
                    : cancelada
                      ? 'Cancelada'
                      : chamada.limiteHoras
                        ? `Tempo limite de ${chamada.limiteHoras} h (até ${formatarMomento(chamada.prazo)})`
                        : `Quando alguém encerrar (no máximo até ${formatarMomento(chamada.prazo)})`}
                </dd>
              </dl>
            </Card.Body>
          </Card>
          {chamada.codigo && aberta && <LinkPresenca codigo={chamada.codigo} />}
          {chamada.forma === 'MANUAL' && aberta && (
            <Card className="shadow-sm" body>
              Chamada manual: não há link. Marque a presença de cada aluno na lista.
            </Card>
          )}
        </Col>
        <Col lg={8}>
          <h2 className="h5 mb-3">
            Presenças{' '}
            <Badge bg="light" text="dark">
              {chamada.presentes} de {chamada.alunos.length}
            </Badge>
          </h2>
          <ListaPresencas chamada={chamada} />
        </Col>
      </Row>
    </div>
  );
}
