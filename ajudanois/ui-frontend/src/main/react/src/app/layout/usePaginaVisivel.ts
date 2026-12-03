import { useAutenticacao } from '../../d5';
import { papeisDe, podeVer, type Pagina } from '../navegacao';

/** Alguma ação além de ler (buscar e visualizar só leem). */
function podeAlterar(autorizacoes: object | undefined): boolean {
  return Object.entries(autorizacoes ?? {}).some(
    ([acao, pode]) => pode === true && acao !== 'buscar' && acao !== 'visualizar',
  );
}

/**
 * Regra de quem vê cada página, usada pelo menu lateral e pelos atalhos do Início: cada pessoa
 * vê só o que pode alterar. Página com agregado aparece com a autorização buscar dele (skill
 * desenvolver-frontend); página de gestão, só para quem altera o agregado, não para quem só lê;
 * página ainda sem agregado, pelo papel.
 */
export function usePaginaVisivel(): (pagina: Pagina) => boolean {
  const { autorizacoes, autorizacoesDe } = useAutenticacao();
  const papeis = papeisDe(autorizacoes);
  return (pagina) => {
    if (!pagina.agregado) {
      return podeVer(papeis, pagina.papeis);
    }
    const doAgregado = autorizacoesDe(pagina.agregado);
    if (pagina.gestao) {
      return podeAlterar(doAgregado);
    }
    return doAgregado?.buscar === true;
  };
}
