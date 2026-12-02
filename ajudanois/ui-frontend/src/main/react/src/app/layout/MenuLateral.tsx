import { Nav } from 'react-bootstrap';
import { NavLink } from 'react-router';
import { MENU, podeVer, type Papel } from '../navegacao';

interface Props {
  papeis: Papel[];
  aoNavegar?: () => void;
}

/** Menu lateral: cada item é um botão que leva a uma página própria, conforme o papel. */
export function MenuLateral({ papeis, aoNavegar }: Props) {
  return (
    <Nav className="flex-column gap-1" as="nav" aria-label="Menu principal">
      <Nav.Link as={NavLink} to="/inicio" onClick={aoNavegar} className="menu-item">
        Início
      </Nav.Link>
      {MENU.map((secao) => {
        const paginas = secao.paginas.filter((pagina) => podeVer(papeis, pagina.papeis));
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
