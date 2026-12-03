import { Link } from 'react-router';
import { CAMINHO_CONVERSAS } from './api';

interface Props {
  para?: string;
  rotulo?: string;
}

/** Caminho de volta das páginas da F07; por padrão, para "Mensagens". */
export function Voltar({ para = CAMINHO_CONVERSAS, rotulo = 'Mensagens' }: Props) {
  return (
    <Link to={para} className="btn btn-link px-0 mb-3">
      ← {rotulo}
    </Link>
  );
}
