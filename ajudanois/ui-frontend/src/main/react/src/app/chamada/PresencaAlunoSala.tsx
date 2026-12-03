import { useSuspenseQuery } from '@tanstack/react-query';
import { consultaMinhaPresenca } from './api';
import { CartaoPresenca } from './CartaoPresenca';

/** A presença do aluno na sala, na aba "Presença" (RN009). */
export function PresencaAlunoSala({ sala }: { sala: string }) {
  const { data } = useSuspenseQuery(consultaMinhaPresenca(sala));
  return <CartaoPresenca presenca={data} />;
}
