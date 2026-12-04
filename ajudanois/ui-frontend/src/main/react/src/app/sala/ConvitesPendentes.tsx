import { useMutation, useQueryClient, useSuspenseQuery } from '@tanstack/react-query';
import { Button, Card, ListGroup } from 'react-bootstrap';
import { useNavigate } from 'react-router';
import { mensagemErro, useNotificacoes } from '../../d5';
import {
  caminhoSala,
  chaveSalas,
  consultaMeusConvites,
  formatarData,
  responderConvite,
  type ConvitePendente,
} from './api';

/** Convites por e-mail que o aluno ainda pode aceitar ou recusar (RN008). */
export function ConvitesPendentes() {
  const convites = useSuspenseQuery(consultaMeusConvites);
  const clienteConsultas = useQueryClient();
  const navegar = useNavigate();
  const { publicar } = useNotificacoes();
  const responder = useMutation({
    mutationFn: ({ convite, aceitar }: { convite: ConvitePendente; aceitar: boolean }) =>
      responderConvite(convite.sala, aceitar),
    onSuccess: async (_r, { convite, aceitar }) => {
      await clienteConsultas.invalidateQueries({ queryKey: chaveSalas });
      if (aceitar) {
        publicar('sucesso', `Você entrou na sala ${convite.nome}.`, 1);
        navegar(caminhoSala(convite.sala));
      } else {
        publicar('sucesso', `Convite da sala ${convite.nome} recusado.`);
      }
    },
    onError: (erro) => publicar('erro', mensagemErro(erro)),
  });

  if (!convites.data?.length) {
    return null;
  }
  return (
    <Card className="shadow-sm mb-4 border-primary">
      <Card.Header className="bg-white fw-semibold">Convites para salas</Card.Header>
      <ListGroup variant="flush">
        {convites.data.map((convite) => (
          <ListGroup.Item
            key={convite.sala}
            className="d-flex flex-wrap justify-content-between align-items-center gap-2"
          >
            <div>
              <div className="fw-semibold">{convite.nome}</div>
              <small className="text-secondary">
                {convite.materiaCodigo} · {convite.materiaNome} · enviado em{' '}
                {formatarData(convite.enviadoEm)}
              </small>
            </div>
            <div className="d-flex gap-2">
              <Button
                size="sm"
                disabled={responder.isPending}
                onClick={() => responder.mutate({ convite, aceitar: true })}
              >
                Aceitar
              </Button>
              <Button
                size="sm"
                variant="outline-secondary"
                disabled={responder.isPending}
                onClick={() => responder.mutate({ convite, aceitar: false })}
              >
                Recusar
              </Button>
            </div>
          </ListGroup.Item>
        ))}
      </ListGroup>
    </Card>
  );
}
