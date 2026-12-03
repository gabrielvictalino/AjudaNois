import { useMutation, useQueryClient } from '@tanstack/react-query';
import { useState } from 'react';
import { Alert, Badge, Button, Card, Col, Form, ListGroup, Row, Table } from 'react-bootstrap';
import { useForm } from 'react-hook-form';
import { useParams } from 'react-router';
import { mensagemErro, useNotificacoes } from '../../d5';
import {
  chaveSalas,
  convidarAlunos,
  formatarData,
  gerarCodigo,
  linkEntrada,
  removerAluno,
  type Pessoa,
  type ResultadoConvite,
  type Sala,
  type SituacaoConvite,
} from './api';
import { CabecalhoSala } from './CabecalhoSala';

const SITUACOES_CONVITE: Record<SituacaoConvite, { texto: string; cor: string }> = {
  PENDENTE: { texto: 'Pendente', cor: 'warning' },
  ACEITO: { texto: 'Aceito', cor: 'success' },
  RECUSADO: { texto: 'Recusado', cor: 'secondary' },
  EXPIRADO: { texto: 'Expirado', cor: 'light' },
};

function ListaPessoas({ titulo, pessoas, vazio, acao }: {
  titulo: string;
  pessoas: Pessoa[];
  vazio: string;
  acao?: (pessoa: Pessoa) => React.ReactNode;
}) {
  return (
    <Card className="shadow-sm mb-4">
      <Card.Header className="bg-white fw-semibold">
        {titulo} <Badge bg="light" text="dark">{pessoas.length}</Badge>
      </Card.Header>
      {pessoas.length === 0 ? (
        <Card.Body className="text-secondary">{vazio}</Card.Body>
      ) : (
        <ListGroup variant="flush">
          {pessoas.map((pessoa) => (
            <ListGroup.Item key={pessoa.email} className="d-flex justify-content-between align-items-center gap-2">
              <div>
                <div>{pessoa.nome}</div>
                <small className="text-secondary">{pessoa.email}</small>
              </div>
              {acao?.(pessoa)}
            </ListGroup.Item>
          ))}
        </ListGroup>
      )}
    </Card>
  );
}

/** Convite por e-mail de vários alunos de uma vez (RN008); o envio do e-mail é simulado. */
function ConviteEmail({ sala }: { sala: Sala }) {
  const clienteConsultas = useQueryClient();
  const { publicar } = useNotificacoes();
  const [resultado, setResultado] = useState<ResultadoConvite | null>(null);
  const {
    register,
    handleSubmit,
    reset,
    formState: { errors },
  } = useForm({ defaultValues: { emails: '' } });
  const convidar = useMutation({
    mutationFn: (emails: string) => convidarAlunos(sala.identificador, emails),
    onSuccess: async (resposta) => {
      setResultado(resposta);
      if (resposta.convidados.length) {
        reset();
        publicar('sucesso', `${resposta.convidados.length} convite(s) enviado(s).`);
      }
      await clienteConsultas.invalidateQueries({ queryKey: chaveSalas });
    },
    onError: (erro) => publicar('erro', mensagemErro(erro)),
  });

  return (
    <Card className="shadow-sm mb-4">
      <Card.Header className="bg-white fw-semibold">Convidar alunos por e-mail</Card.Header>
      <Card.Body>
        <Form noValidate onSubmit={handleSubmit((dados) => convidar.mutate(dados.emails))}>
          <Form.Group className="mb-2" controlId="convite-emails">
            <Form.Label>E-mails dos alunos</Form.Label>
            <Form.Control
              as="textarea"
              rows={3}
              placeholder={'lucas@aluno.edu\nana@aluno.edu'}
              isInvalid={Boolean(errors.emails)}
              {...register('emails', {
                validate: (valor) => valor.trim().length > 0 || 'Digite pelo menos um e-mail.',
              })}
            />
            <Form.Text>Separe por vírgula ou um por linha. O convite vale por 7 dias.</Form.Text>
            <Form.Control.Feedback type="invalid">{errors.emails?.message}</Form.Control.Feedback>
          </Form.Group>
          <Button type="submit" disabled={convidar.isPending}>
            Enviar convites
          </Button>
        </Form>
        {resultado && (
          <div className="mt-3">
            {resultado.convidados.length > 0 && (
              <Alert variant="success" className="mb-2">
                Convidados: {resultado.convidados.join(', ')}. Por enquanto o e-mail não é enviado de verdade: o
                aluno vê o convite em "Minhas salas".
              </Alert>
            )}
            {resultado.recusados.length > 0 && (
              <Alert variant="warning" className="mb-0">
                Não convidados:
                <ul className="mb-0">
                  {resultado.recusados.map((recusado) => (
                    <li key={recusado.email}>
                      {recusado.email}: {recusado.motivo}
                    </li>
                  ))}
                </ul>
              </Alert>
            )}
          </div>
        )}
      </Card.Body>
    </Card>
  );
}

/** Código de convite e link do QR Code (RN006, RN007), com a geração de um código novo. */
function CodigoConvite({ sala }: { sala: Sala }) {
  const clienteConsultas = useQueryClient();
  const { publicar } = useNotificacoes();
  const novo = useMutation({
    mutationFn: () => gerarCodigo(sala.identificador),
    onSuccess: async ({ codigo }) => {
      publicar('sucesso', `Código novo: ${codigo}. O código anterior deixou de valer.`);
      await clienteConsultas.invalidateQueries({ queryKey: chaveSalas });
    },
    onError: (erro) => publicar('erro', mensagemErro(erro)),
  });
  const codigo = sala.codigoConvite ?? '';
  const link = linkEntrada(codigo);

  return (
    <Card className="shadow-sm mb-4">
      <Card.Header className="bg-white fw-semibold">Código de convite e QR Code</Card.Header>
      <Card.Body>
        <p className="display-6 font-monospace mb-1" aria-label="Código de convite">
          {codigo}
        </p>
        <p className="small text-secondary">
          O aluno digita o código em "Entrar com código" ou abre o link do QR Code, que leva ao mesmo código:
        </p>
        <Form.Control readOnly value={link} aria-label="Link do QR Code" className="mb-3 small" />
        <div className="d-flex flex-wrap gap-2">
          <Button
            variant="outline-secondary"
            size="sm"
            onClick={() =>
              navigator.clipboard
                ?.writeText(link)
                .then(() => publicar('sucesso', 'Link copiado.'))
                .catch(() => publicar('erro', 'Não foi possível copiar o link.'))
            }
          >
            Copiar link
          </Button>
          {sala.autorizacoes.gerarCodigo && (
            <Button
              variant="outline-warning"
              size="sm"
              disabled={novo.isPending}
              onClick={() => {
                if (window.confirm('Tem certeza? O código e o QR Code atuais deixam de valer.')) {
                  novo.mutate();
                }
              }}
            >
              Gerar novo código
            </Button>
          )}
        </div>
      </Card.Body>
    </Card>
  );
}

/** Página de participantes (aba Pessoas): professores, monitores, alunos, convites e código. */
export function ParticipantesSala() {
  const { id = '' } = useParams();
  const clienteConsultas = useQueryClient();
  const { publicar } = useNotificacoes();
  const remover = useMutation({
    mutationFn: (aluno: Pessoa) => removerAluno(id, aluno.email),
    onSuccess: async (_r, aluno) => {
      publicar('sucesso', `${aluno.nome} foi removido da sala. O histórico dele fica guardado.`);
      await clienteConsultas.invalidateQueries({ queryKey: chaveSalas });
    },
    onError: (erro) => publicar('erro', mensagemErro(erro)),
  });

  return (
    <CabecalhoSala id={id}>
      {(sala) => {
        const a = sala.autorizacoes;
        return (
          <Row className="g-4">
            <Col lg={a.gerenciar ? 7 : 12}>
              <h2 className="h5 mb-3">Pessoas da sala</h2>
              <ListaPessoas titulo="Professores" pessoas={sala.professores} vazio="Nenhum professor." />
              <ListaPessoas
                titulo={
                  a.gerenciar ? `Monitores (máximo ${sala.maximoMonitores ?? 0})` : 'Monitores'
                }
                pessoas={sala.monitores}
                vazio="Nenhum monitor ainda. Os monitores entram pelo processo seletivo."
              />
              <ListaPessoas
                titulo="Alunos"
                pessoas={sala.alunos}
                vazio="Nenhum aluno ainda."
                acao={
                  a.removerAluno
                    ? (aluno) => (
                        <Button
                          size="sm"
                          variant="outline-danger"
                          disabled={remover.isPending}
                          onClick={() => {
                            if (window.confirm(`Tem certeza que quer remover ${aluno.nome} da sala?`)) {
                              remover.mutate(aluno);
                            }
                          }}
                        >
                          Remover
                        </Button>
                      )
                    : undefined
                }
              />
            </Col>
            {a.gerenciar && (
              <Col lg={5}>
                {sala.situacao === 'ATIVA' && <CodigoConvite sala={sala} />}
                {a.convidar && <ConviteEmail sala={sala} />}
                <Card className="shadow-sm">
                  <Card.Header className="bg-white fw-semibold">Convites enviados</Card.Header>
                  {sala.convites.length === 0 ? (
                    <Card.Body className="text-secondary">Nenhum convite enviado.</Card.Body>
                  ) : (
                    <Table responsive size="sm" className="mb-0 align-middle">
                      <thead className="table-light">
                        <tr>
                          <th>Aluno</th>
                          <th>Vale até</th>
                          <th>Situação</th>
                        </tr>
                      </thead>
                      <tbody>
                        {sala.convites.map((convite) => (
                          <tr key={`${convite.aluno.email}-${convite.enviadoEm}`}>
                            <td>{convite.aluno.nome}</td>
                            <td>{formatarData(convite.validade)}</td>
                            <td>
                              <Badge
                                bg={SITUACOES_CONVITE[convite.situacao].cor}
                                text={convite.situacao === 'EXPIRADO' || convite.situacao === 'PENDENTE' ? 'dark' : undefined}
                              >
                                {SITUACOES_CONVITE[convite.situacao].texto}
                              </Badge>
                            </td>
                          </tr>
                        ))}
                      </tbody>
                    </Table>
                  )}
                </Card>
              </Col>
            )}
          </Row>
        );
      }}
    </CabecalhoSala>
  );
}
