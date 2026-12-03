import { useMutation, useQueryClient, useSuspenseQuery } from '@tanstack/react-query';
import { Alert, Button, Card, Form } from 'react-bootstrap';
import { useForm } from 'react-hook-form';
import { Link, useNavigate, useParams, type LoaderFunctionArgs } from 'react-router';
import { clienteConsultas, mensagemErro, useNotificacoes } from '../../d5';
import {
  CAMINHO_MINHAS,
  chaveAvaliacoes,
  consultaAvaliacaoAvulsa,
  editarAvaliacao,
  formatarDataHora,
  TEXTO_TAMANHO,
} from './api';
import { Voltar } from './Voltar';

export const loader = ({ params }: LoaderFunctionArgs) =>
  clienteConsultas.ensureQueryData(consultaAvaliacaoAvulsa(params['id']!, 'alteracao'));

/** Edição da avaliação avulsa pelo próprio aluno (RN010): só o texto muda. */
export function AlteracaoAvaliacaoAvulsa() {
  const { id = '' } = useParams();
  const { data } = useSuspenseQuery(consultaAvaliacaoAvulsa(id, 'alteracao'));
  const avaliacao = data.agregado;
  const navigate = useNavigate();
  const cliente = useQueryClient();
  const { publicar } = useNotificacoes();
  const {
    register,
    handleSubmit,
    formState: { errors },
  } = useForm({ values: { texto: avaliacao.texto } });
  const salvar = useMutation({
    mutationFn: (texto: string) => editarAvaliacao(id, texto.trim()),
    onSuccess: async () => {
      publicar('sucesso', 'Avaliação editada.');
      await cliente.invalidateQueries({ queryKey: chaveAvaliacoes });
      navigate(CAMINHO_MINHAS);
    },
    onError: (erro) => publicar('erro', mensagemErro(erro)),
  });

  return (
    <div>
      <Voltar para={CAMINHO_MINHAS} rotulo="Minhas avaliações anônimas" />
      <h1 className="h3 mb-4">Editar avaliação</h1>
      <Card className="shadow-sm">
        <Card.Body>
          <p className="text-secondary">
            Enviada em {formatarDataHora(avaliacao.enviadaEm)}. Quem lê verá a marca de avaliação editada.
          </p>
          {!data.autorizacoes.alterar ? (
            <Alert variant="secondary">Esta avaliação não pode mais ser editada.</Alert>
          ) : (
            <Form noValidate onSubmit={handleSubmit((dados) => salvar.mutate(dados.texto))}>
              <Form.Group className="mb-3" controlId="texto">
                <Form.Label>Avaliação</Form.Label>
                <Form.Control
                  as="textarea"
                  rows={5}
                  maxLength={TEXTO_TAMANHO}
                  isInvalid={!!errors.texto}
                  {...register('texto', {
                    validate: (valor) => valor.trim().length > 0 || 'Escreva a avaliação',
                  })}
                />
                <Form.Control.Feedback type="invalid">{errors.texto?.message}</Form.Control.Feedback>
              </Form.Group>
              <div className="d-flex gap-2">
                <Button type="submit" disabled={salvar.isPending}>
                  Salvar
                </Button>
                <Link to={CAMINHO_MINHAS} className="btn btn-outline-secondary">
                  Cancelar
                </Link>
              </div>
            </Form>
          )}
        </Card.Body>
      </Card>
    </div>
  );
}
