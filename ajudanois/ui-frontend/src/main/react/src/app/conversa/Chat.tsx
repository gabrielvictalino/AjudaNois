import { useSuspenseQuery } from '@tanstack/react-query';
import { consultaChatSala } from './api';
import { PainelConversa } from './PainelConversa';

/** RN004: as mensagens do chat da sala. */
export function Chat({ sala }: { sala: string }) {
  const { data: conversa } = useSuspenseQuery(consultaChatSala(sala));
  return <PainelConversa key={conversa.identificador} conversa={conversa} />;
}
