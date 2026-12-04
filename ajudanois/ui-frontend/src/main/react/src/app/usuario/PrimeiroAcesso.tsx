import { useMutation } from '@tanstack/react-query';
import { Alert, Button, Card, Form } from 'react-bootstrap';
import { useForm } from 'react-hook-form';
import { Link, useNavigate, useSearchParams } from 'react-router';
import { mensagemErro, useNotificacoes } from '../../d5';
import { concluirPrimeiroAcesso, type PrimeiroAcessoDados } from './api';

type Campos = Omit<PrimeiroAcessoDados, 'email' | 'codigo'> & { confirmacao: string };

/**
 * Primeiro acesso pelo link do convite (F09, RN004): o nome e a matrícula já foram informados
 * pela coordenação, então a pessoa só cria a senha.
 */
export function PrimeiroAcesso() {
  const [parametros] = useSearchParams();
  const email = parametros.get('email') ?? '';
  const codigo = parametros.get('codigo') ?? '';
  const navegar = useNavigate();
  const { publicar } = useNotificacoes();
  const {
    register,
    handleSubmit,
    formState: { errors },
  } = useForm<Campos>({
    defaultValues: {
      senha: '',
      confirmacao: '',
    },
  });

  const { mutate, isPending } = useMutation({
    mutationFn: (campos: Campos) =>
      concluirPrimeiroAcesso({
        email,
        codigo,
        senha: campos.senha,
      }),
    onSuccess: () => {
      publicar('sucesso', 'Conta criada. Entre com o seu e-mail e a senha.');
      navegar('/login', { replace: true });
    },
    onError: (erro) => publicar('erro', mensagemErro(erro), 0),
  });

  return (
    <div className="d-flex justify-content-center align-items-center" style={{ minHeight: '80vh' }}>
      <Card className="shadow-sm" style={{ width: '28rem' }}>
        <Card.Body>
          <h1 className="h4 mb-1 text-center">Primeiro acesso</h1>
          <p className="text-secondary text-center mb-3">
            Crie a sua conta no AjudaNois
            {email && (
              <>
                {' '}
                com o e-mail <strong>{email}</strong>
              </>
            )}
            .
          </p>
          {(!email || !codigo) && (
            <Alert variant="danger">
              Link de convite inválido. Abra o link que veio no e-mail do convite.
            </Alert>
          )}
          <Form onSubmit={handleSubmit((campos) => mutate(campos))} noValidate>
            <Form.Group className="mb-3" controlId="senha">
              <Form.Label>Senha</Form.Label>
              <Form.Control
                type="password"
                autoComplete="new-password"
                {...register('senha', {
                  required: 'Crie uma senha',
                  minLength: { value: 8, message: 'A senha tem no mínimo 8 caracteres' },
                })}
                isInvalid={!!errors.senha}
              />
              <Form.Text>Mínimo de 8 caracteres.</Form.Text>
              <Form.Control.Feedback type="invalid">{errors.senha?.message}</Form.Control.Feedback>
            </Form.Group>
            <Form.Group className="mb-3" controlId="confirmacao">
              <Form.Label>Repita a senha</Form.Label>
              <Form.Control
                type="password"
                autoComplete="new-password"
                {...register('confirmacao', {
                  validate: (valor, campos) => valor === campos.senha || 'As senhas não conferem',
                })}
                isInvalid={!!errors.confirmacao}
              />
              <Form.Control.Feedback type="invalid">
                {errors.confirmacao?.message}
              </Form.Control.Feedback>
            </Form.Group>
            <Button type="submit" className="w-100" disabled={isPending || !email || !codigo}>
              {isPending ? 'Criando conta...' : 'Criar conta'}
            </Button>
          </Form>
          <div className="text-center mt-3">
            <Link to="/login">Já tenho conta: entrar</Link>
          </div>
        </Card.Body>
      </Card>
    </div>
  );
}
