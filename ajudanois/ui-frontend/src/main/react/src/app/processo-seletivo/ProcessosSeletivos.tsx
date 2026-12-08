import { useSuspenseQuery } from '@tanstack/react-query';
import { Button, Card, Form, InputGroup, Nav, Table } from 'react-bootstrap';
import { useForm } from 'react-hook-form';
import { Link, useSearchParams, type LoaderFunctionArgs } from 'react-router';
import { clienteConsultas } from '../../d5';
import {
  CAMINHO_NOVO_PROCESSO,
  caminhoProcesso,
  consultaProcessos,
  formatarData,
  type SituacaoProcesso,
} from './api';
import { BadgeSituacao, SITUACOES_PROCESSO } from './BadgeSituacao';

const ABAS: { valor: SituacaoProcesso | ''; rotulo: string }[] = [
  { valor: '', rotulo: 'Todos' },
  ...(Object.keys(SITUACOES_PROCESSO) as SituacaoProcesso[]).map((valor) => ({
    valor,
    rotulo: SITUACOES_PROCESSO[valor].texto,
  })),
];

function consultaDaPagina(parametros: URLSearchParams) {
  return consultaProcessos({
    termo: parametros.get('termo') || undefined,
    situacao: (parametros.get('situacao') || undefined) as SituacaoProcesso | undefined,
  });
}

export const loader = ({ request }: LoaderFunctionArgs) =>
  clienteConsultas.ensureQueryData(consultaDaPagina(new URL(request.url).searchParams));

/**
 * Página da F02 - Gerenciar processo seletivo: os processos das matérias de quem está logado (a
 * coordenação vê todos), com abas por situação e busca por título ou matéria.
 */
export function ProcessosSeletivos() {
  const [parametros, setParametros] = useSearchParams();
  const situacao = parametros.get('situacao') ?? '';
  const termo = parametros.get('termo') ?? '';
  const { data: processos } = useSuspenseQuery(consultaDaPagina(parametros));
  const { register, handleSubmit } = useForm({ values: { termo } });

  const filtrar = (chave: string, valor: string) => {
    const novos = new URLSearchParams(parametros);
    if (valor) novos.set(chave, valor);
    else novos.delete(chave);
    setParametros(novos);
  };

  return (
    <div>
      <div className="d-flex flex-wrap justify-content-between align-items-start gap-3 mb-4">
        <div>
          <h1 className="h3 mb-1">Processos seletivos</h1>
          <p className="text-secondary mb-0">
            Cada processo escolhe monitores para as salas de uma matéria: monte o formulário de
            inscrição, avalie os candidatos e aloque os aprovados.
          </p>
        </div>
        <Link to={CAMINHO_NOVO_PROCESSO} className="btn btn-primary">
          Novo processo
        </Link>
      </div>

      <Card className="shadow-sm">
        <Card.Header className="bg-white d-flex flex-wrap justify-content-between align-items-center gap-2">
          <Nav variant="pills" activeKey={situacao || 'todos'} aria-label="Situação">
            {ABAS.map((aba) => (
              <Nav.Item key={aba.valor || 'todos'}>
                <Nav.Link
                  eventKey={aba.valor || 'todos'}
                  onClick={() => filtrar('situacao', aba.valor)}
                >
                  {aba.rotulo}
                </Nav.Link>
              </Nav.Item>
            ))}
          </Nav>
          <Form
            role="search"
            onSubmit={handleSubmit((d) => filtrar('termo', d.termo.trim()))}
            style={{ maxWidth: '20rem' }}
          >
            <InputGroup size="sm">
              <Form.Control
                aria-label="Buscar por título ou matéria"
                placeholder="Buscar por título ou matéria"
                {...register('termo')}
              />
              <Button type="submit" variant="outline-secondary">
                Buscar
              </Button>
            </InputGroup>
          </Form>
        </Card.Header>
        <Card.Body className="p-0">
          {processos.length === 0 && (
            <p className="text-secondary p-4 mb-0">Nenhum processo seletivo encontrado.</p>
          )}
          {processos.length > 0 && (
            <Table hover responsive className="align-middle mb-0">
              <thead className="table-light">
                <tr>
                  <th>Título</th>
                  <th>Matéria</th>
                  <th>Semestre</th>
                  <th>Inscrições</th>
                  <th>Vagas</th>
                  <th>Inscritos</th>
                  <th>Situação</th>
                </tr>
              </thead>
              <tbody>
                {processos.map((processo) => (
                  <tr key={processo.identificador}>
                    <td>
                      <Link to={caminhoProcesso(processo.identificador)}>{processo.titulo}</Link>
                    </td>
                    <td>
                      {processo.materiaCodigo} - {processo.materiaNome}
                    </td>
                    <td>{processo.semestre}</td>
                    <td>
                      {formatarData(processo.inicio)} a {formatarData(processo.fim)}
                    </td>
                    <td>
                      {processo.vagasPreenchidas}/{processo.vagas}
                    </td>
                    <td>{processo.inscritos}</td>
                    <td>
                      <BadgeSituacao situacao={processo.situacao} />
                    </td>
                  </tr>
                ))}
              </tbody>
            </Table>
          )}
        </Card.Body>
      </Card>
    </div>
  );
}
