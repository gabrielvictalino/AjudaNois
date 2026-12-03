import { useSuspenseQuery } from '@tanstack/react-query';
import { Card, Table } from 'react-bootstrap';
import { Link, useSearchParams, type LoaderFunctionArgs } from 'react-router';
import { clienteConsultas } from '../../d5';
import { CabecalhoSala } from '../sala/CabecalhoSala';
import { consultaSala } from '../sala/api';
import { BadgeSituacaoEntrega } from './BadgeSituacaoEntrega';
import {
  caminhoAcompanhamento,
  caminhoAtividade,
  caminhoEntrega,
  caminhoEntregar,
  caminhoNovaAtividade,
  consultaAtividadesDaSala,
  formatarMomento,
  formatarNota,
  formatarNumero,
  type ResumoAtividade,
} from './api';

export async function loader({ request }: LoaderFunctionArgs) {
  const sala = new URL(request.url).searchParams.get('sala') ?? '';
  await clienteConsultas.ensureQueryData(consultaSala(sala));
  return clienteConsultas.ensureQueryData(consultaAtividadesDaSala(sala));
}

/**
 * Aba "Atividades" da sala (F05). Quem gerencia vê as atividades com as entregas e publica novas
 * (RN001 e RN012); o aluno vê a própria situação e a nota em cada uma (RN013 e RN014).
 */
export function AtividadesSala() {
  const [parametros] = useSearchParams();
  const sala = parametros.get('sala') ?? '';
  return <CabecalhoSala id={sala}>{() => <ListaAtividades sala={sala} />}</CabecalhoSala>;
}

function ListaAtividades({ sala }: { sala: string }) {
  const { data } = useSuspenseQuery(consultaAtividadesDaSala(sala));
  return (
    <div>
      <div className="d-flex flex-wrap justify-content-between align-items-start gap-3 mb-3">
        <div>
          <h2 className="h5 mb-1">Atividades</h2>
          <p className="text-secondary mb-0">
            {data.gerencia
              ? 'Publique atividades com questões e pontos, e acompanhe as entregas dos alunos.'
              : 'As atividades da sala, com o prazo, a sua situação e a nota.'}
          </p>
        </div>
        {data.podePublicar && (
          <Link to={caminhoNovaAtividade(sala)} className="btn btn-primary">
            Nova atividade
          </Link>
        )}
      </div>
      <Card className="shadow-sm">
        {data.atividades.length === 0 ? (
          <Card.Body className="text-secondary">Nenhuma atividade publicada nesta sala ainda.</Card.Body>
        ) : data.gerencia ? (
          <TabelaEquipe atividades={data.atividades} alunos={data.alunos} />
        ) : (
          <TabelaAluno atividades={data.atividades} />
        )}
      </Card>
    </div>
  );
}

function TabelaEquipe({ atividades, alunos }: { atividades: ResumoAtividade[]; alunos: number }) {
  return (
    <Table hover responsive className="align-middle mb-0">
      <thead className="table-light">
        <tr>
          <th>Atividade</th>
          <th>Prazo</th>
          <th>Pontos</th>
          <th>Entregas</th>
          <th>A corrigir</th>
          <th className="text-end">Ações</th>
        </tr>
      </thead>
      <tbody>
        {atividades.map((atividade) => (
          <tr key={atividade.identificador}>
            <td>
              <Link to={caminhoAtividade(atividade.identificador)}>{atividade.titulo}</Link>
              <div className="small text-secondary">
                {atividade.quantidadeQuestoes}{' '}
                {atividade.quantidadeQuestoes === 1 ? 'questão' : 'questões'}
                {atividade.correcaoAutomatica && ' · correção automática'}
              </div>
            </td>
            <td>
              {formatarMomento(atividade.prazo)}
              {atividade.prazoTerminou && <div className="small text-secondary">Prazo encerrado</div>}
            </td>
            <td>{formatarNumero(atividade.totalPontos)}</td>
            <td>
              {atividade.entregas} de {alunos}
            </td>
            <td>{atividade.aguardandoCorrecao}</td>
            <td className="text-end">
              <Link
                to={caminhoAcompanhamento(atividade.identificador)}
                className="btn btn-sm btn-outline-primary"
              >
                Acompanhar entregas
              </Link>
            </td>
          </tr>
        ))}
      </tbody>
    </Table>
  );
}

function TabelaAluno({ atividades }: { atividades: ResumoAtividade[] }) {
  return (
    <Table hover responsive className="align-middle mb-0">
      <thead className="table-light">
        <tr>
          <th>Atividade</th>
          <th>Prazo</th>
          <th>Situação</th>
          <th>Nota</th>
          <th className="text-end">Ações</th>
        </tr>
      </thead>
      <tbody>
        {atividades.map((atividade) => {
          const entrega = atividade.minhaEntrega;
          return (
            <tr key={atividade.identificador}>
              <td>
                <Link to={caminhoAtividade(atividade.identificador)}>{atividade.titulo}</Link>
                <div className="small text-secondary">
                  {formatarNumero(atividade.totalPontos)} pontos
                </div>
              </td>
              <td>{formatarMomento(atividade.prazo)}</td>
              <td>
                {atividade.minhaSituacao && (
                  <BadgeSituacaoEntrega
                    situacao={atividade.minhaSituacao}
                    atrasada={entrega?.atrasada ?? false}
                  />
                )}
              </td>
              <td>{entrega?.nota ? formatarNota(entrega.nota.valor) : '—'}</td>
              <td className="text-end">
                {entrega ? (
                  <Link
                    to={caminhoEntrega(entrega.identificador)}
                    className="btn btn-sm btn-outline-primary"
                  >
                    Ver entrega
                  </Link>
                ) : atividade.recebeEntregas ? (
                  <Link
                    to={caminhoEntregar(atividade.identificador)}
                    className="btn btn-sm btn-primary"
                  >
                    Responder
                  </Link>
                ) : (
                  <Link
                    to={caminhoAtividade(atividade.identificador)}
                    className="btn btn-sm btn-outline-secondary"
                  >
                    Ver atividade
                  </Link>
                )}
              </td>
            </tr>
          );
        })}
      </tbody>
    </Table>
  );
}
