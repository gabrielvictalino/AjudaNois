import { useQuery } from '@tanstack/react-query';
import { Alert, Spinner } from 'react-bootstrap';
import { mensagemErro } from '../../d5';
import { consultaTipos, type Pesquisa } from './api';
import { TabelaTipos, type Acao } from './TabelaTipos';
import { Voltar } from './Voltar';

interface Props {
  titulo: string;
  explicacao: string;
  pesquisa: Pesquisa;
  acoes: Acao[];
}

/** Página de uma lista de tipos (ativos, desativados, todos ou para escolher um e agir). */
export function ListaTipos({ titulo, explicacao, pesquisa, acoes }: Props) {
  const consulta = useQuery(consultaTipos(pesquisa));

  return (
    <div>
      <h1 className="h3 mb-1">{titulo}</h1>
      <p className="text-secondary mb-4">{explicacao}</p>
      {consulta.isPending && <Spinner animation="border" role="status" />}
      {consulta.isError && <Alert variant="danger">{mensagemErro(consulta.error)}</Alert>}
      {consulta.data && <TabelaTipos tipos={consulta.data} acoes={acoes} />}
      <Voltar />
    </div>
  );
}
