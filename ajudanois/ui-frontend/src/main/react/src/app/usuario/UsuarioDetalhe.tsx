import { useMutation, useQueryClient, useSuspenseQuery } from '@tanstack/react-query';
import { useState } from 'react';
import { Alert, Badge, Button, Card, Row } from 'react-bootstrap';
import { Link, useNavigate, useParams, type LoaderFunctionArgs } from 'react-router';
import { clienteConsultas as cliente, mensagemErro, useNotificacoes } from '../../d5';
import { acaoUsuario, caminhoUsuario, consultaUsuario, linkConvite } from './api';
import { CampoUsuario } from './CampoUsuario';
import { BadgePapel } from './BadgePapel';
import { BadgeSituacao } from './BadgeSituacao';
import { CabecalhoPagina } from './CabecalhoPagina';
import { Confirmacao } from './Confirmacao';

const ACOES = {
  'reenviar-convite': {
    titulo: 'Reenviar convite',
    mensagem: 'Um novo convite será enviado e o prazo volta a ser de 7 dias.',
    rotulo: 'Reenviar',
    sucesso: 'Convite reenviado.',
    perigosa: false,
  },
  'cancelar-convite': {
    titulo: 'Cancelar convite',
    mensagem: 'O convite deixa de valer e o e-mail sai da lista de autorizados.',
    rotulo: 'Cancelar convite',
    sucesso: 'Convite cancelado.',
    perigosa: true,
  },
  remover: {
    titulo: 'Remover usuário',
    mensagem:
      'A pessoa não consegue mais entrar e sai de todas as salas. Todo o histórico dela é mantido e volta se o e-mail for autorizado de novo.',
    rotulo: 'Remover',
    sucesso: 'Usuário removido.',
    perigosa: true,
  },
} as const;

type Acao = keyof typeof ACOES;

export const loader = ({ params }: LoaderFunctionArgs) =>
  cliente.ensureQueryData(consultaUsuario(params['id']!));

/** Detalhes de um usuário e as ações da F09 sobre ele (RN003, RN006, RN007 e RN011). */
export function UsuarioDetalhe() {
  const email = useParams()['id'] ?? '';
  const navegar = useNavigate();
  const { publicar } = useNotificacoes();
  const clienteConsultas = useQueryClient();
  const [confirmando, setConfirmando] = useState<Acao | null>(null);
  const { data } = useSuspenseQuery(consultaUsuario(email));

  const { mutate, isPending: executando } = useMutation({
    mutationFn: (acao: Acao) => acaoUsuario(email, acao),
    onSuccess: async (_, acao) => {
      publicar('sucesso', ACOES[acao].sucesso);
      await clienteConsultas.invalidateQueries({ queryKey: ['usuarios'] });
      if (acao === 'cancelar-convite') {
        // O e-mail pode ter saído da lista: não adianta recarregar esta página.
        navegar('/administrativo/usuario/pesquisa?situacao=CONVITE_PENDENTE');
        clienteConsultas.removeQueries({ queryKey: ['usuario', email] });
      } else {
        await clienteConsultas.invalidateQueries({ queryKey: ['usuario', email] });
      }
    },
    onError: (erro) => publicar('erro', mensagemErro(erro)),
  });

  const { agregado: usuario, autorizacoes } = data;
  const removido = usuario.situacao === 'REMOVIDO';
  const acaoAtual = confirmando ? ACOES[confirmando] : null;

  return (
    <div style={{ maxWidth: '56rem' }}>
      <CabecalhoPagina
        titulo={
          <>
            {usuario.nome ?? usuario.email} <BadgeSituacao situacao={usuario.situacao} />
          </>
        }
        descricao={usuario.email}
        trilha={[{ rotulo: usuario.nome ?? usuario.email }]}
        acoes={
          <>
            <Link
              to={caminhoUsuario(usuario.email, 'historico')}
              className="btn btn-outline-secondary"
            >
              Histórico
            </Link>
            {!removido && autorizacoes.remover && (
              <Button
                variant="outline-danger"
                disabled={executando}
                onClick={() => setConfirmando('remover')}
              >
                Remover usuário
              </Button>
            )}
          </>
        }
      />

      {removido && (
        <Alert variant="secondary">
          Este usuário foi removido e não consegue entrar. Para devolver o acesso,{' '}
          <Link to="/administrativo/usuario/autorizacao">autorize o e-mail de novo</Link> com o
          mesmo papel; o histórico é recuperado.
        </Alert>
      )}

      {usuario.convite && (
        <Card className="shadow-sm mb-3 border-warning">
          <Card.Body>
            <Card.Title className="h6">Convite pendente</Card.Title>
            <p className="mb-2">
              Válido até{' '}
              <strong>
                {new Date(`${usuario.convite.validade}T00:00`).toLocaleDateString('pt-BR')}
              </strong>
              . A pessoa cria a conta pelo link do convite.
            </p>
            <p className="small text-secondary mb-3">
              O envio de e-mail ainda é simulado. Link do convite:{' '}
              <Link to={linkConvite(usuario.email, usuario.convite.codigo)}>primeiro acesso</Link>
            </p>
            {autorizacoes.gerenciarConvite && (
              <div className="d-flex gap-2">
                <Button
                  size="sm"
                  variant="outline-primary"
                  disabled={executando}
                  onClick={() => setConfirmando('reenviar-convite')}
                >
                  Reenviar convite
                </Button>
                <Button
                  size="sm"
                  variant="outline-danger"
                  disabled={executando}
                  onClick={() => setConfirmando('cancelar-convite')}
                >
                  Cancelar convite
                </Button>
              </div>
            )}
          </Card.Body>
        </Card>
      )}

      <Card className="shadow-sm mb-3">
        <Card.Header className="bg-white fw-semibold">Dados</Card.Header>
        <Card.Body className="pb-0">
          <Row>
            <CampoUsuario rotulo="E-mail">{usuario.email}</CampoUsuario>
            <CampoUsuario rotulo="Papel">
              <BadgePapel papel={usuario.papel} />{' '}
              <span className="small text-secondary">(definido na autorização, não muda)</span>
            </CampoUsuario>
            <CampoUsuario rotulo="Nome">
              {usuario.nome ?? <span className="text-secondary">Informado no primeiro acesso</span>}
            </CampoUsuario>
            {usuario.papel === 'ALUNO' && (
              <CampoUsuario rotulo="Matrícula">
                {usuario.matricula ?? (
                  <span className="text-secondary">Informada no primeiro acesso</span>
                )}
              </CampoUsuario>
            )}
          </Row>
        </Card.Body>
      </Card>

      {usuario.papel === 'PROFESSOR' && (
        <Card className="shadow-sm mb-3">
          <Card.Header className="bg-white d-flex justify-content-between align-items-center">
            <span className="fw-semibold">Matérias que leciona</span>
            {!removido && autorizacoes.alterarMaterias && (
              <Link
                to={caminhoUsuario(usuario.email, 'materias')}
                className="btn btn-sm btn-outline-primary"
              >
                Editar matérias
              </Link>
            )}
          </Card.Header>
          <Card.Body>
            {usuario.materias.length > 0 ? (
              <div className="d-flex flex-wrap gap-2">
                {usuario.materias.map((materia) => (
                  <Badge key={materia} bg="primary" className="fw-normal">
                    {materia}
                  </Badge>
                ))}
              </div>
            ) : (
              <span className="text-secondary">
                Nenhuma matéria. Sem matéria, o professor não cria salas nem processos seletivos.
              </span>
            )}
          </Card.Body>
        </Card>
      )}

      {acaoAtual && confirmando && (
        <Confirmacao
          aberta
          titulo={acaoAtual.titulo}
          mensagem={acaoAtual.mensagem}
          rotuloConfirmar={acaoAtual.rotulo}
          perigosa={acaoAtual.perigosa}
          aoCancelar={() => setConfirmando(null)}
          aoConfirmar={() => {
            mutate(confirmando);
            setConfirmando(null);
          }}
        />
      )}
    </div>
  );
}
