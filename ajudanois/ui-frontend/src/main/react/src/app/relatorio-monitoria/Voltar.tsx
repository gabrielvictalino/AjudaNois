import { Link, useSearchParams } from 'react-router';
import { caminhoPesquisa } from './api';

/** Volta para a lista de relatórios, ou para a aba "Relatórios" da sala de onde a pessoa veio. */
export function Voltar() {
  const [parametros] = useSearchParams();
  const sala = parametros.get('sala');
  return (
    <Link to={caminhoPesquisa(sala)} className="btn btn-link px-0 mb-3">
      ← {sala ? 'Relatórios da sala' : 'Relatórios de monitoria'}
    </Link>
  );
}
