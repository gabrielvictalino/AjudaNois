import { useMutation, useQueryClient } from '@tanstack/react-query';
import { Button, Card, Form } from 'react-bootstrap';
import { Controller, useForm } from 'react-hook-form';
import { Link, useNavigate } from 'react-router';
import { mensagemErro, useNotificacoes } from '../../d5';
import { alterarMaterias, caminhoUsuario, type Usuario } from './api';
import { SeletorMaterias } from './SeletorMaterias';

/** Formulário das matérias que o professor leciona, escolhidas entre as matérias ativas. */
export function FormularioMaterias({ usuario }: { usuario: Usuario }) {
  const navegar = useNavigate();
  const { publicar } = useNotificacoes();
  const clienteConsultas = useQueryClient();
  const detalhes = caminhoUsuario(usuario.email, 'visualizacao');
  const { control, handleSubmit } = useForm<{ materias: string[] }>({
    defaultValues: { materias: usuario.materias },
  });

  const { mutate, isPending } = useMutation({
    mutationFn: ({ materias }: { materias: string[] }) => alterarMaterias(usuario.email, materias),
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
            <Form.Label>Matérias que leciona</Form.Label>
            <Controller
              control={control}
              name="materias"
              render={({ field }) => (
                <SeletorMaterias id="materias" valor={field.value} aoMudar={field.onChange} />
              )}
            />
            <Form.Text>
              Clique numa matéria para adicionar; clique de novo para retirar. Uma matéria só pode
              ser retirada se continuar com pelo menos um professor.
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
