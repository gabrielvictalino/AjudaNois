import { useQuery, useSuspenseQuery } from '@tanstack/react-query';
import { Card, Form } from 'react-bootstrap';
import { Link, useSearchParams, type LoaderFunctionArgs } from 'react-router';
import { clienteConsultas } from '../../d5';
import { AtividadesNoMural } from '../atividade/AtividadesNoMural';
import { consultaAtividadesDaSala } from '../atividade/api';
import { AvaliacaoNoMural } from '../avaliacao/AvaliacaoNoMural';
import { consultaAvaliacaoNoMural } from '../avaliacao/api';
import { ChamadasNoMural } from '../chamada/ChamadasNoMural';
import { consultaChamadasNoMural } from '../chamada/api';
import { CabecalhoSala } from '../sala/CabecalhoSala';
import { consultaSala } from '../sala/api';
import { consultaTipos, type TipoSistema } from '../tipo-postagem/api';
import { caminhoNovaPostagem, consultaMural } from './api';
import { CartaoPostagem } from './CartaoPostagem';

export const loader = ({ request }: LoaderFunctionArgs) => {
  const parametros = new URL(request.url).searchParams;
  const sala = parametros.get('sala') ?? '';
  return Promise.all([
    clienteConsultas
      .ensureQueryData(consultaSala(sala))
      .then((dados) =>
        Promise.all([
          clienteConsultas.ensureQueryData(consultaChamadasNoMural(sala)),
          clienteConsultas.ensureQueryData(consultaAtividadesDaSala(sala)),
          leAvaliacao(dados.papel) &&
            clienteConsultas.ensureQueryData(
              consultaAvaliacaoNoMural(sala, dados.papel === 'ALUNO'),
            ),
        ]),
      ),
    clienteConsultas.ensureQueryData(consultaMural(sala, parametros.get('tipo') ?? undefined)),
    clienteConsultas.ensureQueryData(consultaTipos()),
  ]);
};

/** O cartão da avaliação (F13) aparece ao aluno e a quem lê as avaliações; o monitor não o vê. */
const leAvaliacao = (papel: string) => papel !== 'MONITOR';

/**
 * Aba "Mural" da sala (F06): as postagens com os comunicados fixados primeiro e, depois, as mais
 * recentes. O filtro por tipo fica no início, guardado na URL, e vale para todos os cartões (RN013).
 * A equipe da sala publica pela página de nova postagem.
 */
export function Mural() {
  const [parametros, setParametros] = useSearchParams();
  const sala = parametros.get('sala') ?? '';
  const tipo = parametros.get('tipo') ?? '';
  const { data: postagens } = useSuspenseQuery(consultaMural(sala, tipo || undefined));
  const { data: tipos } = useSuspenseQuery(consultaTipos());
  const { data: chamadas } = useSuspenseQuery(consultaChamadasNoMural(sala));
  const { data: atividades } = useSuspenseQuery(consultaAtividadesDaSala(sala));
  const { data: dadosSala } = useSuspenseQuery(consultaSala(sala));
  const { data: avaliacao } = useQuery({
    ...consultaAvaliacaoNoMural(sala, dadosSala.papel === 'ALUNO'),
    enabled: leAvaliacao(dadosSala.papel),
  });
  const sistema = tipos.find((opcao) => opcao.identificador === tipo)?.sistema;
  /** O filtro vale também para os cartões de chamada, avaliação e atividade. */
  const mostra = (doCartao: TipoSistema) => !tipo || sistema === doCartao;
  /** Sem filtro, o convite para postar a avaliação, que ainda não existe, não conta como postagem. */
  const temCartao =
    (mostra('CHAMADA') && chamadas.length > 0) ||
    (mostra('AVALIACAO') && !!avaliacao && (!!tipo || !!avaliacao.identificador)) ||
    (mostra('ATIVIDADE') && atividades.atividades.length > 0);
  /** A chamada mais recente ligada a cada aula (F11, RN003); a lista já vem da mais nova. */
  const chamadaDaAula = (aula: string) =>
    chamadas.find((chamada) => chamada.aula === aula && chamada.situacao !== 'CANCELADA');

  const filtrar = (novoTipo: string) => {
    const novos = new URLSearchParams(parametros);
    if (novoTipo) {
      novos.set('tipo', novoTipo);
    } else {
      novos.delete('tipo');
    }
    setParametros(novos);
  };

  return (
    <CabecalhoSala id={sala}>
      {(dados) => {
        const equipe = dados.papel !== 'ALUNO';
        const publica = equipe && dados.situacao === 'ATIVA';
        return (
          <div>
            <div className="d-flex flex-wrap justify-content-between align-items-end gap-3 mb-3">
              <div>
                <h2 className="h4 mb-1">Mural</h2>
                <p className="text-secondary mb-0">
                  Aulas, comunicados, materiais e outras postagens da sala.
                </p>
              </div>
              {publica && (
                <Link to={caminhoNovaPostagem(sala)} className="btn btn-primary">
                  Nova postagem
                </Link>
              )}
            </div>
            <Card className="shadow-sm mb-3">
              <Card.Body className="py-2">
                <Form.Group controlId="mural-tipo" className="d-flex align-items-center gap-2">
                  <Form.Label className="mb-0 text-nowrap">Filtrar por tipo</Form.Label>
                  <Form.Select
                    value={tipo}
                    onChange={(evento) => filtrar(evento.target.value)}
                    style={{ maxWidth: '20rem' }}
                  >
                    <option value="">Todos os tipos</option>
                    {tipos.map((opcao) => (
                      <option key={opcao.identificador} value={opcao.identificador}>
                        {opcao.nome}
                      </option>
                    ))}
                  </Form.Select>
                </Form.Group>
              </Card.Body>
            </Card>
            {mostra('CHAMADA') && <ChamadasNoMural sala={sala} aluno={!equipe} />}
            {mostra('AVALIACAO') && leAvaliacao(dados.papel) && (
              <AvaliacaoNoMural sala={sala} aluno={!equipe} />
            )}
            {mostra('ATIVIDADE') && <AtividadesNoMural sala={sala} />}
            {postagens.length === 0 && !temCartao ? (
              <p className="text-secondary">
                {tipo
                  ? 'Nenhuma postagem deste tipo no mural.'
                  : 'Nenhuma postagem no mural ainda.'}
              </p>
            ) : (
              postagens.map((postagem) => (
                <CartaoPostagem
                  key={postagem.identificador}
                  postagem={postagem}
                  equipe={equipe}
                  chamada={chamadaDaAula(postagem.identificador)}
                  abreChamada={publica}
                />
              ))
            )}
          </div>
        );
      }}
    </CabecalhoSala>
  );
}
