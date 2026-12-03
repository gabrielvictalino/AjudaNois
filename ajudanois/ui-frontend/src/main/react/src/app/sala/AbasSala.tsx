import { Nav } from 'react-bootstrap';
import { NavLink } from 'react-router';
import { useAutenticacao } from '../../d5';
import { ABAS_SALA, papeisDe, podeVer } from '../navegacao';

interface Props {
  sala: string;
}

/** Abas da página da sala. Cada aba é um link para uma página própria, com o id da sala. */
export function AbasSala({ sala }: Props) {
  const { autorizacoes } = useAutenticacao();
  const papeis = papeisDe(autorizacoes);

  return (
    <Nav
      variant="tabs"
      className="mb-4 flex-nowrap"
      style={{ overflowX: 'auto', overflowY: 'hidden' }}
      as="nav"
      aria-label="Abas da sala"
    >
      <Nav.Item>
        <Nav.Link
          as={NavLink}
          to={`/administrativo/sala/${encodeURIComponent(sala)}/visualizacao`}
          end
        >
          Visão geral
        </Nav.Link>
      </Nav.Item>
      {ABAS_SALA.filter((aba) => podeVer(papeis, aba.papeis)).map((aba) => (
        <Nav.Item key={aba.caminho}>
          <Nav.Link
            as={NavLink}
            to={`${aba.caminho}?sala=${encodeURIComponent(sala)}`}
            className="text-nowrap"
          >
            {aba.rotulo}
          </Nav.Link>
        </Nav.Item>
      ))}
    </Nav>
  );
}
