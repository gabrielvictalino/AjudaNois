import { Link } from 'react-router';

/** Caminho de volta das páginas da F05. */
export function Voltar({ para, rotulo }: { para: string; rotulo: string }) {
  return (
    <Link to={para} className="btn btn-link px-0 mb-3">
      ← {rotulo}
    </Link>
  );
}
