import { Link } from 'react-router';
import { CAMINHO_SALAS } from './api';

interface Props {
  para?: string;
  rotulo?: string;
}

/** Caminho de volta de cada página da F04; por padrão, para "Minhas salas". */
export function Voltar({ para = CAMINHO_SALAS, rotulo = 'Minhas salas' }: Props) {
  return (
    <Link to={para} className="btn btn-link px-0 mb-3">
      ← {rotulo}
    </Link>
  );
}
