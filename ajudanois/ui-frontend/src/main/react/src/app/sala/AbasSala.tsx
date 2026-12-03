import { useQuery } from '@tanstack/react-query';
import { Nav } from 'react-bootstrap';
import { NavLink } from 'react-router';
import { useAutenticacao } from '../../d5';
import { ABAS_SALA, papeisDe, podeVer, type AbaSala } from '../navegacao';
import { consultaSala } from './api';

interface Props {
  sala: string;
}

/** Abas da página da sala. Cada aba é um link para uma página própria, com o id da sala. */
export function AbasSala({ sala }: Props) {
  const { autorizacoes } = useAutenticacao();
  const papeis = papeisDe(autorizacoes);
  // Cada um vê só as abas em que mexe (regra `naSala` de cada aba).
  const dados = useQuery(consultaSala(sala)).data;
  const visivel = (aba: AbaSala) =>
    podeVer(papeis, aba.papeis) && (!aba.naSala || (!!dados && aba.naSala(dados)));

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
      {ABAS_SALA.filter(visivel).map((aba) => (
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
