import { Link } from 'react-router';

interface Props {
  para: string;
  rotulo: string;
}

export function Voltar({ para, rotulo }: Props) {
  return (
    <Link to={para} className="btn btn-link px-0 mb-3">
      ← {rotulo}
    </Link>
  );
}
