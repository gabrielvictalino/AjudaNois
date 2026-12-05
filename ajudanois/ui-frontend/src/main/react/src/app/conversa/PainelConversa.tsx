import { useMutation } from '@tanstack/react-query';
import { useEffect, useState } from 'react';
import { Alert, Card } from 'react-bootstrap';
import { useLocation } from 'react-router';
import { clienteConsultas, mensagemErro, useNotificacoes } from '../../d5';
import { Confirmacao } from '../usuario/Confirmacao';
import {
  chaveConversas,
  excluirMensagem,
  marcarComoLida,
  ocultarMensagem,
  type Conversa,
  type Mensagem,
} from './api';
import { CaixaEnvio } from './CaixaEnvio';
import { ItemMensagem } from './ItemMensagem';

type Pendente = { acao: 'excluir' | 'ocultar'; mensagem: Mensagem } | null;

/**
 * As mensagens da conversa em ordem cronológica (RN015), abrindo na primeira não lida, e a caixa de
 * envio, que some quando a conversa está somente para leitura (RN012).
 */
export function PainelConversa({ conversa }: { conversa: Conversa }) {
  const { publicar } = useNotificacoes();
  const { hash } = useLocation();
  const [resposta, setResposta] = useState<Mensagem | null>(null);
  const [pendente, setPendente] = useState<Pendente>(null);
  const [primeiraNaoLida] = useState(conversa.primeiraNaoLida);

  // RN009 e RN015: abrir a conversa marca como lidas as mensagens dos outros e leva à primeira nova.
  useEffect(() => {
    const alvo =
      (hash && document.getElementById(hash.slice(1))) ||
      document.getElementById(`mensagem-${conversa.primeiraNaoLida}`) ||
      document.getElementById(`mensagem-${conversa.mensagens.at(-1)?.identificador}`);
    alvo?.scrollIntoView?.({ block: 'center' });
    if (conversa.primeiraNaoLida) {
      void marcarComoLida(conversa.identificador)
        .then(() => clienteConsultas.invalidateQueries({ queryKey: [...chaveConversas, 'pesquisa'] }))
        .catch((erro) => publicar('erro', mensagemErro(erro)));
    }
    // Só ao abrir a conversa.
    // eslint-disable-next-line react-hooks/exhaustive-deps
  }, [conversa.identificador]);

  const acao = useMutation({
    mutationFn: ({ acao, mensagem }: NonNullable<Pendente>) =>
      acao === 'excluir'
        ? excluirMensagem(mensagem.identificador)
        : ocultarMensagem(mensagem.identificador),
    onSuccess: async (_r, { acao }) => {
      publicar('sucesso', acao === 'excluir' ? 'Mensagem excluída.' : 'Mensagem ocultada.');
      await clienteConsultas.invalidateQueries({ queryKey: chaveConversas });
    },
    onError: (erro) => publicar('erro', mensagemErro(erro)),
    onSettled: () => setPendente(null),
  });

  return (
    <Card className="shadow-sm">
      <Card.Body>
        {conversa.mensagens.length === 0 && (
          <p className="text-secondary text-center my-4">
            Nenhuma mensagem ainda. {conversa.autorizacoes.enviar && 'Escreva a primeira!'}
          </p>
        )}
        <div style={{ maxHeight: '60vh', overflowY: 'auto' }} className="mb-3 pe-1">
          {conversa.mensagens.map((mensagem) => (
            <ItemMensagem
              key={mensagem.identificador}
              mensagem={mensagem}
              tipo={conversa.tipo}
              primeiraNaoLida={mensagem.identificador === primeiraNaoLida}
              aoResponder={setResposta}
              aoExcluir={(m) => setPendente({ acao: 'excluir', mensagem: m })}
              aoOcultar={(m) => setPendente({ acao: 'ocultar', mensagem: m })}
            />
          ))}
        </div>
        {conversa.autorizacoes.enviar ? (
          <CaixaEnvio
            conversa={conversa.identificador}
            resposta={resposta}
            aoCancelarResposta={() => setResposta(null)}
          />
        ) : (
          <Alert variant="secondary" className="mb-0">
            {conversa.tipo === 'INDIVIDUAL'
              ? 'Conversa somente para leitura: vocês não participam mais de uma mesma sala ativa.'
              : 'Chat somente para leitura.'}
          </Alert>
        )}
      </Card.Body>
      <Confirmacao
        aberta={pendente !== null}
        titulo={pendente?.acao === 'ocultar' ? 'Ocultar mensagem' : 'Excluir mensagem'}
        mensagem={
          pendente?.acao === 'ocultar'
            ? 'Tem certeza? Todos passam a ver "Mensagem ocultada pela moderação" no lugar dela.'
            : 'Tem certeza? No lugar dela vai aparecer "Mensagem apagada".'
        }
        rotuloConfirmar={pendente?.acao === 'ocultar' ? 'Ocultar' : 'Excluir'}
        perigosa
        aoConfirmar={() => pendente && acao.mutate(pendente)}
        aoCancelar={() => setPendente(null)}
      />
    </Card>
  );
}
