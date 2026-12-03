import { useSuspenseQuery } from '@tanstack/react-query';
import { Button, Card, Col, Form, Nav, Pagination, Row, Table } from 'react-bootstrap';
import { Link, useSearchParams, type LoaderFunctionArgs } from 'react-router';
import { clienteConsultas } from '../../d5';
import { NOMES_PAPEIS, type Papel } from '../navegacao';
import { caminhoUsuario, consultaUsuarios, TAMANHO_PAGINA } from './api';
import { BadgePapel } from './BadgePapel';
import { BadgeSituacao } from './BadgeSituacao';
import { CabecalhoPagina } from './CabecalhoPagina';

function consultaDaPagina(parametros: URLSearchParams) {
  return consultaUsuarios({
    termo: parametros.get('termo') ?? '',
    papel: parametros.get('papel') ?? '',
    situacao: parametros.get('situacao') ?? '',
    indicePagina: Number(parametros.get('pagina') ?? '0'),
  });
}

export const loader = ({ request }: LoaderFunctionArgs) =>
  clienteConsultas.ensureQueryData(consultaDaPagina(new URL(request.url).searchParams));

const ABAS = [
  { rotulo: 'Todos', situacao: '' },
  { rotulo: 'Convites pendentes', situacao: 'CONVITE_PENDENTE' },
  { rotulo: 'Ativos', situacao: 'ATIVO' },
  { rotulo: 'Removidos', situacao: 'REMOVIDO' },
];

/**
 * F09: lista de usuários com abas por situação, busca por nome, e-mail ou matrícula e filtro por
 * papel (RN009). Cada usuário abre a sua página de detalhes.
 */
export function UsuarioPesquisa() {
  const [parametros, setParametros] = useSearchParams();
  const termo = parametros.get('termo') ?? '';
  const papel = parametros.get('papel') ?? '';
  const situacao = parametros.get('situacao') ?? '';
  const pagina = Number(parametros.get('pagina') ?? '0');
  const { data } = useSuspenseQuery(consultaDaPagina(parametros));

  function comParametros(alteracoes: Record<string, string>): string {
    const novos = new URLSearchParams(parametros);
    for (const [chave, valor] of Object.entries(alteracoes)) {
      if (valor) {
        novos.set(chave, valor);
      } else {
        novos.delete(chave);
      }
    }
    if (!('pagina' in alteracoes)) {
      novos.delete('pagina');
    }
    const texto = novos.toString();
    return texto ? `?${texto}` : '';
  }

  function buscar(evento: React.FormEvent<HTMLFormElement>) {
    evento.preventDefault();
    const dados = new FormData(evento.currentTarget);
    setParametros(
      new URLSearchParams(
        comParametros({
          termo: String(dados.get('termo') ?? '').trim(),
          papel: String(dados.get('papel') ?? ''),
        }),
      ),
    );
  }

  const total = data.resultado.total;
  const paginas = Math.ceil(total / TAMANHO_PAGINA);

  return (
    <div>
      <CabecalhoPagina
        titulo="Usuários"
        descricao="Só entra na plataforma quem tem o e-mail autorizado pela coordenação."
        acoes={
          <Link to="/administrativo/usuario/autorizacao" className="btn btn-primary">
            Autorizar e-mails
          </Link>
        }
      />

      <Nav variant="tabs" className="mb-3">
        {ABAS.map((aba) => (
          <Nav.Item key={aba.rotulo}>
            <Nav.Link
              as={Link}
              to={comParametros({ situacao: aba.situacao })}
              active={situacao === aba.situacao}
            >
              {aba.rotulo}
            </Nav.Link>
          </Nav.Item>
        ))}
      </Nav>

      <Form onSubmit={buscar} key={`${termo}|${papel}`} className="mb-3">
        <Row className="g-2">
          <Col md={6}>
            <Form.Control
              name="termo"
              defaultValue={termo}
              placeholder="Buscar por nome, e-mail ou matrícula"
              aria-label="Buscar por nome, e-mail ou matrícula"
            />
          </Col>
          <Col md={3}>
            <Form.Select name="papel" defaultValue={papel} aria-label="Papel">
              <option value="">Todos os papéis</option>
              {(Object.keys(NOMES_PAPEIS) as Papel[]).map((opcao) => (
                <option key={opcao} value={opcao}>
                  {NOMES_PAPEIS[opcao]}
                </option>
              ))}
            </Form.Select>
          </Col>
          <Col md="auto" className="d-flex gap-2">
            <Button type="submit">Buscar</Button>
            {(termo || papel) && (
              <Link
                to={comParametros({ termo: '', papel: '' })}
                className="btn btn-outline-secondary"
              >
                Limpar
              </Link>
            )}
          </Col>
        </Row>
      </Form>

      <Card className="shadow-sm">
        {total === 0 ? (
          <Card.Body className="text-center text-secondary py-5">
            Nenhum usuário encontrado.
          </Card.Body>
        ) : (
          <Table hover responsive className="mb-0 align-middle">
            <thead className="table-light">
              <tr>
                <th>Usuário</th>
                <th>Papel</th>
                <th>Situação</th>
                <th>Matrícula</th>
                <th aria-label="Ações" />
              </tr>
            </thead>
            <tbody>
              {data.resultado.projecoes.map((usuario) => (
                <tr key={usuario.identificador}>
                  <td>
                    <div className="fw-semibold">{usuario.nome ?? 'Ainda não entrou'}</div>
                    <div className="small text-secondary">{usuario.identificador}</div>
                  </td>
                  <td>
                    <BadgePapel papel={usuario.papel} />
                  </td>
                  <td>
                    <BadgeSituacao situacao={usuario.situacao} />
                  </td>
                  <td>{usuario.matricula ?? <span className="text-secondary">—</span>}</td>
                  <td className="text-end">
                    <Link
                      to={caminhoUsuario(usuario.identificador, 'visualizacao')}
                      className="btn btn-sm btn-outline-primary"
                    >
                      Detalhes
                    </Link>
                  </td>
                </tr>
              ))}
            </tbody>
          </Table>
        )}
      </Card>

      {total > 0 && (
        <div className="d-flex flex-wrap justify-content-between align-items-center mt-3 gap-2">
          <span className="small text-secondary">
            {total} {total === 1 ? 'usuário' : 'usuários'}
          </span>
          {paginas > 1 && (
            <Pagination className="mb-0">
              {Array.from({ length: paginas }, (_, indice) => (
                <Pagination.Item
                  key={indice}
                  active={indice === pagina}
                  onClick={() =>
                    setParametros(
                      new URLSearchParams(comParametros({ pagina: indice ? String(indice) : '' })),
                    )
                  }
                >
                  {indice + 1}
                </Pagination.Item>
              ))}
            </Pagination>
          )}
        </div>
      )}
    </div>
  );
}
