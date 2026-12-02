import { useMutation, useQuery, useQueryClient } from '@tanstack/react-query';
import { Alert, Button, Card, Spinner } from 'react-bootstrap';
import { Link, useNavigate, useParams } from 'react-router';
import { mensagemErro, useNotificacoes } from '../../d5';
import { chaveTiposPostagem, consultaQuantidadePostagens, consultaTipo, excluirTipo } from './api';
import { Etiqueta } from './Etiqueta';
import { CAMINHO_TIPOS, Voltar } from './Voltar';

/** Confirmação da exclusão, com a quantidade de postagens que usam o tipo (RN006). */
export function ExclusaoTipo() {
  const { id = '' } = useParams();
  const navegar = useNavigate();
  const clienteConsultas = useQueryClient();
  const { publicar } = useNotificacoes();
  const tipo = useQuery(consultaTipo(id));
  const quantidade = useQuery(consultaQuantidadePostagens(id));

  const excluir = useMutation({
    mutationFn: () => excluirTipo(id),
    onSuccess: async () => {
      publicar('sucesso', `Tipo "${tipo.data?.nome}" excluído.`, 1);
      navegar(CAMINHO_TIPOS);
      clienteConsultas.removeQueries({ queryKey: [...chaveTiposPostagem, 'tipo', id] });
      await clienteConsultas.invalidateQueries({ queryKey: chaveTiposPostagem });
    },
    onError: (erro) => publicar('erro', mensagemErro(erro)),
  });

  const erro = tipo.error ?? quantidade.error;

  return (
    <div>
      <Voltar />
      <h1 className="h3 mb-1">Excluir tipo de postagem</h1>
      <p className="text-secondary mb-4">
        As postagens já publicadas continuam na sala, com o último nome e a última cor do tipo e a
        indicação "tipo excluído". O nome continua reservado: nenhum tipo novo poderá usá-lo.
      </p>
      {(tipo.isPending || quantidade.isPending) && !erro && <Spinner animation="border" role="status" />}
      {erro && <Alert variant="danger">{mensagemErro(erro)}</Alert>}
      {tipo.data && quantidade.data !== undefined && (
        <Card className="shadow-sm" style={{ maxWidth: '36rem' }}>
          <Card.Body>
            <p>
              Tem certeza que quer excluir o tipo <Etiqueta nome={tipo.data.nome} cor={tipo.data.cor} />?
            </p>
            <p>
              {quantidade.data === 1
                ? '1 postagem usa este tipo.'
                : `${quantidade.data} postagens usam este tipo.`}
            </p>
            <div className="d-flex gap-2">
              <Button variant="danger" disabled={excluir.isPending} onClick={() => excluir.mutate()}>
                Sim, excluir
              </Button>
              <Link to={CAMINHO_TIPOS} className="btn btn-outline-secondary">
                Cancelar
              </Link>
            </div>
          </Card.Body>
        </Card>
      )}
    </div>
  );
}
