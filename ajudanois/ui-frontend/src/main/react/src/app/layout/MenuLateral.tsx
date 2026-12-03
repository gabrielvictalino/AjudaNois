import { Nav } from 'react-bootstrap';
import { NavLink } from 'react-router';
import { useAutenticacao } from '../../d5';
import { MENU, podeVer, type Pagina, type Papel } from '../navegacao';

interface Props {
  papeis: Papel[];
  aoNavegar?: () => void;
}

/** Alguma ação além de ler (buscar e visualizar só leem). */
function podeAlterar(autorizacoes: object | undefined): boolean {
  return Object.entries(autorizacoes ?? {}).some(
    ([acao, pode]) => pode === true && acao !== 'buscar' && acao !== 'visualizar',
  );
}

/** Menu lateral: cada item leva a uma página própria, conforme as autorizações de quem está logado. */
export function MenuLateral({ papeis, aoNavegar }: Props) {
  const { autorizacoesDe } = useAutenticacao();
  // Página com agregado: aparece com a autorização buscar dele (skill desenvolver-frontend);
  // página de gestão: só para quem altera o agregado, não para quem só lê;
  // página ainda sem agregado: aparece pelo papel.
  const visivel = (pagina: Pagina) => {
    if (!pagina.agregado) {
      return podeVer(papeis, pagina.papeis);
    }
    const autorizacoes = autorizacoesDe(pagina.agregado);
    if (pagina.gestao) {
      return podeAlterar(autorizacoes);
    }
    return autorizacoes?.buscar === true;
  };

  return (
    <Nav className="flex-column gap-1" as="nav" aria-label="Menu principal">
      <Nav.Link as={NavLink} to="/inicio" onClick={aoNavegar} className="menu-item">
        Início
      </Nav.Link>
      {MENU.map((secao) => {
        const paginas = secao.paginas.filter(visivel);
        if (paginas.length === 0) {
          return null;
        }
        return (
          <div key={secao.titulo} className="mt-3">
            <div className="menu-secao">{secao.titulo}</div>
            {paginas.map((pagina) => (
              <Nav.Link
                key={pagina.caminho}
                as={NavLink}
                to={pagina.caminho}
                onClick={aoNavegar}
                className="menu-item"
              >
                {pagina.rotulo}
              </Nav.Link>
            ))}
          </div>
        );
      })}
    </Nav>
  );
}
