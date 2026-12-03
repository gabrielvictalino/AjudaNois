import { useMutation, useQueryClient, useSuspenseQuery } from '@tanstack/react-query';
import { Button, Card, Form, InputGroup } from 'react-bootstrap';
import { useForm } from 'react-hook-form';
import { useSearchParams, type LoaderFunctionArgs } from 'react-router';
import { clienteConsultas as cliente, mensagemErro, useNotificacoes } from '../../d5';
import { chaveNotificacoes, consultaCaixaSaida, enviarEmailTeste } from './api';
import { TabelaNotificacoes } from './TabelaNotificacoes';

export const loader = ({ request }: LoaderFunctionArgs) =>
  cliente.ensureQueryData(consultaCaixaSaida(new URL(request.url).searchParams.get('termo') ?? ''));

/**
 * Página da coordenação com a caixa de saída simulada do EX01: como não há servidor de e-mail,
 * cada e-mail "enviado" fica guardado aqui. A busca pelo destinatário ou assunto fica na URL.
 */
export function CaixaSaida() {
  const [parametros, setParametros] = useSearchParams();
  const termo = parametros.get('termo') ?? '';
  const { data: emails } = useSuspenseQuery(consultaCaixaSaida(termo));
  const { register, handleSubmit } = useForm({ values: { termo } });
  const clienteConsultas = useQueryClient();
  const { publicar } = useNotificacoes();

  const teste = useMutation({
    mutationFn: enviarEmailTeste,
    onSuccess: () => {
      publicar(
        'sucesso',
        'E-mail de teste publicado. Ele só chega se você aceitou receber notificações por e-mail.',
      );
      return clienteConsultas.invalidateQueries({ queryKey: chaveNotificacoes });
    },
    onError: (erro) => publicar('erro', mensagemErro(erro)),
  });

  const buscar = (novo: string) => {
    const novos = new URLSearchParams(parametros);
    if (novo) {
      novos.set('termo', novo);
    } else {
      novos.delete('termo');
    }
    setParametros(novos);
  };

  return (
    <div>
      <div className="d-flex flex-wrap justify-content-between align-items-start gap-3 mb-4">
        <div>
          <h1 className="h3 mb-1">Caixa de saída de e-mails</h1>
          <p className="text-secondary mb-0">
            O site ainda não tem servidor de e-mail: cada notificação enviada fica guardada aqui,
            com o destinatário, o assunto e o link do item.
          </p>
        </div>
        <Button variant="primary" disabled={teste.isPending} onClick={() => teste.mutate()}>
          Enviar e-mail de teste para mim
        </Button>
      </div>

      <Card className="shadow-sm">
        <Card.Header className="bg-white d-flex justify-content-end">
          <Form
            role="search"
            onSubmit={handleSubmit((dados) => buscar(dados.termo.trim()))}
            style={{ maxWidth: '24rem', width: '100%' }}
          >
            <InputGroup size="sm">
              <Form.Control
                aria-label="Buscar por destinatário ou assunto"
                placeholder="Buscar por destinatário ou assunto"
                {...register('termo')}
              />
              <Button type="submit" variant="outline-secondary">
                Buscar
              </Button>
            </InputGroup>
          </Form>
        </Card.Header>
        <Card.Body className="p-0">
          {emails.length === 0 ? (
            <p className="text-secondary p-4 mb-0">
              {termo ? 'Nenhum e-mail encontrado para essa busca.' : 'Nenhum e-mail enviado ainda.'}
            </p>
          ) : (
            <TabelaNotificacoes notificacoes={emails} />
          )}
        </Card.Body>
      </Card>
    </div>
  );
}
