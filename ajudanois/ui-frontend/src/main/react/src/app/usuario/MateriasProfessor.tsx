import { useMutation, useQuery, useQueryClient } from '@tanstack/react-query';
import { Button, Form } from 'react-bootstrap';
import { useParams } from 'react-router';
import { mensagemErro, useNotificacoes } from '../../d5';
import { alterarMaterias, consultaUsuario, separarMaterias } from './api';
import { VoltarUsuarios } from './UsuarioFuncionalidade';

/** F09, RN011: o coordenador adiciona ou retira matérias que o professor leciona. */
export function MateriasProfessor() {
  const email = useParams()['email'] ?? '';
  const { publicar } = useNotificacoes();
  const clienteConsultas = useQueryClient();
  const { data, isPending, isError, error } = useQuery(consultaUsuario(email));

  const { mutate, isPending: salvando } = useMutation({
    mutationFn: (texto: string) => alterarMaterias(email, separarMaterias(texto)),
    onSuccess: async () => {
      publicar('sucesso', 'Matérias salvas.');
      await clienteConsultas.invalidateQueries({ queryKey: ['usuario', email] });
    },
    onError: (erro) => publicar('erro', mensagemErro(erro)),
  });

  function salvar(evento: React.FormEvent<HTMLFormElement>) {
    evento.preventDefault();
    mutate(String(new FormData(evento.currentTarget).get('materias') ?? ''));
  }

  return (
    <div style={{ maxWidth: '40rem' }}>
      <h1 className="h3 mb-1">Matérias que o professor leciona</h1>
      <p className="text-secondary mb-4">
        {email}. Informe os códigos das matérias, separados por vírgula ou um por linha. Uma matéria
        só pode ser retirada se continuar com pelo menos um professor.
      </p>
      {isPending && <p>Carregando...</p>}
      {isError && <p className="text-danger">{mensagemErro(error)}</p>}
      {data && (
        <Form onSubmit={salvar} key={data.agregado.materias.join(',')}>
          <Form.Group className="mb-3" controlId="materias">
            <Form.Label>Matérias</Form.Label>
            <Form.Control
              as="textarea"
              rows={4}
              name="materias"
              defaultValue={data.agregado.materias.join('\n')}
            />
          </Form.Group>
          <Button type="submit" disabled={salvando}>
            Salvar matérias
          </Button>
        </Form>
      )}
      <VoltarUsuarios />
    </div>
  );
}
