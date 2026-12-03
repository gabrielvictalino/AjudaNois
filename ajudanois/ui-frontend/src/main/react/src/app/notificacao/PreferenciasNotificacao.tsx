import { useMutation, useQuery, useQueryClient } from '@tanstack/react-query';
import { Alert, Button, Card, Form, Spinner } from 'react-bootstrap';
import { useForm } from 'react-hook-form';
import { mensagemErro, useAutenticacao, useNotificacoes } from '../../d5';
import { aceitarNotificacoes, chaveNotificacoes, consultaPreferencia, formatarDataHora } from './api';

/**
 * Página de cada pessoa com o aceite de receber notificações por e-mail (EX01). O aceite é
 * obrigatório e permanente (R001 e R002): quem já aceitou só vê a data; quem ainda não aceitou
 * (por exemplo, os usuários de teste) pode aceitar aqui.
 */
export function PreferenciasNotificacao() {
  const { usuario } = useAutenticacao();
  const preferencia = useQuery(consultaPreferencia(usuario));
  const clienteConsultas = useQueryClient();
  const { publicar } = useNotificacoes();
  const {
    register,
    handleSubmit,
    formState: { errors },
  } = useForm({ defaultValues: { aceito: false } });

  const aceitar = useMutation({
    mutationFn: aceitarNotificacoes,
    onSuccess: () => {
      publicar('sucesso', 'Pronto: você vai receber as notificações por e-mail.');
      return clienteConsultas.invalidateQueries({ queryKey: chaveNotificacoes });
    },
    onError: (erro) => publicar('erro', mensagemErro(erro)),
  });

  const dados = preferencia.isError ? undefined : preferencia.data;
  const aceiteEm = dados?.aceiteEm;

  return (
    <div>
      <h1 className="h3 mb-1">Notificações por e-mail</h1>
      <p className="text-secondary mb-4">
        O AjudaNois avisa por e-mail quando algo acontece com você: resultado de processo seletivo,
        nota revisada, comunicado, mensagem e certificado. Não há central de notificações no site.
      </p>
      {preferencia.isPending && <Spinner animation="border" role="status" />}
      {preferencia.isError && <Alert variant="danger">{mensagemErro(preferencia.error)}</Alert>}
      {dados && (
        <Card className="shadow-sm" style={{ maxWidth: '40rem' }}>
          <Card.Body>
            {aceiteEm ? (
              <>
                <p className="mb-2">
                  Você aceitou receber notificações por e-mail em{' '}
                  <strong>{formatarDataHora(aceiteEm)}</strong>.
                </p>
                <p className="text-secondary small mb-0">
                  O aceite é permanente: enquanto tiver acesso ao sistema, você recebe os avisos por
                  e-mail.
                </p>
              </>
            ) : (
              <Form noValidate onSubmit={handleSubmit(() => aceitar.mutate())}>
                <p>Você ainda não aceitou receber as notificações por e-mail.</p>
                <Form.Group className="mb-3" controlId="aceite">
                  <Form.Check
                    type="checkbox"
                    label="Aceito receber notificações por e-mail"
                    isInvalid={Boolean(errors.aceito)}
                    feedback={errors.aceito?.message}
                    feedbackType="invalid"
                    {...register('aceito', {
                      validate: (valor) => valor || 'Marque a opção para aceitar.',
                    })}
                  />
                </Form.Group>
                <p className="text-secondary small">
                  Depois de aceito, não é possível desmarcar.
                </p>
                <Button type="submit" disabled={aceitar.isPending}>
                  Salvar
                </Button>
              </Form>
            )}
          </Card.Body>
        </Card>
      )}
    </div>
  );
}
