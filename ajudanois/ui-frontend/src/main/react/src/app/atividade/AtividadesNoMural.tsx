import { useSuspenseQuery } from '@tanstack/react-query';
import { Badge, Card } from 'react-bootstrap';
import { Link } from 'react-router';
import { consultaTipos } from '../tipo-postagem/api';
import { BadgeSituacaoEntrega } from './BadgeSituacaoEntrega';
import {
  caminhoAtividade,
  caminhoAtividades,
  caminhoEntregar,
  consultaAtividadesDaSala,
  descreverAtraso,
  formatarMomento,
  formatarNumero,
} from './api';

/**
 * Atividades abertas no mural da sala (F06): cada uma com a etiqueta do tipo "Atividade" (F01), o
 * prazo, as questões, o total de pontos e a regra de atraso. O aluno vê a própria situação e o
 * botão de responder; quem gerencia, quantos já entregaram.
 */
export function AtividadesNoMural({ sala }: { sala: string }) {
  const { data } = useSuspenseQuery(consultaAtividadesDaSala(sala));
  const { data: tipos } = useSuspenseQuery(consultaTipos());
  const tipo = tipos.find((opcao) => opcao.sistema === 'ATIVIDADE');
  const abertas = data.atividades.filter((atividade) => atividade.recebeEntregas);
  if (abertas.length === 0) {
    return null;
  }
  const cor = tipo?.cor ?? '#0d6efd';
  return (
    <>
      {abertas.map((atividade) => (
        <Card
          key={atividade.identificador}
          className="shadow-sm mb-3"
          style={{ borderLeft: `4px solid ${cor}` }}
        >
          <Card.Body>
            <div className="d-flex flex-wrap align-items-center gap-2 mb-1">
              <Badge style={{ backgroundColor: cor, color: tipo?.corTexto ?? '#fff' }} bg="">
                {tipo?.nome ?? 'Atividade'}
              </Badge>
              {atividade.minhaSituacao && (
                <BadgeSituacaoEntrega
                  situacao={atividade.minhaSituacao}
                  atrasada={atividade.minhaEntrega?.atrasada ?? false}
                />
              )}
            </div>
            <Link to={caminhoAtividade(atividade.identificador)} className="h5 d-block mb-1">
              {atividade.titulo}
            </Link>
            <p className="small text-secondary mb-2">
              Prazo {formatarMomento(atividade.prazo)} · {atividade.quantidadeQuestoes}{' '}
              {atividade.quantidadeQuestoes === 1 ? 'questão' : 'questões'} ·{' '}
              {formatarNumero(atividade.totalPontos)} pontos · {descreverAtraso(atividade.atraso)}
            </p>
            <div className="d-flex flex-wrap align-items-center gap-2">
              {data.gerencia ? (
                <span className="small">
                  {atividade.entregas} de {data.alunos} entregaram
                  {atividade.aguardandoCorrecao > 0 &&
                    ` · ${atividade.aguardandoCorrecao} aguardando correção`}
                </span>
              ) : (
                atividade.minhaSituacao === 'PENDENTE' && (
                  <Link to={caminhoEntregar(atividade.identificador)} className="btn btn-primary btn-sm">
                    Responder
                  </Link>
                )
              )}
              <Link to={caminhoAtividades(sala)} className="ms-auto small">
                Todas as atividades
              </Link>
            </div>
          </Card.Body>
        </Card>
      ))}
    </>
  );
}
