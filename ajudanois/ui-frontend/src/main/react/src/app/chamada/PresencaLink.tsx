import { useMutation, useQueryClient, useSuspenseQuery } from '@tanstack/react-query';
import { Alert, Button, Card } from 'react-bootstrap';
import { useSearchParams, type LoaderFunctionArgs } from 'react-router';
import { clienteConsultas, mensagemErro, useNotificacoes } from '../../d5';
import { BadgeSituacaoChamada } from './BadgeSituacaoChamada';
import {
  chaveChamadas,
  consultaPresencaPeloLink,
  formatarData,
  formatarHora,
  marcarPresencaPeloLink,
} from './api';

export const loader = ({ request }: LoaderFunctionArgs) =>
  clienteConsultas.ensureQueryData(
    consultaPresencaPeloLink(new URL(request.url).searchParams.get('codigo') ?? ''),
  );

/**
 * Página do link de presença (RN004 e RN005): quem não está logado passa pelo login e volta aqui.
 * O aluno da sala clica em "Estou presente" uma única vez.
 */
export function PresencaLink() {
  const [parametros] = useSearchParams();
  const codigo = parametros.get('codigo') ?? '';
  const { data: presenca } = useSuspenseQuery(consultaPresencaPeloLink(codigo));
  const consultas = useQueryClient();
  const { publicar } = useNotificacoes();
  const marcar = useMutation({
    mutationFn: () => marcarPresencaPeloLink(codigo),
    onSuccess: async () => {
      publicar('sucesso', 'Presença registrada.');
      await consultas.invalidateQueries({ queryKey: chaveChamadas });
    },
    onError: (erro) => publicar('erro', mensagemErro(erro)),
  });

  let aviso: { cor: string; texto: string } | null = null;
  if (!presenca.participa) {
    aviso = { cor: 'danger', texto: 'Você não faz parte desta sala.' };
  } else if (presenca.presente) {
    aviso = {
      cor: 'success',
      texto: `Sua presença está registrada, às ${formatarHora(presenca.registradaEm)}.`,
    };
  } else if (presenca.situacao === 'CANCELADA') {
    aviso = { cor: 'secondary', texto: 'A chamada foi cancelada.' };
  } else if (presenca.situacao === 'ENCERRADA') {
    aviso = { cor: 'secondary', texto: 'A chamada já foi encerrada.' };
  } else if (presenca.forma === 'MANUAL') {
    aviso = {
      cor: 'info',
      texto: 'Nesta chamada a presença é marcada pelo monitor ou pelo professor.',
    };
  }

  return (
    <div className="d-flex justify-content-center">
      <Card className="shadow-sm text-center" style={{ maxWidth: '28rem', width: '100%' }}>
        <Card.Body className="p-4">
          <p className="text-secondary mb-1">{presenca.nomeSala}</p>
          <h1 className="h4 mb-1">{presenca.titulo}</h1>
          <p className="mb-3">
            {formatarData(presenca.dia)} <BadgeSituacaoChamada situacao={presenca.situacao} />
          </p>
          {aviso && <Alert variant={aviso.cor}>{aviso.texto}</Alert>}
          {presenca.podeMarcar && (
            <Button size="lg" disabled={marcar.isPending} onClick={() => marcar.mutate()}>
              Estou presente
            </Button>
          )}
        </Card.Body>
      </Card>
    </div>
  );
}
