import { useSuspenseQuery } from '@tanstack/react-query';
import { Alert } from 'react-bootstrap';
import { Link } from 'react-router';
import { caminhoChamada, caminhoPresencaSala, consultaChamadasAbertas } from './api';

/**
 * Aviso no mural da sala (F06) com as chamadas abertas da F11, cada uma com o link para a página
 * da chamada. O aluno vê as chamadas em que ainda pode marcar presença; a equipe, as abertas.
 */
export function ChamadasNoMural({ sala, aluno }: { sala: string; aluno: boolean }) {
  const { data: chamadas } = useSuspenseQuery(consultaChamadasAbertas(sala, aluno));
  if (chamadas.length === 0) {
    return null;
  }
  return (
    <Alert variant="info" className="d-flex flex-wrap align-items-center gap-2">
      <span>{aluno ? 'Chamada aberta para marcar presença:' : 'Chamada aberta na sala:'}</span>
      {chamadas.map((chamada) => (
        <Link
          key={chamada.identificador}
          to={caminhoChamada(chamada.identificador)}
          className="fw-semibold"
        >
          {chamada.titulo}
        </Link>
      ))}
      <Link to={caminhoPresencaSala(sala)} className="ms-auto">
        Ver presença
      </Link>
    </Alert>
  );
}
