import { useMutation, useSuspenseQuery, useQueryClient } from '@tanstack/react-query';
import { Badge, Button, Card, Form, InputGroup, Nav, Table } from 'react-bootstrap';
import { useForm } from 'react-hook-form';
import { Link, useSearchParams, type LoaderFunctionArgs } from 'react-router';
import { clienteConsultas, mensagemErro, useNotificacoes } from '../../d5';
import { arquivarMateria, chaveMaterias, consultaMaterias, type MateriaResumo } from './api';

const SITUACOES = [
  { valor: 'ativas', rotulo: 'Ativas' },
  { valor: 'arquivadas', rotulo: 'Arquivadas' },
  { valor: 'todas', rotulo: 'Todas' },
] as const;

function consultaDaPagina(parametros: URLSearchParams) {
  const situacao = parametros.get('situacao') ?? 'ativas';
  return consultaMaterias({
    termo: parametros.get('termo') || undefined,
    arquivada: situacao === 'ativas' ? false : situacao === 'arquivadas' ? true : undefined,
  });
}

export const loader = ({ request }: LoaderFunctionArgs) =>
  clienteConsultas.ensureQueryData(consultaDaPagina(new URL(request.url).searchParams));

/**
 * Página da F10 - Gerenciamento de matérias: a lista com filtro por situação e busca por código ou
 * nome na URL. Cadastro, edição e exclusão abrem em páginas próprias.
 */
export function Materias() {
  const [parametros, setParametros] = useSearchParams();
  const situacao = parametros.get('situacao') ?? 'ativas';
  const termo = parametros.get('termo') ?? '';
  const { data: materias } = useSuspenseQuery(consultaDaPagina(parametros));
  const { register, handleSubmit } = useForm({ values: { termo } });
  const clienteConsultas = useQueryClient();
  const { publicar } = useNotificacoes();
  const arquivar = useMutation({
    mutationFn: (materia: MateriaResumo) => arquivarMateria(materia.identificador, !materia.arquivada),
    onSuccess: (_r, materia) => {
      publicar('sucesso', `Matéria ${materia.nome} ${materia.arquivada ? 'desarquivada' : 'arquivada'}.`);
      return clienteConsultas.invalidateQueries({ queryKey: chaveMaterias });
    },
    onError: (erro) => publicar('erro', mensagemErro(erro)),
  });

  const filtrar = (chave: string, valor: string) => {
    const novos = new URLSearchParams(parametros);
    if (valor) novos.set(chave, valor);
    else novos.delete(chave);
    setParametros(novos);
  };

  const confirmarArquivo = (materia: MateriaResumo) => {
    const acao = materia.arquivada ? 'desarquivar' : 'arquivar';
    if (window.confirm(`Tem certeza que quer ${acao} a matéria ${materia.nome}?`)) {
      arquivar.mutate(materia);
    }
  };

  return (
    <div>
      <div className="d-flex flex-wrap justify-content-between align-items-start gap-3 mb-4">
        <div>
          <h1 className="h3 mb-1">Matérias</h1>
          <p className="text-secondary mb-0">
            As matérias são usadas pelas salas e pelos processos seletivos. Uma matéria já usada não
            pode ser excluída, só arquivada.
          </p>
        </div>
        <Link to="/administrativo/materia/inclusao" className="btn btn-primary">
          Nova matéria
        </Link>
      </div>

      <Card className="shadow-sm">
        <Card.Header className="bg-white d-flex flex-wrap justify-content-between align-items-center gap-2">
          <Nav variant="pills" activeKey={situacao} aria-label="Situação">
            {SITUACOES.map((opcao) => (
              <Nav.Item key={opcao.valor}>
                <Nav.Link eventKey={opcao.valor} onClick={() => filtrar('situacao', opcao.valor)}>
                  {opcao.rotulo}
                </Nav.Link>
              </Nav.Item>
            ))}
          </Nav>
          <Form role="search" onSubmit={handleSubmit((d) => filtrar('termo', d.termo.trim()))} style={{ maxWidth: '20rem' }}>
            <InputGroup size="sm">
              <Form.Control aria-label="Buscar por código ou nome" placeholder="Buscar por código ou nome" {...register('termo')} />
              <Button type="submit" variant="outline-secondary">
                Buscar
              </Button>
            </InputGroup>
          </Form>
        </Card.Header>
        <Card.Body className="p-0">
          {materias.length === 0 && <p className="text-secondary p-4 mb-0">Nenhuma matéria encontrada.</p>}
          {materias.length > 0 && (
            <Table hover responsive className="align-middle mb-0">
              <thead className="table-light">
                <tr>
                  <th>Código</th>
                  <th>Nome</th>
                  <th>Professores</th>
                  <th>Salas</th>
                  <th>Processos</th>
                  <th>Situação</th>
                  <th className="text-end">Ações</th>
                </tr>
              </thead>
              <tbody>
                {materias.map((materia) => (
                  <tr key={materia.identificador}>
                    <td>{materia.codigo}</td>
                    <td>{materia.nome}</td>
                    <td>{materia.quantidadeProfessores}</td>
                    <td>{materia.quantidadeSalas}</td>
                    <td>{materia.quantidadeProcessosSeletivos}</td>
                    <td>
                      <Badge bg={materia.arquivada ? 'secondary' : 'success'}>
                        {materia.arquivada ? 'Arquivada' : 'Ativa'}
                      </Badge>
                    </td>
                    <td>
                      <div className="d-flex justify-content-end flex-wrap gap-2">
                        <Link to={`/administrativo/materia/${materia.identificador}/alteracao`} className="btn btn-sm btn-outline-primary">
                          Editar
                        </Link>
                        <Button
                          size="sm"
                          variant={materia.arquivada ? 'outline-success' : 'outline-warning'}
                          disabled={arquivar.isPending}
                          onClick={() => confirmarArquivo(materia)}
                        >
                          {materia.arquivada ? 'Desarquivar' : 'Arquivar'}
                        </Button>
                        <Link to={`/administrativo/materia/${materia.identificador}/exclusao`} className="btn btn-sm btn-outline-danger">
                          Excluir
                        </Link>
                      </div>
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
