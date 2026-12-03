import { useMutation, useQueryClient } from '@tanstack/react-query';
import { Button, Card, Form } from 'react-bootstrap';
import { useForm } from 'react-hook-form';
import { Link, useNavigate } from 'react-router';
import { mensagemErro, useNotificacoes } from '../../d5';
import { alterarMaterias, caminhoUsuario, separarMaterias, type Usuario } from './api';

/** Formulário das matérias que o professor leciona, um código por linha. */
export function FormularioMaterias({ usuario }: { usuario: Usuario }) {
  const navegar = useNavigate();
  const { publicar } = useNotificacoes();
  const clienteConsultas = useQueryClient();
  const detalhes = caminhoUsuario(usuario.email, 'visualizacao');
  const { register, handleSubmit } = useForm<{ materias: string }>({
    defaultValues: { materias: usuario.materias.join('\n') },
  });

  const { mutate, isPending } = useMutation({
    mutationFn: ({ materias }: { materias: string }) =>
      alterarMaterias(usuario.email, separarMaterias(materias)),
    onSuccess: async () => {
      publicar('sucesso', 'Matérias salvas.');
      await clienteConsultas.invalidateQueries({ queryKey: ['usuario', usuario.email] });
      navegar(detalhes);
    },
    onError: (erro) => publicar('erro', mensagemErro(erro)),
  });

  return (
    <Card className="shadow-sm">
      <Card.Body>
        <Form onSubmit={handleSubmit((campos) => mutate(campos))}>
          <Form.Group className="mb-3" controlId="materias">
            <Form.Label>Códigos das matérias</Form.Label>
            <Form.Control as="textarea" rows={5} {...register('materias')} />
            <Form.Text>
              Uma por linha ou separadas por vírgula. Uma matéria só pode ser retirada se continuar
              com pelo menos um professor.
            </Form.Text>
          </Form.Group>
          <div className="d-flex gap-2">
            <Button type="submit" disabled={isPending}>
              {isPending ? 'Salvando...' : 'Salvar'}
            </Button>
            <Link to={detalhes} className="btn btn-outline-secondary">
              Cancelar
            </Link>
          </div>
        </Form>
      </Card.Body>
    </Card>
  );
}
