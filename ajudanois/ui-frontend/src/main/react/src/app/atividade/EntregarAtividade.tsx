import { useMutation, useQueryClient, useSuspenseQuery } from '@tanstack/react-query';
import { Alert, Button, Card, Form } from 'react-bootstrap';
import { useForm } from 'react-hook-form';
import { Link, useNavigate, useParams, type LoaderFunctionArgs } from 'react-router';
import { clienteConsultas, mensagemErro, useNotificacoes } from '../../d5';
import {
  caminhoAtividade,
  caminhoEntrega,
  chaveAtividades,
  consultaAtividade,
  entregarAtividade,
  formatarMomento,
  formatarNumero,
  lerPdf,
  type DadosResposta,
} from './api';
import { Voltar } from './Voltar';

export const loader = ({ params }: LoaderFunctionArgs) =>
  clienteConsultas.ensureQueryData(consultaAtividade(params['id']!));

const LIMITE_PDF = 5 * 1024 * 1024;

interface Campos {
  respostas: { marcadas: string[]; unica: string; texto: string; arquivo: FileList | null }[];
}

/** Resposta do aluno (RN006 a RN008, RN015 e RN016): uma entrega só, sem alterar depois. */
export function EntregarAtividade() {
  const { id = '' } = useParams();
  const { data: atividade } = useSuspenseQuery(consultaAtividade(id));
  const navegar = useNavigate();
  const consultas = useQueryClient();
  const { publicar } = useNotificacoes();
  const {
    register,
    handleSubmit,
    formState: { errors },
  } = useForm<Campos>({
    defaultValues: {
      respostas: atividade.questoes.map(() => ({ marcadas: [], unica: '', texto: '', arquivo: null })),
    },
  });

  const entregar = useMutation({
    mutationFn: async (campos: Campos) => {
      const respostas: DadosResposta[] = await Promise.all(
        atividade.questoes.map(async (questao, indice) => {
          const campo = campos.respostas[indice]!;
          switch (questao.tipo) {
            case 'MULTIPLA_ESCOLHA':
              return { marcadas: campo.unica === '' ? [] : [Number(campo.unica)] };
            case 'CAIXAS_SELECAO':
              return { marcadas: (campo.marcadas || []).map(Number) };
            case 'ENVIO_PDF': {
              const arquivo = campo.arquivo?.[0];
              return arquivo ? { arquivo: await lerPdf(arquivo) } : { texto: '' };
            }
            default:
              return { texto: campo.texto };
          }
        }),
      );
      return entregarAtividade(id, respostas);
    },
    onSuccess: async ({ identificador }) => {
      await consultas.invalidateQueries({ queryKey: chaveAtividades });
      publicar('sucesso', 'Atividade entregue.');
      navegar(caminhoEntrega(identificador));
    },
    onError: (erro) => publicar('erro', mensagemErro(erro)),
  });

  const bloqueio = atividade.minhaEntrega
    ? 'Você já entregou esta atividade.'
    : !atividade.autorizacoes.entregar
      ? 'Somente os alunos da sala entregam a atividade.'
      : !atividade.recebeEntregas
        ? atividade.atraso.aceita
          ? 'O prazo final para entregas atrasadas terminou.'
          : 'O prazo da atividade terminou.'
        : null;

  return (
    <div>
      <Voltar para={caminhoAtividade(id)} rotulo="Atividade" />
      <h1 className="h3 mb-1">{atividade.titulo}</h1>
      <p className="text-secondary">
        {atividade.nomeSala} · prazo {formatarMomento(atividade.prazo)} ·{' '}
        {formatarNumero(atividade.totalPontos)} pontos
      </p>
      {bloqueio ? (
        <Alert variant="secondary">
          {bloqueio}{' '}
          {atividade.minhaEntrega && (
            <Link to={caminhoEntrega(atividade.minhaEntrega.identificador)}>Ver minha entrega</Link>
          )}
        </Alert>
      ) : (
        <Form noValidate onSubmit={handleSubmit((campos) => entregar.mutate(campos))}>
          {atividade.prazoTerminou && (
            <Alert variant="warning">O prazo terminou: esta entrega será marcada como atrasada.</Alert>
          )}
          {atividade.instrucoes && (
            <p style={{ whiteSpace: 'pre-wrap' }}>{atividade.instrucoes}</p>
          )}
          {atividade.questoes.map((questao, indice) => {
            const erro = errors.respostas?.[indice];
            return (
              <Card key={questao.numero} className="shadow-sm mb-3">
                <Card.Body>
                  <div className="d-flex justify-content-between gap-2 mb-2">
                    <p className="fw-semibold mb-0" style={{ whiteSpace: 'pre-wrap' }}>
                      {questao.numero}. {questao.enunciado}
                    </p>
                    <span className="text-nowrap text-secondary">{formatarNumero(questao.pontos)} pts</span>
                  </div>
                  {questao.tipo === 'MULTIPLA_ESCOLHA' &&
                    questao.opcoes.map((opcao, posicao) => (
                      <Form.Check
                        key={posicao}
                        type="radio"
                        id={`q${indice}-o${posicao}`}
                        value={String(posicao)}
                        label={opcao}
                        {...register(`respostas.${indice}.unica`, {
                          required: `Marque uma alternativa na questão ${questao.numero}`,
                        })}
                      />
                    ))}
                  {questao.tipo === 'CAIXAS_SELECAO' &&
                    questao.opcoes.map((opcao, posicao) => (
                      <Form.Check
                        key={posicao}
                        type="checkbox"
                        id={`q${indice}-o${posicao}`}
                        value={String(posicao)}
                        label={opcao}
                        {...register(`respostas.${indice}.marcadas`, {
                          validate: (lista) =>
                            (Array.isArray(lista) ? lista.length > 0 : !!lista) ||
                            `Marque pelo menos uma alternativa na questão ${questao.numero}`,
                        })}
                      />
                    ))}
                  {(erro?.unica || erro?.marcadas) && (
                    <div className="small text-danger mt-1">
                      {erro.unica?.message ?? erro.marcadas?.message}
                    </div>
                  )}
                  {(questao.tipo === 'TEXTO_CURTO' || questao.tipo === 'TEXTO_LONGO') && (
                    <Form.Group controlId={`q${indice}-texto`}>
                      <Form.Control
                        {...(questao.tipo === 'TEXTO_LONGO' ? { as: 'textarea' as const, rows: 6 } : {})}
                        aria-label={`Resposta da questão ${questao.numero}`}
                        isInvalid={!!erro?.texto}
                        {...register(`respostas.${indice}.texto`, {
                          validate: (texto) =>
                            texto.trim() !== '' || `Responda a questão ${questao.numero}`,
                          maxLength: {
                            value: questao.tipo === 'TEXTO_LONGO' ? 5000 : 300,
                            message: `A resposta tem no máximo ${questao.tipo === 'TEXTO_LONGO' ? 5000 : 300} caracteres`,
                          },
                        })}
                      />
                      <Form.Control.Feedback type="invalid">{erro?.texto?.message}</Form.Control.Feedback>
                    </Form.Group>
                  )}
                  {questao.tipo === 'ENVIO_PDF' && (
                    <Form.Group controlId={`q${indice}-arquivo`}>
                      <Form.Control
                        type="file"
                        accept="application/pdf,.pdf"
                        aria-label={`PDF da questão ${questao.numero}`}
                        isInvalid={!!erro?.arquivo}
                        {...register(`respostas.${indice}.arquivo`, {
                          validate: (lista) => {
                            const arquivo = lista?.[0];
                            if (!arquivo) {
                              return `Envie o PDF da questão ${questao.numero}`;
                            }
                            if (!arquivo.name.toLowerCase().endsWith('.pdf')) {
                              return 'O arquivo enviado precisa ser um PDF';
                            }
                            return arquivo.size <= LIMITE_PDF || 'O PDF tem no máximo 5 MB';
                          },
                        })}
                      />
                      <Form.Text>PDF de até 5 MB.</Form.Text>
                      <Form.Control.Feedback type="invalid">{erro?.arquivo?.message}</Form.Control.Feedback>
                    </Form.Group>
                  )}
                </Card.Body>
              </Card>
            );
          })}
          <p className="small text-secondary">
            Responda todas as questões. Depois de entregue, a resposta não pode ser alterada.
          </p>
          <div className="d-flex gap-2">
            <Button type="submit" disabled={entregar.isPending}>
              Entregar atividade
            </Button>
            <Link to={caminhoAtividade(id)} className="btn btn-outline-secondary">
              Cancelar
            </Link>
          </div>
        </Form>
      )}
    </div>
  );
}
