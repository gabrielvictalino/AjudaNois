import { useQuery } from '@tanstack/react-query';
import { Button, Form, Table } from 'react-bootstrap';
import { Link, useSearchParams } from 'react-router';
import { NOMES_PAPEIS, type Papel } from '../navegacao';
import { consultaUsuarios, NOMES_SITUACOES, type Situacao } from './api';
import { VoltarUsuarios } from './UsuarioFuncionalidade';

function titulo(papel: string | null, situacao: string | null): string {
  if (situacao) {
    return `Usuários: ${NOMES_SITUACOES[situacao as Situacao]?.toLowerCase() ?? situacao}`;
  }
  if (papel) {
    return `Usuários: ${NOMES_PAPEIS[papel as Papel] ?? papel}`;
  }
  return 'Todos os usuários';
}

/** F09, RN009: lista de usuários com busca por nome, e-mail ou matrícula e filtros. */
export function ListaUsuarios() {
  const [parametros, setParametros] = useSearchParams();
  const termo = parametros.get('termo') ?? '';
  const papel = parametros.get('papel') ?? '';
  const situacao = parametros.get('situacao') ?? '';
  const { data, isPending, isError } = useQuery(consultaUsuarios({ termo, papel, situacao }));

  function filtrar(evento: React.FormEvent<HTMLFormElement>) {
    evento.preventDefault();
    const dados = new FormData(evento.currentTarget);
    const novos = new URLSearchParams();
    for (const chave of ['termo', 'papel', 'situacao']) {
      const valor = String(dados.get(chave) ?? '');
      if (valor) {
        novos.set(chave, valor);
      }
    }
    setParametros(novos);
  }

  return (
    <div>
      <h1 className="h3 mb-3">{titulo(papel || null, situacao || null)}</h1>
      <Form onSubmit={filtrar} className="row g-2 align-items-end mb-3" key={parametros.toString()}>
        <Form.Group className="col-md-5" controlId="termo">
          <Form.Label>Nome, e-mail ou matrícula</Form.Label>
          <Form.Control name="termo" defaultValue={termo} autoFocus={parametros.has('busca')} />
        </Form.Group>
        <Form.Group className="col-md-2" controlId="papel">
          <Form.Label>Papel</Form.Label>
          <Form.Select name="papel" defaultValue={papel}>
            <option value="">Todos</option>
            {(Object.keys(NOMES_PAPEIS) as Papel[]).map((opcao) => (
              <option key={opcao} value={opcao}>
                {NOMES_PAPEIS[opcao]}
              </option>
            ))}
          </Form.Select>
        </Form.Group>
        <Form.Group className="col-md-3" controlId="situacao">
          <Form.Label>Situação</Form.Label>
          <Form.Select name="situacao" defaultValue={situacao}>
            <option value="">Todas</option>
            {(Object.keys(NOMES_SITUACOES) as Situacao[]).map((opcao) => (
              <option key={opcao} value={opcao}>
                {NOMES_SITUACOES[opcao]}
              </option>
            ))}
          </Form.Select>
        </Form.Group>
        <div className="col-md-2">
          <Button type="submit" className="w-100">
            Buscar
          </Button>
        </div>
      </Form>

      {isPending && <p>Carregando...</p>}
      {isError && <p className="text-danger">Não foi possível carregar os usuários.</p>}
      {data && data.resultado.projecoes.length === 0 && <p>Nenhum usuário encontrado.</p>}
      {data && data.resultado.projecoes.length > 0 && (
        <Table bordered hover size="sm">
          <thead>
            <tr>
              <th>E-mail</th>
              <th>Nome</th>
              <th>Papel</th>
              <th>Situação</th>
              <th>Matrícula</th>
              <th>Ações</th>
            </tr>
          </thead>
          <tbody>
            {data.resultado.projecoes.map((usuario) => {
              const email = encodeURIComponent(usuario.identificador);
              return (
                <tr key={usuario.identificador}>
                  <td>{usuario.identificador}</td>
                  <td>{usuario.nome ?? '—'}</td>
                  <td>{NOMES_PAPEIS[usuario.papel]}</td>
                  <td>{NOMES_SITUACOES[usuario.situacao]}</td>
                  <td>{usuario.matricula ?? '—'}</td>
                  <td className="d-flex flex-wrap gap-1">
                    <Link
                      to={`/administrativo/usuario/ver/${email}`}
                      className="btn btn-sm btn-primary"
                    >
                      Abrir
                    </Link>
                    {usuario.papel === 'PROFESSOR' && usuario.situacao !== 'REMOVIDO' && (
                      <Link
                        to={`/administrativo/usuario/materias/${email}`}
                        className="btn btn-sm btn-outline-primary"
                      >
                        Matérias
                      </Link>
                    )}
                    <Link
                      to={`/administrativo/usuario/historico/${email}`}
                      className="btn btn-sm btn-outline-primary"
                    >
                      Histórico
                    </Link>
                  </td>
                </tr>
              );
            })}
          </tbody>
        </Table>
      )}
      <VoltarUsuarios />
    </div>
  );
}
