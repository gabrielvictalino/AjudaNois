import { useMutation, useQueryClient } from '@tanstack/react-query';
import { useState } from 'react';
import { Alert, Button, Card, Form } from 'react-bootstrap';
import { useForm } from 'react-hook-form';
import { mensagemErro, useNotificacoes } from '../../d5';
import { chaveSalas, convidarAlunos, type ResultadoConvite, type Sala } from './api';

export function ConviteEmail({ sala }: { sala: Sala }) {
  const clienteConsultas = useQueryClient();
  const { publicar } = useNotificacoes();
  const [resultado, setResultado] = useState<ResultadoConvite | null>(null);
  const {
    register,
    handleSubmit,
    reset,
    formState: { errors },
  } = useForm({ defaultValues: { emails: '' } });
  const convidar = useMutation({
    mutationFn: (emails: string) => convidarAlunos(sala.identificador, emails),
    onSuccess: async (resposta) => {
      setResultado(resposta);
      if (resposta.convidados.length) {
        reset();
        publicar('sucesso', `${resposta.convidados.length} convite(s) enviado(s).`);
      }
      await clienteConsultas.invalidateQueries({ queryKey: chaveSalas });
    },
    onError: (erro) => publicar('erro', mensagemErro(erro)),
  });

  return (
    <Card className="shadow-sm mb-4">
      <Card.Header className="bg-white fw-semibold">Convidar alunos por e-mail</Card.Header>
      <Card.Body>
        <Form noValidate onSubmit={handleSubmit((dados) => convidar.mutate(dados.emails))}>
          <Form.Group className="mb-2" controlId="convite-emails">
            <Form.Label>E-mails dos alunos</Form.Label>
            <Form.Control
              as="textarea"
              rows={3}
              placeholder={'lucas@aluno.edu\nana@aluno.edu'}
              isInvalid={Boolean(errors.emails)}
              {...register('emails', {
                validate: (valor) => valor.trim().length > 0 || 'Digite pelo menos um e-mail.',
              })}
            />
            <Form.Text>Separe por vírgula ou um por linha. O convite vale por 7 dias.</Form.Text>
            <Form.Control.Feedback type="invalid">{errors.emails?.message}</Form.Control.Feedback>
          </Form.Group>
          <Button type="submit" disabled={convidar.isPending}>
            Enviar convites
          </Button>
        </Form>
        {resultado && (
          <div className="mt-3">
            {resultado.convidados.length > 0 && (
              <Alert variant="success" className="mb-2">
                Convidados: {resultado.convidados.join(', ')}. Por enquanto o e-mail não é enviado
                de verdade: o aluno vê o convite em "Minhas salas".
              </Alert>
            )}
            {resultado.recusados.length > 0 && (
              <Alert variant="warning" className="mb-0">
                Não convidados:
                <ul className="mb-0">
                  {resultado.recusados.map((recusado) => (
                    <li key={recusado.email}>
                      {recusado.email}: {recusado.motivo}
                    </li>
                  ))}
                </ul>
              </Alert>
            )}
          </div>
        )}
      </Card.Body>
    </Card>
  );
}

/** Código de convite e link do QR Code (RN006, RN007), com a geração de um código novo. */
