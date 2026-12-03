import { useMutation, useQueryClient } from '@tanstack/react-query';
import { Alert, Button, Card, Form } from 'react-bootstrap';
import { useForm } from 'react-hook-form';
import { useNavigate, useSearchParams } from 'react-router';
import { mensagemErro, useAutenticacao, useNotificacoes } from '../../d5';
import { papeisDe } from '../navegacao';
import { caminhoSala, chaveSalas, entrarNaSala } from './api';
import { Voltar } from './Voltar';

/**
 * Entrada do aluno numa sala pelo código de convite (RN007). O link do QR Code abre esta página com
 * o código já preenchido.
 */
export function EntradaSala() {
  const [parametros] = useSearchParams();
  const navegar = useNavigate();
  const clienteConsultas = useQueryClient();
  const { publicar } = useNotificacoes();
  const { autorizacoes } = useAutenticacao();
  const aluno = papeisDe(autorizacoes).includes('ALUNO');
  const {
    register,
    handleSubmit,
    formState: { errors },
  } = useForm({ defaultValues: { codigo: parametros.get('codigo') ?? '' } });

  const entrar = useMutation({
    mutationFn: (codigo: string) => entrarNaSala(codigo),
    onSuccess: async ({ identificador }) => {
      await clienteConsultas.invalidateQueries({ queryKey: chaveSalas });
      publicar('sucesso', 'Você entrou na sala.', 1);
      navegar(caminhoSala(identificador));
    },
  });

  return (
    <div>
      <Voltar />
      <h1 className="h3 mb-1">Entrar numa sala</h1>
      <p className="text-secondary mb-4">
        Digite o código de convite que o professor passou, no formato ABC-1234.
      </p>
      <Card className="shadow-sm" style={{ maxWidth: '28rem' }}>
        <Card.Body>
          {!aluno && (
            <Alert variant="info">Somente alunos entram nas salas pelo código de convite.</Alert>
          )}
          {entrar.isError && <Alert variant="danger">{mensagemErro(entrar.error)}</Alert>}
          <Form noValidate onSubmit={handleSubmit((dados) => entrar.mutate(dados.codigo.trim()))}>
            <Form.Group className="mb-3" controlId="entrada-codigo">
              <Form.Label>Código de convite</Form.Label>
              <Form.Control
                className="font-monospace text-uppercase fs-5"
                autoComplete="off"
                maxLength={8}
                placeholder="ABC-1234"
                isInvalid={Boolean(errors.codigo)}
                {...register('codigo', {
                  validate: (valor) => valor.trim().length > 0 || 'Digite o código.',
                })}
              />
              <Form.Control.Feedback type="invalid">{errors.codigo?.message}</Form.Control.Feedback>
            </Form.Group>
            <Button type="submit" disabled={entrar.isPending || !aluno}>
              Entrar na sala
            </Button>
          </Form>
        </Card.Body>
      </Card>
    </div>
  );
}
