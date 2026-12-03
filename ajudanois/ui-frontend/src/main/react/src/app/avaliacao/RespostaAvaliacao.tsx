import { useMutation, useQueryClient, useSuspenseQuery } from '@tanstack/react-query';
import { useState } from 'react';
import { Alert, Button, Card, Form } from 'react-bootstrap';
import { useParams, type LoaderFunctionArgs } from 'react-router';
import { clienteConsultas, mensagemErro, useNotificacoes } from '../../d5';
import {
  caminhoAvaliar,
  chaveAvaliacoes,
  consultaResposta,
  editarResposta,
  excluirResposta,
  formatarData,
  formatarDataHora,
  responderAvaliacao,
  TEXTO_TAMANHO,
  type MinhaResposta,
  type Nota,
} from './api';
import { BadgeSituacaoAvaliacao } from './BadgeSituacaoAvaliacao';
import { BadgeSituacaoPostada } from './BadgeSituacaoPostada';
import { CampoEstrelas } from './CampoEstrelas';
import { Estrelas } from './Estrelas';
import { Voltar } from './Voltar';

export const loader = ({ params }: LoaderFunctionArgs) =>
  clienteConsultas.ensureQueryData(consultaResposta(params['id']!));

type Rascunho = Record<string, { estrelas: number; texto: string }>;

const notaValida = (nota?: { estrelas: number; texto: string }) =>
  !!nota && nota.estrelas >= 1 && nota.estrelas <= 5 && nota.texto.trim().length > 0;

/** Campos de estrelas e texto da nota de um monitor. */
function CamposNota({
  nome,
  valor,
  aoMudar,
  validar,
}: {
  nome: string;
  valor: { estrelas: number; texto: string };
  aoMudar: (valor: { estrelas: number; texto: string }) => void;
  validar: boolean;
}) {
  return (
    <>
      <Form.Group className="mb-2">
        <CampoEstrelas
          nome={nome}
          valor={valor.estrelas}
          invalido={validar && valor.estrelas === 0}
          aoMudar={(estrelas) => aoMudar({ ...valor, estrelas })}
        />
        {validar && valor.estrelas === 0 && <div className="small text-danger">Dê de 1 a 5 estrelas</div>}
      </Form.Group>
      <Form.Group controlId={`${nome}-texto`}>
        <Form.Label className="visually-hidden">Comentário</Form.Label>
        <Form.Control
          as="textarea"
          rows={3}
          maxLength={TEXTO_TAMANHO}
          placeholder="Escreva como foi o atendimento do monitor"
          value={valor.texto}
          isInvalid={validar && valor.texto.trim().length === 0}
          onChange={(evento) => aoMudar({ ...valor, texto: evento.target.value })}
        />
        <Form.Control.Feedback type="invalid">Escreva a avaliação</Form.Control.Feedback>
      </Form.Group>
    </>
  );
}

/**
 * Página "Avaliar monitor" da avaliação postada (RN006 e RN010): o aluno dá de 1 a 5 estrelas e um
 * texto sobre cada monitor, e depois edita ou exclui a própria resposta enquanto a avaliação estiver
 * aberta.
 */
export function RespostaAvaliacao() {
  const { id = '' } = useParams();
  const { data: pagina } = useSuspenseQuery(consultaResposta(id));
  const cliente = useQueryClient();
  const { publicar } = useNotificacoes();
  const [rascunho, setRascunho] = useState<Rascunho>({});
  const [validar, setValidar] = useState(false);
  const [editando, setEditando] = useState<{ monitor: string; estrelas: number; texto: string } | null>(null);

  const atualizar = async (mensagem: string) => {
    publicar('sucesso', mensagem);
    await cliente.invalidateQueries({ queryKey: chaveAvaliacoes });
  };
  const responder = useMutation({
    mutationFn: (notas: Nota[]) => responderAvaliacao(id, notas),
    onSuccess: () => atualizar('Resposta enviada. Obrigado por avaliar!'),
    onError: (erro) => publicar('erro', mensagemErro(erro)),
  });
  const editar = useMutation({
    mutationFn: (nota: Nota) => editarResposta(id, nota),
    onSuccess: async () => {
      setEditando(null);
      await atualizar('Resposta editada.');
    },
    onError: (erro) => publicar('erro', mensagemErro(erro)),
  });
  const excluir = useMutation({
    mutationFn: (monitor: string) => excluirResposta(id, monitor),
    onSuccess: () => atualizar('Resposta excluída.'),
    onError: (erro) => publicar('erro', mensagemErro(erro)),
  });

  const nota = (email: string) => rascunho[email] ?? { estrelas: 0, texto: '' };
  const enviar = (evento: React.FormEvent) => {
    evento.preventDefault();
    setValidar(true);
    if (!pagina.monitores.every((monitor) => notaValida(rascunho[monitor.email]))) {
      return;
    }
    responder.mutate(
      pagina.monitores.map((monitor) => ({
        monitor: monitor.email,
        estrelas: nota(monitor.email).estrelas,
        texto: nota(monitor.email).texto.trim(),
      })),
    );
  };
  const confirmarExclusao = (resposta: MinhaResposta) => {
    if (
      window.confirm(
        `Tem certeza que quer excluir sua resposta sobre ${resposta.monitor.nome}? Isso não pode ser desfeito e não libera uma nova resposta.`,
      )
    ) {
      excluir.mutate(resposta.monitor.email);
    }
  };
  const { avaliacao } = pagina;
  const visiveis = pagina.minhasRespostas.filter((resposta) => !resposta.oculta);

  return (
    <div>
      <Voltar para={caminhoAvaliar(pagina.sala)} rotulo={`Avaliar · ${pagina.salaNome}`} />
      <h1 className="h3 mb-1">
        {avaliacao.titulo} <BadgeSituacaoPostada situacao={avaliacao.situacao} />
      </h1>
      <p className="text-secondary mb-3">
        {pagina.salaNome} · Prazo: {formatarData(avaliacao.prazo)}. Sua resposta é anônima: o professor e a
        coordenação veem só “Aluno anônimo”.
      </p>
      {avaliacao.instrucoes && (
        <Card body className="shadow-sm mb-4" style={{ whiteSpace: 'pre-wrap' }}>
          {avaliacao.instrucoes}
        </Card>
      )}

      {pagina.podeResponder && (
        <Form noValidate onSubmit={enviar}>
          {pagina.monitores.length === 0 && (
            <Alert variant="secondary">A sala ainda não tem monitores para avaliar.</Alert>
          )}
          {pagina.monitores.map((monitor) => (
            <Card key={monitor.email} className="shadow-sm mb-3">
              <Card.Header className="bg-white fw-semibold">{monitor.nome}</Card.Header>
              <Card.Body>
                <CamposNota
                  nome={`nota-${monitor.email}`}
                  valor={nota(monitor.email)}
                  validar={validar}
                  aoMudar={(valor) => setRascunho((atual) => ({ ...atual, [monitor.email]: valor }))}
                />
              </Card.Body>
            </Card>
          ))}
          {pagina.monitores.length > 0 && (
            <Button type="submit" disabled={responder.isPending}>
              Enviar resposta
            </Button>
          )}
        </Form>
      )}

      {!pagina.podeResponder && pagina.minhasRespostas.length === 0 && (
        <Alert variant="secondary">A avaliação está encerrada e não recebe mais respostas.</Alert>
      )}

      {visiveis.length > 0 && (
        <>
          <h2 className="h5 mb-3">Minha resposta</h2>
          {visiveis.map((resposta) => {
            const excluida = resposta.situacao === 'EXCLUIDA';
            const emEdicao = editando?.monitor === resposta.monitor.email;
            return (
              <Card key={resposta.monitor.email} className={`shadow-sm mb-3 ${excluida ? 'bg-light' : ''}`}>
                <Card.Body>
                  <div className="d-flex flex-wrap justify-content-between gap-2 mb-2">
                    <strong>{resposta.monitor.nome}</strong>
                    <span>
                      <BadgeSituacaoAvaliacao situacao={resposta.situacao} />
                      {resposta.alteradaEm && (
                        <small className="text-secondary ms-2">{formatarDataHora(resposta.alteradaEm)}</small>
                      )}
                    </span>
                  </div>
                  {emEdicao && editando ? (
                    <>
                      <CamposNota
                        nome={`edicao-${resposta.monitor.email}`}
                        valor={editando}
                        validar
                        aoMudar={(valor) => setEditando({ ...editando, ...valor })}
                      />
                      <div className="d-flex gap-2 mt-2">
                        <Button
                          size="sm"
                          disabled={editar.isPending || !notaValida(editando)}
                          onClick={() => editar.mutate({ ...editando, texto: editando.texto.trim() })}
                        >
                          Salvar
                        </Button>
                        <Button size="sm" variant="outline-secondary" onClick={() => setEditando(null)}>
                          Cancelar
                        </Button>
                      </div>
                    </>
                  ) : (
                    <>
                      {!excluida && <Estrelas quantidade={resposta.estrelas} />}
                      <p className="mb-2" style={{ whiteSpace: 'pre-wrap' }}>
                        {resposta.texto}
                      </p>
                      {pagina.podeAlterar && !excluida && (
                        <div className="d-flex gap-2">
                          <Button
                            size="sm"
                            variant="outline-primary"
                            onClick={() =>
                              setEditando({
                                monitor: resposta.monitor.email,
                                estrelas: resposta.estrelas,
                                texto: resposta.texto,
                              })
                            }
                          >
                            Editar
                          </Button>
                          <Button
                            size="sm"
                            variant="outline-danger"
                            disabled={excluir.isPending}
                            onClick={() => confirmarExclusao(resposta)}
                          >
                            Excluir
                          </Button>
                        </div>
                      )}
                    </>
                  )}
                </Card.Body>
              </Card>
            );
          })}
        </>
      )}
    </div>
  );
}
