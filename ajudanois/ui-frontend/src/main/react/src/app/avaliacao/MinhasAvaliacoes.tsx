import { useMutation, useQueryClient, useSuspenseQuery } from '@tanstack/react-query';
import { Button, Card, Table } from 'react-bootstrap';
import { Link } from 'react-router';
import { clienteConsultas, mensagemErro, useNotificacoes } from '../../d5';
import {
  caminhoAlteracaoAvulsa,
  caminhoExclusaoAvulsa,
  caminhoResposta,
  chaveAvaliacoes,
  consultaMinhas,
  formatarDataHora,
  ocultarAvaliacao,
  ocultarResposta,
  type MinhaAvaliacao,
} from './api';
import { BadgeSituacaoAvaliacao } from './BadgeSituacaoAvaliacao';
import { Estrelas } from './Estrelas';

export const loader = () => clienteConsultas.ensureQueryData(consultaMinhas);

const chave = (avaliacao: MinhaAvaliacao) =>
  `${avaliacao.tipo}-${avaliacao.identificador}-${avaliacao.monitor.email}`;

/**
 * Página "Ver avaliações anônimas" do aluno (F13, RN011): as avaliações que ele enviou, avulsas e
 * respostas, com editar, excluir e ocultar.
 */
export function MinhasAvaliacoes() {
  const { data: avaliacoes } = useSuspenseQuery(consultaMinhas);
  const cliente = useQueryClient();
  const { publicar } = useNotificacoes();
  const ocultar = useMutation({
    mutationFn: (avaliacao: MinhaAvaliacao) =>
      avaliacao.tipo === 'AVULSA'
        ? ocultarAvaliacao(avaliacao.identificador)
        : ocultarResposta(avaliacao.identificador, avaliacao.monitor.email),
    onSuccess: async () => {
      publicar('sucesso', 'Avaliação ocultada da sua lista.');
      await cliente.invalidateQueries({ queryKey: chaveAvaliacoes });
    },
    onError: (erro) => publicar('erro', mensagemErro(erro)),
  });

  const confirmarOcultar = (avaliacao: MinhaAvaliacao) => {
    if (
      window.confirm(
        'Tem certeza que quer ocultar esta avaliação? Ela some da sua lista e você não poderá vê-la de novo. O professor e a coordenação continuam vendo.',
      )
    ) {
      ocultar.mutate(avaliacao);
    }
  };

  return (
    <div>
      <div className="mb-4">
        <h1 className="h3 mb-1">Minhas avaliações anônimas</h1>
        <p className="text-secondary mb-0">
          As avaliações que você enviou sobre os monitores. Quem lê vê só “Aluno anônimo”. Para avaliar,
          use a aba “Avaliar” da sala.
        </p>
      </div>
      <Card className="shadow-sm">
        <Card.Body className="p-0">
          {avaliacoes.length === 0 && (
            <p className="text-secondary p-4 mb-0">Você não tem avaliações para mostrar.</p>
          )}
          {avaliacoes.length > 0 && (
            <Table responsive hover className="align-middle mb-0">
              <thead className="table-light">
                <tr>
                  <th>Avaliação</th>
                  <th>Sala e monitor</th>
                  <th>Enviada em</th>
                  <th>Situação</th>
                  <th className="text-end">Ações</th>
                </tr>
              </thead>
              <tbody>
                {avaliacoes.map((avaliacao) => {
                  const avulsa = avaliacao.tipo === 'AVULSA';
                  return (
                    <tr key={chave(avaliacao)}>
                      <td style={{ maxWidth: '24rem' }}>
                        <div className="small text-secondary">
                          {avulsa ? 'Avaliação avulsa' : `Resposta a “${avaliacao.titulo}”`}
                        </div>
                        {avaliacao.estrelas !== null && <Estrelas quantidade={avaliacao.estrelas} />}
                        <div className="text-truncate">{avaliacao.texto}</div>
                      </td>
                      <td>
                        {avaliacao.salaNome}
                        <div className="small text-secondary">Monitor: {avaliacao.monitor.nome}</div>
                      </td>
                      <td className="text-nowrap">{formatarDataHora(avaliacao.enviadaEm)}</td>
                      <td>
                        <BadgeSituacaoAvaliacao situacao={avaliacao.situacao} />
                        {avaliacao.alteradaEm && (
                          <div className="small text-secondary">{formatarDataHora(avaliacao.alteradaEm)}</div>
                        )}
                      </td>
                      <td>
                        <div className="d-flex justify-content-end flex-wrap gap-2">
                          {avaliacao.podeEditar && (
                            <Link
                              to={avulsa ? caminhoAlteracaoAvulsa(avaliacao.identificador) : caminhoResposta(avaliacao.identificador)}
                              className="btn btn-sm btn-outline-primary"
                            >
                              Editar
                            </Link>
                          )}
                          {avaliacao.podeExcluir && (
                            <Link
                              to={avulsa ? caminhoExclusaoAvulsa(avaliacao.identificador) : caminhoResposta(avaliacao.identificador)}
                              className="btn btn-sm btn-outline-danger"
                            >
                              Excluir
                            </Link>
                          )}
                          <Button
                            size="sm"
                            variant="outline-secondary"
                            disabled={ocultar.isPending}
                            onClick={() => confirmarOcultar(avaliacao)}
                          >
                            Ocultar
                          </Button>
                        </div>
                      </td>
                    </tr>
                  );
                })}
              </tbody>
            </Table>
          )}
        </Card.Body>
      </Card>
    </div>
  );
}
