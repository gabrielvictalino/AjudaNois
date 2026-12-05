import { useQuery } from '@tanstack/react-query';
import { useState } from 'react';
import { Alert, Button, Card, Spinner } from 'react-bootstrap';
import { mensagemErro } from '../../d5';
import { consultaComentariosPostagem } from './api';
import { PainelConversa } from './PainelConversa';

/**
 * Referência dos comentários de cada postagem do mural. Comunicados, materiais, aulas e os demais
 * tipos (F06) usam o próprio identificador; atividade, chamada e avaliação, que têm identificadores
 * próprios, levam um prefixo para não se confundirem com eles.
 */
export const referenciaComentarios = {
  postagem: (id: string) => id,
  atividade: (id: string) => `atividade-${id}`,
  chamada: (id: string) => `chamada-${id}`,
  avaliacao: (id: string) => `avaliacao-${id}`,
};

interface Props {
  sala: string;
  postagem: string;
}

/**
 * RN003 da F07: os comentários no rodapé do cartão do mural. Só carregam quando abertos, para o
 * mural não abrir uma conversa por cartão.
 */
export function ComentariosNoCartao({ sala, postagem }: Props) {
  const [aberto, setAberto] = useState(false);
  return (
    <Card.Footer className="bg-body">
      <Button
        variant="link"
        size="sm"
        className="p-0 text-decoration-none"
        aria-expanded={aberto}
        onClick={() => setAberto(!aberto)}
      >
        {aberto ? 'Ocultar comentários' : 'Comentários'}
      </Button>
      {aberto && <Comentarios sala={sala} postagem={postagem} />}
    </Card.Footer>
  );
}

function Comentarios({ sala, postagem }: Props) {
  const { data, error, isPending } = useQuery(consultaComentariosPostagem(sala, postagem));
  if (isPending) {
    return (
      <div className="mt-2">
        <Spinner size="sm" /> <span className="small">Carregando os comentários…</span>
      </div>
    );
  }
  if (error) {
    return (
      <Alert variant="warning" className="mt-2 mb-0 small">
        {mensagemErro(error)}
      </Alert>
    );
  }
  return (
    <div className="mt-3">
      <PainelConversa key={data.identificador} conversa={data} />
    </div>
  );
}
