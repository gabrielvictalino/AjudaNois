import { useSuspenseQuery } from '@tanstack/react-query';
import { Badge, Card, Col, Form, Row, Table } from 'react-bootstrap';
import { Link, useParams, useSearchParams, type LoaderFunctionArgs } from 'react-router';
import { clienteConsultas } from '../../d5';
import { BadgeSituacaoEntrega } from './BadgeSituacaoEntrega';
import {
  caminhoAtividade,
  caminhoCorrecao,
  caminhoEntrega,
  consultaAcompanhamento,
  formatarMomento,
  formatarNota,
  formatarNumero,
  type SituacaoEntrega,
} from './api';
import { Voltar } from './Voltar';

export const loader = ({ params }: LoaderFunctionArgs) =>
  clienteConsultas.ensureQueryData(consultaAcompanhamento(params['id']!));

const FILTROS: { valor: SituacaoEntrega | ''; rotulo: string }[] = [
  { valor: '', rotulo: 'Todos os alunos' },
  { valor: 'PENDENTE', rotulo: 'Pendentes' },
  { valor: 'AGUARDANDO_CORRECAO', rotulo: 'Aguardando correção' },
  { valor: 'CORRIGIDA', rotulo: 'Corrigidas' },
  { valor: 'NAO_ENTREGUE', rotulo: 'Não entregues' },
];

/** Acompanhamento das entregas (RN010 e RN012), com o filtro por situação guardado na URL. */
export function AcompanhamentoAtividade() {
  const { id = '' } = useParams();
  const [parametros, setParametros] = useSearchParams();
  const situacao = (parametros.get('situacao') ?? '') as SituacaoEntrega | '';
  const { data } = useSuspenseQuery(consultaAcompanhamento(id));
  const alunos = situacao ? data.alunos.filter((linha) => linha.situacao === situacao) : data.alunos;

  const filtrar = (valor: string) => {
    const novos = new URLSearchParams(parametros);
    if (valor) {
      novos.set('situacao', valor);
    } else {
      novos.delete('situacao');
    }
    setParametros(novos);
  };

  return (
    <div>
      <Voltar para={caminhoAtividade(id)} rotulo="Atividade" />
      <h1 className="h3 mb-1">Entregas · {data.titulo}</h1>
      <p className="text-secondary">
        {data.nomeSala} · prazo {formatarMomento(data.prazo)} · {formatarNumero(data.totalPontos)} pontos
      </p>

      <Row className="g-3 mb-3">
        <Col sm={4}>
          <Card className="shadow-sm h-100">
            <Card.Body>
              <div className="text-secondary small">Entregues</div>
              <div className="fs-4 fw-semibold">
                {data.entregues} de {data.alunos.filter((linha) => linha.naSala).length}
              </div>
            </Card.Body>
          </Card>
        </Col>
        <Col sm={4}>
          <Card className="shadow-sm h-100">
            <Card.Body>
              <div className="text-secondary small">Corrigidas</div>
              <div className="fs-4 fw-semibold">{data.corrigidas}</div>
            </Card.Body>
          </Card>
        </Col>
        <Col sm={4}>
          <Card className="shadow-sm h-100">
            <Card.Body>
              <div className="text-secondary small">Média das notas</div>
              <div className="fs-4 fw-semibold">{formatarNota(data.media)}</div>
            </Card.Body>
          </Card>
        </Col>
      </Row>

      {data.acertos.length > 0 && (
        <Card className="shadow-sm mb-3">
          <Card.Body>
            <h2 className="h6">Acerto nas questões de marcar</h2>
            <ul className="mb-0">
              {data.acertos.map((acerto) => (
                <li key={acerto.numero}>
                  Questão {acerto.numero}:{' '}
                  {acerto.percentual === null
                    ? 'sem entregas'
                    : `${acerto.percentual}% (${acerto.acertos} de ${acerto.entregas})`}
                </li>
              ))}
            </ul>
          </Card.Body>
        </Card>
      )}

      <Card className="shadow-sm">
        <Card.Body className="py-2 border-bottom">
          <Form.Group controlId="filtro-situacao" className="d-flex align-items-center gap-2">
            <Form.Label className="mb-0 text-nowrap">Mostrar</Form.Label>
            <Form.Select
              value={situacao}
              onChange={(evento) => filtrar(evento.target.value)}
              style={{ maxWidth: '16rem' }}
            >
              {FILTROS.map((filtro) => (
                <option key={filtro.valor} value={filtro.valor}>
                  {filtro.rotulo}
                </option>
              ))}
            </Form.Select>
          </Form.Group>
        </Card.Body>
        {alunos.length === 0 ? (
          <Card.Body className="text-secondary">Nenhum aluno nesta situação.</Card.Body>
        ) : (
          <Table hover responsive className="align-middle mb-0">
            <thead className="table-light">
              <tr>
                <th>Aluno</th>
                <th>Situação</th>
                <th>Entregue em</th>
                <th>Nota</th>
                <th className="text-end">Ações</th>
              </tr>
            </thead>
            <tbody>
              {alunos.map((linha) => (
                <tr key={linha.aluno.email}>
                  <td>
                    {linha.aluno.nome}
                    {!linha.naSala && (
                      <Badge bg="light" text="dark" className="ms-2">
                        saiu da sala
                      </Badge>
                    )}
                  </td>
                  <td>
                    <BadgeSituacaoEntrega situacao={linha.situacao} atrasada={linha.atrasada} />
                  </td>
                  <td>{formatarMomento(linha.entregueEm)}</td>
                  <td>{linha.nota ? formatarNota(linha.nota.valor) : '—'}</td>
                  <td className="text-end">
                    {linha.entrega && (
                      <div className="d-inline-flex gap-2">
                        <Link to={caminhoEntrega(linha.entrega)} className="btn btn-sm btn-outline-secondary">
                          Ver entrega
                        </Link>
                        <Link to={caminhoCorrecao(linha.entrega)} className="btn btn-sm btn-outline-primary">
                          {linha.situacao === 'CORRIGIDA' ? 'Revisar correção' : 'Corrigir'}
                        </Link>
                      </div>
                    )}
                  </td>
                </tr>
              ))}
            </tbody>
          </Table>
        )}
      </Card>
    </div>
  );
}
