import { useSuspenseQuery } from '@tanstack/react-query';
import { Card } from 'react-bootstrap';
import { consultaComentariosPostagem } from './api';
import { PainelConversa } from './PainelConversa';

interface Props {
  sala: string;
  postagem: string;
}

/** RN003 da F07: os comentários da postagem, na página dela (F06). */
export function ComentariosPostagem({ sala, postagem }: Props) {
  const { data: conversa } = useSuspenseQuery(consultaComentariosPostagem(sala, postagem));
  return (
    <Card className="shadow-sm mt-3">
      <Card.Body>
        <h2 className="h6 mb-3">Comentários</h2>
        <PainelConversa key={conversa.identificador} conversa={conversa} />
      </Card.Body>
    </Card>
  );
}
