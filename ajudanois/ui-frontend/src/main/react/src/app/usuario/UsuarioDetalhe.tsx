import { useMutation, useQuery, useQueryClient } from '@tanstack/react-query';
import { Alert, Button, Card } from 'react-bootstrap';
import { Link, useNavigate, useParams } from 'react-router';
import { mensagemErro, useNotificacoes } from '../../d5';
import { NOMES_PAPEIS } from '../navegacao';
import { acaoUsuario, consultaUsuario, linkConvite, NOMES_SITUACOES } from './api';
import { VoltarUsuarios } from './UsuarioFuncionalidade';

const CONFIRMACOES = {
  'reenviar-convite': 'Reenviar o convite? O prazo volta a ser de 7 dias.',
  'cancelar-convite': 'Cancelar o convite? O e-mail sai da lista de autorizados.',
  remover:
    'Remover o acesso deste usuário? Ele não consegue mais entrar e sai de todas as salas; o histórico é mantido.',
} as const;

type Acao = keyof typeof CONFIRMACOES;

/** Página de um usuário: dados, link do convite e as ações da F09 (RN003, RN006 e RN007). */
export function UsuarioDetalhe() {
  const email = useParams()['email'] ?? '';
  const navegar = useNavigate();
  const { publicar } = useNotificacoes();
  const clienteConsultas = useQueryClient();
  const { data, isPending, isError, error } = useQuery(consultaUsuario(email));

  const { mutate, isPending: executando } = useMutation({
    mutationFn: (acao: Acao) => acaoUsuario(email, acao),
    onSuccess: async (_, acao) => {
      publicar('sucesso', 'Feito.');
      await clienteConsultas.invalidateQueries({ queryKey: ['usuarios'] });
      if (acao === 'cancelar-convite') {
        // O e-mail pode ter saído da lista: não adianta recarregar esta página.
        navegar('/administrativo/usuario/lista?situacao=CONVITE_PENDENTE');
        clienteConsultas.removeQueries({ queryKey: ['usuario', email] });
      } else {
        await clienteConsultas.invalidateQueries({ queryKey: ['usuario', email] });
      }
    },
    onError: (erro) => publicar('erro', mensagemErro(erro)),
  });

  function executar(acao: Acao) {
    if (window.confirm(CONFIRMACOES[acao])) {
      mutate(acao);
    }
  }

  if (isPending) {
    return <p>Carregando...</p>;
  }
  if (isError) {
    return (
      <div>
        <Alert variant="danger">{mensagemErro(error)}</Alert>
        <VoltarUsuarios />
      </div>
    );
  }

  const { agregado: usuario, autorizacoes } = data;
  const codificado = encodeURIComponent(usuario.email);

  return (
    <div style={{ maxWidth: '44rem' }}>
      <h1 className="h3 mb-3">{usuario.nome ?? usuario.email}</h1>
      <Card className="shadow-sm mb-3">
        <Card.Body>
          <p className="mb-1">
            <strong>E-mail:</strong> {usuario.email}
          </p>
          <p className="mb-1">
            <strong>Papel:</strong> {NOMES_PAPEIS[usuario.papel]} (não pode ser alterado)
          </p>
          <p className="mb-1">
            <strong>Situação:</strong> {NOMES_SITUACOES[usuario.situacao]}
          </p>
          <p className="mb-1">
            <strong>Nome:</strong> {usuario.nome ?? 'informado no primeiro acesso'}
          </p>
          {usuario.papel === 'ALUNO' && (
            <p className="mb-1">
              <strong>Matrícula:</strong> {usuario.matricula ?? 'informada no primeiro acesso'}
            </p>
          )}
          {usuario.papel === 'PROFESSOR' && (
            <p className="mb-0">
              <strong>Matérias que leciona:</strong>{' '}
              {usuario.materias.length > 0 ? usuario.materias.join(', ') : 'nenhuma'}
            </p>
          )}
        </Card.Body>
      </Card>

      {usuario.convite && (
        <Alert variant="info">
          <strong>Convite pendente</strong>, válido até{' '}
          {new Date(`${usuario.convite.validade}T00:00`).toLocaleDateString('pt-BR')}. O envio do
          e-mail é simulado; o link do convite é:{' '}
          <Link to={linkConvite(usuario.email, usuario.convite.codigo)}>
            abrir o primeiro acesso
          </Link>
        </Alert>
      )}

      <div className="d-grid gap-2" style={{ maxWidth: '28rem' }}>
        {usuario.situacao === 'CONVITE_PENDENTE' && autorizacoes.gerenciarConvite && (
          <>
            <Button
              variant="outline-primary"
              disabled={executando}
              onClick={() => executar('reenviar-convite')}
            >
              Reenviar convite
            </Button>
            <Button
              variant="outline-danger"
              disabled={executando}
              onClick={() => executar('cancelar-convite')}
            >
              Cancelar convite
            </Button>
          </>
        )}
        {usuario.papel === 'PROFESSOR' &&
          usuario.situacao !== 'REMOVIDO' &&
          autorizacoes.alterarMaterias && (
            <Link
              to={`/administrativo/usuario/materias/${codificado}`}
              className="btn btn-outline-primary"
            >
              Editar matérias que leciona
            </Link>
          )}
        <Link
          to={`/administrativo/usuario/historico/${codificado}`}
          className="btn btn-outline-primary"
        >
          Ver histórico de alterações
        </Link>
        {usuario.situacao !== 'REMOVIDO' && autorizacoes.remover && (
          <Button variant="danger" disabled={executando} onClick={() => executar('remover')}>
            Remover usuário
          </Button>
        )}
        {usuario.situacao === 'REMOVIDO' && (
          <Link to="/administrativo/usuario/autorizar" className="btn btn-outline-primary">
            Autorizar o e-mail de novo (recupera o histórico)
          </Link>
        )}
      </div>
      <VoltarUsuarios />
    </div>
  );
}
