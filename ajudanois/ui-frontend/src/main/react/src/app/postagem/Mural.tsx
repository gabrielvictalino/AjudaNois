import { useQuery, useSuspenseQuery } from '@tanstack/react-query';
import { Card, Form } from 'react-bootstrap';
import { Link, useSearchParams, type LoaderFunctionArgs } from 'react-router';
import { clienteConsultas } from '../../d5';
import { CartaoAtividade } from '../atividade/CartaoAtividade';
import { consultaAtividadesDaSala } from '../atividade/api';
import { AvaliacaoNoMural } from '../avaliacao/AvaliacaoNoMural';
import { consultaAvaliacaoNoMural } from '../avaliacao/api';
import { CartaoChamada } from '../chamada/CartaoChamada';
import { consultaChamadasNoMural } from '../chamada/api';
import { CabecalhoSala } from '../sala/CabecalhoSala';
import { consultaSala } from '../sala/api';
import { consultaTipos, type TipoSistema } from '../tipo-postagem/api';
import { caminhoNovaPostagem, consultaMural, type PostagemResumo } from './api';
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
 * Aba "Mural" da sala (F06): os comunicados fixados primeiro (RN010) e, depois, tudo da postagem
 * mais recente para a mais antiga, inclusive as chamadas, a avaliação e as atividades. O filtro por tipo fica no início, guardado na URL, e vale para todos os cartões (RN013).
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
        const cartao = (postagem: PostagemResumo) => (
          <CartaoPostagem
            key={postagem.identificador}
            postagem={postagem}
            equipe={equipe}
            chamada={chamadaDaAula(postagem.identificador)}
            abreChamada={publica}
          />
        );
        const fixados = postagens.filter((postagem) => postagem.fixado);
        /** O convite ao professor para postar a avaliação, que ainda não é uma postagem. */
        const convite = mostra('AVALIACAO') && !!avaliacao && !avaliacao.identificador;
        /** O que não está fixado, do mais recente para o mais antigo, pelo momento da publicação. */
        const itens = [
          ...postagens
            .filter((postagem) => !postagem.fixado)
            .map((postagem) => ({ momento: postagem.publicadaEm, cartao: cartao(postagem) })),
          ...(mostra('CHAMADA') ? chamadas : []).map((chamada) => ({
            momento: chamada.abertaEm,
            cartao: (
              <CartaoChamada
                key={`chamada-${chamada.identificador}`}
                sala={sala}
                aluno={!equipe}
                chamada={chamada}
              />
            ),
          })),
          ...(mostra('AVALIACAO') && avaliacao?.identificador
            ? [
                {
                  momento: avaliacao.postadaEm,
                  cartao: <AvaliacaoNoMural key="avaliacao" sala={sala} aluno={!equipe} />,
                },
              ]
            : []),
          ...(mostra('ATIVIDADE') ? atividades.atividades : []).map((atividade) => ({
            momento: atividade.publicadaEm,
            cartao: (
              <CartaoAtividade
                key={`atividade-${atividade.identificador}`}
                sala={sala}
                dados={atividades}
                atividade={atividade}
              />
            ),
          })),
        ].sort((a, b) => (a.momento === b.momento ? 0 : a.momento < b.momento ? 1 : -1));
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
            {fixados.map(cartao)}
            {convite && <AvaliacaoNoMural sala={sala} aluno={!equipe} />}
            {itens.map((item) => item.cartao)}
            {fixados.length + itens.length === 0 && !(tipo && convite) && (
              <p className="text-secondary">
                {tipo
                  ? 'Nenhuma postagem deste tipo no mural.'
                  : 'Nenhuma postagem no mural ainda.'}
              </p>
            )}
          </div>
        );
      }}
    </CabecalhoSala>
  );
}
