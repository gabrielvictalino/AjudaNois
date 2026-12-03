import { useMutation, useQueryClient, useSuspenseQuery } from '@tanstack/react-query';
import { Alert, Button, Card, Form, InputGroup } from 'react-bootstrap';
import { useForm } from 'react-hook-form';
import { Link, useNavigate, useParams, type LoaderFunctionArgs } from 'react-router';
import { clienteConsultas, mensagemErro, useNotificacoes } from '../../d5';
import {
  caminhoAcompanhamento,
  caminhoEntrega,
  chaveAtividades,
  consultaEntrega,
  corrigirEntrega,
  deMarcar,
  formatarNumero,
} from './api';
import { RespostaEntregue } from './RespostaEntregue';
import { Voltar } from './Voltar';

export const loader = ({ params }: LoaderFunctionArgs) =>
  clienteConsultas.ensureQueryData(consultaEntrega(params['id']!));

interface Campos {
  pontos: string[];
  comentario: string;
}

const numero = (texto: string) => Number(texto.trim().replace(',', '.'));

/**
 * Correção da entrega (RN007 e RN008): os pontos das questões escritas e de PDF e o comentário. As
 * questões de marcar já vêm corrigidas pelo gabarito. Ao revisar uma nota, o aluno recebe e-mail.
 */
export function CorrecaoEntrega() {
  const { id = '' } = useParams();
  const { data: entrega } = useSuspenseQuery(consultaEntrega(id));
  const navegar = useNavigate();
  const consultas = useQueryClient();
  const { publicar } = useNotificacoes();
  const {
    register,
    handleSubmit,
    formState: { errors },
  } = useForm<Campos>({
    defaultValues: {
      pontos: entrega.respostas.map((resposta) =>
        resposta.pontos === null ? '' : String(resposta.pontos).replace('.', ','),
      ),
      comentario: entrega.comentario ?? '',
    },
  });

  const corrigir = useMutation({
    mutationFn: (campos: Campos) =>
      corrigirEntrega(
        id,
        entrega.respostas
          .filter((resposta) => !deMarcar(resposta.tipo))
          .map((resposta) => ({
            questao: resposta.numero - 1,
            pontos: numero(campos.pontos[resposta.numero - 1] ?? ''),
          })),
        campos.comentario.trim() || null,
      ),
    onSuccess: async () => {
      await consultas.invalidateQueries({ queryKey: chaveAtividades });
      publicar('sucesso', 'Correção salva.');
      navegar(caminhoEntrega(id));
    },
    onError: (erro) => publicar('erro', mensagemErro(erro)),
  });

  return (
    <div>
      <Voltar para={caminhoAcompanhamento(entrega.atividade)} rotulo="Entregas da atividade" />
      <h1 className="h3 mb-1">Corrigir entrega de {entrega.aluno.nome}</h1>
      <p className="text-secondary">{entrega.tituloAtividade}</p>
      {!entrega.autorizacoes.corrigir ? (
        <Alert variant="secondary">Você não pode corrigir esta entrega.</Alert>
      ) : (
        <Form noValidate onSubmit={handleSubmit((campos) => corrigir.mutate(campos))}>
          {entrega.situacao === 'CORRIGIDA' && (
            <Alert variant="info">
              Esta entrega já foi corrigida. Se a nota mudar, o aluno recebe um e-mail avisando.
            </Alert>
          )}
          {entrega.respostas.map((resposta) => {
            const indice = resposta.numero - 1;
            const erro = errors.pontos?.[indice];
            return (
              <Card key={resposta.numero} className="shadow-sm mb-2">
                <Card.Body>
                  <p className="fw-semibold mb-2" style={{ whiteSpace: 'pre-wrap' }}>
                    {resposta.numero}. {resposta.enunciado}
                  </p>
                  <RespostaEntregue entrega={id} resposta={resposta} />
                  {deMarcar(resposta.tipo) ? (
                    <p className="small text-secondary mt-2 mb-0">
                      Corrigida pelo gabarito: {formatarNumero(resposta.pontos)} de{' '}
                      {formatarNumero(resposta.valor)} pontos.
                    </p>
                  ) : (
                    <Form.Group className="mt-2" controlId={`pontos-${indice}`} style={{ maxWidth: '16rem' }}>
                      <Form.Label className="small mb-1">Pontos</Form.Label>
                      <InputGroup hasValidation>
                        <Form.Control
                          inputMode="decimal"
                          isInvalid={!!erro}
                          {...register(`pontos.${indice}`, {
                            validate: (texto) => {
                              const valor = numero(texto);
                              return (
                                (texto.trim() !== '' &&
                                  Number.isFinite(valor) &&
                                  valor >= 0 &&
                                  valor <= Number(resposta.valor)) ||
                                `Os pontos da questão ${resposta.numero} vão de 0 a ${formatarNumero(resposta.valor)}`
                              );
                            },
                          })}
                        />
                        <InputGroup.Text>de {formatarNumero(resposta.valor)}</InputGroup.Text>
                        <Form.Control.Feedback type="invalid">{erro?.message}</Form.Control.Feedback>
                      </InputGroup>
                    </Form.Group>
                  )}
                </Card.Body>
              </Card>
            );
          })}
          <Form.Group className="my-3" controlId="comentario">
            <Form.Label>Comentário para o aluno (opcional)</Form.Label>
            <Form.Control
              as="textarea"
              rows={3}
              isInvalid={!!errors.comentario}
              {...register('comentario', {
                maxLength: { value: 2000, message: 'O comentário tem no máximo 2000 caracteres' },
              })}
            />
            <Form.Control.Feedback type="invalid">{errors.comentario?.message}</Form.Control.Feedback>
          </Form.Group>
          <div className="d-flex gap-2">
            <Button type="submit" disabled={corrigir.isPending}>
              Salvar correção
            </Button>
            <Link to={caminhoEntrega(id)} className="btn btn-outline-secondary">
              Cancelar
            </Link>
          </div>
        </Form>
      )}
    </div>
  );
}
