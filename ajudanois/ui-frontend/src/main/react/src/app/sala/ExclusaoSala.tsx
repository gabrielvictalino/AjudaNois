import { useMutation, useQueryClient, useSuspenseQuery } from '@tanstack/react-query';
import { Alert, Button, Card } from 'react-bootstrap';
import { Link, useNavigate, useParams, type LoaderFunctionArgs } from 'react-router';
import { clienteConsultas as cliente, mensagemErro, useNotificacoes } from '../../d5';
import { CAMINHO_EXCLUIDAS, caminhoSala, chaveSalas, consultaSala, excluirSala } from './api';
import { Voltar } from './Voltar';

export const loader = ({ params }: LoaderFunctionArgs) =>
  cliente.ensureQueryData(consultaSala(params['id']!));

/** Confirmação da exclusão (RN012): só a coordenação exclui, e pode restaurar em até 30 dias. */
export function ExclusaoSala() {
  const { id = '' } = useParams();
  const navegar = useNavigate();
  const clienteConsultas = useQueryClient();
  const { publicar } = useNotificacoes();
  const sala = useSuspenseQuery(consultaSala(id));

  const excluir = useMutation({
    mutationFn: () => excluirSala(id),
    onSuccess: async () => {
      publicar(
        'sucesso',
        `Sala ${sala.data?.nome} excluída. Ela pode ser restaurada em até 30 dias.`,
        1,
      );
      navegar(CAMINHO_EXCLUIDAS);
      await clienteConsultas.invalidateQueries({ queryKey: chaveSalas });
    },
    onError: (erro) => publicar('erro', mensagemErro(erro)),
  });

  const dados = sala.data;
  return (
    <div>
      <Voltar para={caminhoSala(id)} rotulo={dados?.nome ?? 'Sala'} />
      <h1 className="h3 mb-1">Excluir sala</h1>
      <p className="text-secondary mb-4">
        A sala sai da vista dos participantes e vai para "Excluídas recentemente". Durante 30 dias a
        coordenação pode restaurá-la; depois disso, ela é apagada de vez.
      </p>
      {dados && !dados.autorizacoes.excluir && (
        <Alert variant="warning" style={{ maxWidth: '36rem' }}>
          Somente a coordenação exclui salas.
        </Alert>
      )}
      {dados?.autorizacoes.excluir && (
        <Card className="shadow-sm" style={{ maxWidth: '36rem' }}>
          <Card.Body>
            <p>
              Tem certeza que quer excluir a sala <strong>{dados.nome}</strong> (
              {dados.materiaCodigo} · {dados.materiaNome})?
            </p>
            <p>
              {dados.alunos.length} aluno(s), {dados.monitores.length} monitor(es) e{' '}
              {dados.professores.length} professor(es) deixam de ver a sala.
            </p>
            <div className="d-flex gap-2">
              <Button
                variant="danger"
                disabled={excluir.isPending}
                onClick={() => excluir.mutate()}
              >
                Sim, excluir
              </Button>
              <Link to={caminhoSala(id)} className="btn btn-outline-secondary">
                Cancelar
              </Link>
            </div>
          </Card.Body>
        </Card>
      )}
    </div>
  );
}
