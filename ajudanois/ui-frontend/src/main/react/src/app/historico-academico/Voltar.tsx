import { Link } from 'react-router';

export const CAMINHO_HISTORICO = '/selecao/historico-academico/visualizacao';
export const CAMINHO_ENVIO = '/selecao/historico-academico/envio';
export const CAMINHO_CONFERENCIA = '/selecao/historico-academico/conferencia';

export function Voltar() {
  return (
    <Link to={CAMINHO_HISTORICO} className="btn btn-link px-0 mb-3">
      ← Histórico acadêmico
    </Link>
  );
}
