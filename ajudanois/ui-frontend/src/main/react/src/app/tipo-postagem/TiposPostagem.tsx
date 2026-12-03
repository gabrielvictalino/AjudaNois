import { useSuspenseQuery } from '@tanstack/react-query';
import { Button, Card, Form, InputGroup, Nav } from 'react-bootstrap';
import { useForm } from 'react-hook-form';
import { Link, useSearchParams, type LoaderFunctionArgs } from 'react-router';
import { clienteConsultas } from '../../d5';
import { consultaTipos, type Pesquisa } from './api';
import { TabelaTipos } from './TabelaTipos';

export const CAMINHO_NOVO_TIPO = '/sala/tipo-postagem/inclusao';

const SITUACOES = [
  { valor: 'todos', rotulo: 'Todos' },
  { valor: 'ativos', rotulo: 'Ativos' },
  { valor: 'desativados', rotulo: 'Desativados' },
] as const;

function consultaDaPagina(parametros: URLSearchParams) {
  const situacao = parametros.get('situacao') ?? 'todos';
  const pesquisa: Pesquisa = {
    nome: parametros.get('nome') || undefined,
    ativo: situacao === 'ativos' ? true : situacao === 'desativados' ? false : undefined,
  };
  return consultaTipos(pesquisa);
}

export const loader = ({ request }: LoaderFunctionArgs) =>
  clienteConsultas.ensureQueryData(consultaDaPagina(new URL(request.url).searchParams));

/**
 * Página da F01 - Gerenciamento de postagens: a lista dos tipos, com filtro por situação e busca
 * pelo nome guardados na URL. Cadastro, edição, detalhes e exclusão abrem em páginas próprias.
 */
export function TiposPostagem() {
  const [parametros, setParametros] = useSearchParams();
  const situacao = parametros.get('situacao') ?? 'todos';
  const nome = parametros.get('nome') ?? '';
  const { data: tipos } = useSuspenseQuery(consultaDaPagina(parametros));
  const { register, handleSubmit } = useForm({ values: { nome } });

  const filtrar = (mudancas: Record<string, string>) => {
    const novos = new URLSearchParams(parametros);
    for (const [chave, valor] of Object.entries(mudancas)) {
      if (valor && !(chave === 'situacao' && valor === 'todos')) {
        novos.set(chave, valor);
      } else {
        novos.delete(chave);
      }
    }
    setParametros(novos);
  };

  return (
    <div>
      <div className="d-flex flex-wrap justify-content-between align-items-start gap-3 mb-4">
        <div>
          <h1 className="h3 mb-1">Tipos de postagem</h1>
          <p className="text-secondary mb-0">
            Os tipos dão nome e cor às postagens do mural das salas. Os tipos do sistema podem mudar
            de nome e de cor, mas não podem ser desativados nem excluídos.
          </p>
        </div>
        <Link to={CAMINHO_NOVO_TIPO} className="btn btn-primary">
          Novo tipo de postagem
        </Link>
      </div>

      <Card className="shadow-sm">
        <Card.Header className="bg-white d-flex flex-wrap justify-content-between align-items-center gap-2">
          <Nav variant="pills" activeKey={situacao} aria-label="Situação">
            {SITUACOES.map((opcao) => (
              <Nav.Item key={opcao.valor}>
                <Nav.Link eventKey={opcao.valor} onClick={() => filtrar({ situacao: opcao.valor })}>
                  {opcao.rotulo}
                </Nav.Link>
              </Nav.Item>
            ))}
          </Nav>
          <Form
            role="search"
            onSubmit={handleSubmit((dados) => filtrar({ nome: dados.nome.trim() }))}
            style={{ maxWidth: '20rem' }}
          >
            <InputGroup size="sm">
              <Form.Control
                aria-label="Buscar pelo nome"
                placeholder="Buscar pelo nome"
                {...register('nome')}
              />
              <Button type="submit" variant="outline-secondary">
                Buscar
              </Button>
            </InputGroup>
          </Form>
        </Card.Header>
        <Card.Body className="p-0">
          {tipos.length === 0 ? (
            <p className="text-secondary p-4 mb-0">Nenhum tipo de postagem encontrado.</p>
          ) : (
            <TabelaTipos tipos={tipos} />
          )}
        </Card.Body>
      </Card>
    </div>
  );
}
