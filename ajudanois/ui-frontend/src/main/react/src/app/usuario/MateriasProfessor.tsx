import { useMutation, useQuery, useQueryClient } from '@tanstack/react-query';
import { Alert, Button, Card, Form, Spinner } from 'react-bootstrap';
import { useForm } from 'react-hook-form';
import { Link, useNavigate, useParams } from 'react-router';
import { mensagemErro, useNotificacoes } from '../../d5';
import { alterarMaterias, consultaUsuario, separarMaterias, type Usuario } from './api';
import { CabecalhoPagina } from './componentes';

function Formulario({ usuario }: { usuario: Usuario }) {
  const navegar = useNavigate();
  const { publicar } = useNotificacoes();
  const clienteConsultas = useQueryClient();
  const detalhes = `/administrativo/usuario/ver/${encodeURIComponent(usuario.email)}`;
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

/** F09, RN011: o coordenador adiciona ou retira matérias que o professor leciona. */
export function MateriasProfessor() {
  const email = useParams()['email'] ?? '';
  const { data, isPending, isError, error } = useQuery(consultaUsuario(email));
  const nome = data?.agregado.nome ?? email;

  return (
    <div style={{ maxWidth: '40rem' }}>
      <CabecalhoPagina
        titulo="Matérias que leciona"
        descricao={nome}
        trilha={[
          { rotulo: nome, caminho: `/administrativo/usuario/ver/${encodeURIComponent(email)}` },
          { rotulo: 'Matérias' },
        ]}
      />
      {isPending && <Spinner animation="border" size="sm" />}
      {isError && <Alert variant="danger">{mensagemErro(error)}</Alert>}
      {data && <Formulario usuario={data.agregado} />}
    </div>
  );
}
