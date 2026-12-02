import { useMutation, useQuery, useQueryClient } from '@tanstack/react-query';
import { Alert, Button, Card, Spinner } from 'react-bootstrap';
import { Link, useNavigate, useParams } from 'react-router';
import { mensagemErro, useNotificacoes } from '../../d5';
import {
  alterarMateria,
  CAMINHO_MATERIAS,
  chaveMaterias,
  consultaMateria,
  excluirMateria,
  incluirMateria,
  type Materia,
} from './api';
import { FormularioMateria } from './FormularioMateria';

function Voltar() {
  return (
    <Link to={CAMINHO_MATERIAS} className="btn btn-link px-0 mb-3">
      ← Matérias
    </Link>
  );
}

/** Salva, avisa e volta para a lista. */
function useSalvar(acao: (materia: Materia) => Promise<unknown>, mensagem: string) {
  const navegar = useNavigate();
  const clienteConsultas = useQueryClient();
  const { publicar } = useNotificacoes();
  return useMutation({
    mutationFn: acao,
    onSuccess: async () => {
      await clienteConsultas.invalidateQueries({ queryKey: chaveMaterias });
      publicar('sucesso', mensagem);
      navegar(CAMINHO_MATERIAS);
    },
    onError: (erro) => publicar('erro', mensagemErro(erro)),
  });
}

function Carregando({ erro }: { erro: unknown }) {
  return erro ? (
    <Alert variant="danger">{mensagemErro(erro)}</Alert>
  ) : (
    <Spinner animation="border" role="status" />
  );
}

export function InclusaoMateria() {
  const salvar = useSalvar(incluirMateria, 'Matéria cadastrada.');
  return (
    <div>
      <Voltar />
      <h1 className="h3 mb-4">Nova matéria</h1>
      <FormularioMateria salvando={salvar.isPending} aoSalvar={salvar.mutate} />
    </div>
  );
}

export function AlteracaoMateria() {
  const { id = '' } = useParams();
  const consulta = useQuery(consultaMateria(id));
  const salvar = useSalvar((materia) => alterarMateria(id, materia), 'Matéria alterada.');
  return (
    <div>
      <Voltar />
      <h1 className="h3 mb-4">Editar matéria</h1>
      {consulta.data ? (
        <FormularioMateria inicial={consulta.data} salvando={salvar.isPending} aoSalvar={salvar.mutate} />
      ) : (
        <Carregando erro={consulta.error} />
      )}
    </div>
  );
}

export function ExclusaoMateria() {
  const { id = '' } = useParams();
  const consulta = useQuery(consultaMateria(id));
  const excluir = useSalvar(() => excluirMateria(id), 'Matéria excluída.');
  return (
    <div>
      <Voltar />
      <h1 className="h3 mb-4">Excluir matéria</h1>
      {consulta.data ? (
        <Card className="shadow-sm">
          <Card.Body>
            <p>
              Tem certeza que quer excluir a matéria <strong>{consulta.data.codigo} - {consulta.data.nome}</strong>?
              Isso não pode ser desfeito. Se a matéria já foi usada por salas ou processos seletivos, ela só
              pode ser arquivada.
            </p>
            <div className="d-flex gap-2">
              <Button variant="danger" disabled={excluir.isPending} onClick={() => excluir.mutate(consulta.data)}>
                Excluir matéria
              </Button>
              <Link to={CAMINHO_MATERIAS} className="btn btn-outline-secondary">
                Cancelar
              </Link>
            </div>
          </Card.Body>
        </Card>
      ) : (
        <Carregando erro={consulta.error} />
      )}
    </div>
  );
}
