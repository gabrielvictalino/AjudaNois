import { useMutation, useQuery, useQueryClient } from '@tanstack/react-query';
import { useState } from 'react';
import { Alert, Badge, Button, Card, Col, Row, Spinner } from 'react-bootstrap';
import { Link, useNavigate, useParams } from 'react-router';
import { mensagemErro, useNotificacoes } from '../../d5';
import { acaoUsuario, consultaUsuario, linkConvite } from './api';
import { BadgePapel, BadgeSituacao, CabecalhoPagina, Confirmacao } from './componentes';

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

function Campo({ rotulo, children }: { rotulo: string; children: React.ReactNode }) {
  return (
    <Col sm={6} className="mb-3">
      <div className="small text-secondary">{rotulo}</div>
      <div>{children}</div>
    </Col>
  );
}

/** Detalhes de um usuário e as ações da F09 sobre ele (RN003, RN006, RN007 e RN011). */
export function UsuarioDetalhe() {
  const email = useParams()['email'] ?? '';
  const navegar = useNavigate();
  const { publicar } = useNotificacoes();
  const clienteConsultas = useQueryClient();
  const [confirmando, setConfirmando] = useState<Acao | null>(null);
  const { data, isPending, isError, error } = useQuery(consultaUsuario(email));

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

  if (isPending) {
    return (
      <div className="text-center py-5">
        <Spinner animation="border" size="sm" /> Carregando...
      </div>
    );
  }
  if (isError) {
    return (
      <div>
        <CabecalhoPagina titulo="Usuário" trilha={[{ rotulo: email }]} />
        <Alert variant="danger">{mensagemErro(error)}</Alert>
      </div>
    );
  }

  const { agregado: usuario, autorizacoes } = data;
  const codificado = encodeURIComponent(usuario.email);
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
              to={`/administrativo/usuario/historico/${codificado}`}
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
          <Link to="/administrativo/usuario/autorizar">autorize o e-mail de novo</Link> com o mesmo
          papel; o histórico é recuperado.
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
            <Campo rotulo="E-mail">{usuario.email}</Campo>
            <Campo rotulo="Papel">
              <BadgePapel papel={usuario.papel} />{' '}
              <span className="small text-secondary">(definido na autorização, não muda)</span>
            </Campo>
            <Campo rotulo="Nome">
              {usuario.nome ?? <span className="text-secondary">Informado no primeiro acesso</span>}
            </Campo>
            {usuario.papel === 'ALUNO' && (
              <Campo rotulo="Matrícula">
                {usuario.matricula ?? (
                  <span className="text-secondary">Informada no primeiro acesso</span>
                )}
              </Campo>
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
                to={`/administrativo/usuario/materias/${codificado}`}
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
