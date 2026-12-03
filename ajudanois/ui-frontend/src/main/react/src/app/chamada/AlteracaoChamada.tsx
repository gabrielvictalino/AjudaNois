import { useMutation, useQueryClient, useSuspenseQuery } from '@tanstack/react-query';
import { Button, Card, Form } from 'react-bootstrap';
import { useForm } from 'react-hook-form';
import { Link, useNavigate, useParams, type LoaderFunctionArgs } from 'react-router';
import { clienteConsultas, mensagemErro, useNotificacoes } from '../../d5';
import { caminhoChamada, chaveChamadas, consultaChamada, editarChamada } from './api';
import { Voltar } from './Voltar';

export const loader = ({ params }: LoaderFunctionArgs) =>
  clienteConsultas.ensureQueryData(consultaChamada(params['id']!));

/** Edição da chamada: só o título muda (RN001). */
export function AlteracaoChamada() {
  const { id = '' } = useParams();
  const { data: chamada } = useSuspenseQuery(consultaChamada(id));
  const navegar = useNavigate();
  const consultas = useQueryClient();
  const { publicar } = useNotificacoes();
  const {
    register,
    handleSubmit,
    formState: { errors },
  } = useForm({ defaultValues: { titulo: chamada.titulo } });

  const salvar = useMutation({
    mutationFn: (titulo: string) => editarChamada(id, titulo.trim()),
    onSuccess: async () => {
      await consultas.invalidateQueries({ queryKey: chaveChamadas });
      publicar('sucesso', 'Título da chamada alterado.');
      navegar(caminhoChamada(id));
    },
    onError: (erro) => publicar('erro', mensagemErro(erro)),
  });

  return (
    <div>
      <Voltar sala={chamada.sala} />
      <h1 className="h3 mb-1">Editar chamada</h1>
      <p className="text-secondary">
        {chamada.nomeSala}. A sala, a data e a forma de registro não mudam.
      </p>
      <Card className="shadow-sm" style={{ maxWidth: '40rem' }}>
        <Card.Body>
          <Form noValidate onSubmit={handleSubmit(({ titulo }) => salvar.mutate(titulo))}>
            <Form.Group className="mb-3" controlId="titulo">
              <Form.Label>Título</Form.Label>
              <Form.Control
                isInvalid={!!errors.titulo}
                {...register('titulo', {
                  validate: (valor) => valor.trim() !== '' || 'Informe o título da chamada',
                  maxLength: { value: 120, message: 'O título tem no máximo 120 caracteres' },
                })}
              />
              <Form.Control.Feedback type="invalid">{errors.titulo?.message}</Form.Control.Feedback>
            </Form.Group>
            <div className="d-flex gap-2">
              <Button type="submit" disabled={salvar.isPending}>
                Salvar
              </Button>
              <Link to={caminhoChamada(id)} className="btn btn-outline-secondary">
                Cancelar
              </Link>
            </div>
          </Form>
        </Card.Body>
      </Card>
    </div>
  );
}
