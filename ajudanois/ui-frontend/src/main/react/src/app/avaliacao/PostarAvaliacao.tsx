import { useMutation, useQueryClient, useSuspenseQuery } from '@tanstack/react-query';
import { Alert, Button, Card, Form } from 'react-bootstrap';
import { useForm } from 'react-hook-form';
import { Link, useNavigate, useSearchParams, type LoaderFunctionArgs } from 'react-router';
import { clienteConsultas, mensagemErro, useNotificacoes } from '../../d5';
import { caminhoAvaliacoes, chaveAvaliacoes, consultaPostar, postarAvaliacao } from './api';
import { Voltar } from './Voltar';

export const loader = ({ request }: LoaderFunctionArgs) =>
  clienteConsultas.ensureQueryData(
    consultaPostar(new URL(request.url).searchParams.get('sala') ?? ''),
  );

interface Dados {
  titulo: string;
  prazo: string;
  instrucoes: string;
}

const hoje = () => new Date().toLocaleDateString('sv-SE');

/**
 * Postar a avaliação do monitor (RN004): só o professor da sala, uma única vez. Até o mural da F06,
 * a avaliação é postada por aqui.
 */
export function PostarAvaliacao() {
  const [parametros] = useSearchParams();
  const sala = parametros.get('sala') ?? '';
  const { data: pagina } = useSuspenseQuery(consultaPostar(sala));
  const navigate = useNavigate();
  const cliente = useQueryClient();
  const { publicar } = useNotificacoes();
  const {
    register,
    handleSubmit,
    formState: { errors },
  } = useForm<Dados>({
    values: { titulo: `Avaliação do monitor · ${pagina.salaNome}`, prazo: '', instrucoes: '' },
  });
  const postar = useMutation({
    mutationFn: (dados: Dados) =>
      postarAvaliacao({
        sala,
        titulo: dados.titulo.trim(),
        prazo: dados.prazo,
        instrucoes: dados.instrucoes.trim() || null,
      }),
    onSuccess: async () => {
      publicar('sucesso', 'Avaliação postada. Os alunos da sala já podem responder.');
      await cliente.invalidateQueries({ queryKey: chaveAvaliacoes });
      navigate(caminhoAvaliacoes(sala));
    },
    onError: (erro) => publicar('erro', mensagemErro(erro)),
  });

  return (
    <div>
      <Voltar para={caminhoAvaliacoes(sala)} rotulo="Avaliações da sala" />
      <h1 className="h3 mb-1">Postar avaliação do monitor</h1>
      <p className="text-secondary mb-4">
        {pagina.salaNome}. Os alunos dão de 1 a 5 estrelas e um texto sobre cada monitor, sem se
        identificar. A avaliação só pode ser postada uma vez nesta sala.
      </p>
      <Card className="shadow-sm">
        <Card.Body>
          {!pagina.podePostar ? (
            <Alert variant="secondary" className="mb-0">
              {pagina.motivo}
            </Alert>
          ) : (
            <Form noValidate onSubmit={handleSubmit((dados) => postar.mutate(dados))}>
              <Form.Group className="mb-3" controlId="titulo">
                <Form.Label>Título</Form.Label>
                <Form.Control
                  maxLength={120}
                  isInvalid={!!errors.titulo}
                  {...register('titulo', {
                    validate: (valor) => valor.trim().length > 0 || 'Informe o título da avaliação',
                  })}
                />
                <Form.Control.Feedback type="invalid">{errors.titulo?.message}</Form.Control.Feedback>
              </Form.Group>
              <Form.Group className="mb-3" controlId="prazo">
                <Form.Label>Prazo para responder</Form.Label>
                <Form.Control
                  type="date"
                  min={hoje()}
                  isInvalid={!!errors.prazo}
                  {...register('prazo', {
                    required: 'Informe o prazo',
                    validate: (valor) => valor >= hoje() || 'O prazo não pode ser anterior a hoje',
                  })}
                />
                <Form.Control.Feedback type="invalid">{errors.prazo?.message}</Form.Control.Feedback>
              </Form.Group>
              <Form.Group className="mb-3" controlId="instrucoes">
                <Form.Label>Instruções (opcional)</Form.Label>
                <Form.Control as="textarea" rows={3} maxLength={1000} {...register('instrucoes')} />
              </Form.Group>
              <div className="d-flex gap-2">
                <Button type="submit" disabled={postar.isPending}>
                  Postar avaliação
                </Button>
                <Link to={caminhoAvaliacoes(sala)} className="btn btn-outline-secondary">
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
