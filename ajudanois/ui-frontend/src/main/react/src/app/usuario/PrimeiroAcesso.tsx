import { useMutation } from '@tanstack/react-query';
import { Alert, Button, Card, Form } from 'react-bootstrap';
import { useForm } from 'react-hook-form';
import { Link, useNavigate, useSearchParams } from 'react-router';
import { mensagemErro, useNotificacoes } from '../../d5';
import { concluirPrimeiroAcesso, type PrimeiroAcessoDados } from './api';

type Campos = Omit<PrimeiroAcessoDados, 'email' | 'codigo'> & { confirmacao: string };

/**
 * Primeiro acesso pelo link do convite (F09, RN004 e RN005), fora do login: a pessoa informa o
 * nome, a matrícula (aluno), cria a senha e aceita receber notificações por e-mail.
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
      nome: '',
      matricula: '',
      senha: '',
      confirmacao: '',
      aceitaNotificacoes: false,
    },
  });

  const { mutate, isPending } = useMutation({
    mutationFn: (campos: Campos) =>
      concluirPrimeiroAcesso({
        email,
        codigo,
        nome: campos.nome,
        matricula: campos.matricula,
        senha: campos.senha,
        aceitaNotificacoes: campos.aceitaNotificacoes,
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
            <Form.Group className="mb-3" controlId="nome">
              <Form.Label>Nome</Form.Label>
              <Form.Control
                autoComplete="name"
                {...register('nome', {
                  validate: (valor) => valor.trim().length > 0 || 'Informe o seu nome',
                })}
                isInvalid={!!errors.nome}
              />
              <Form.Control.Feedback type="invalid">{errors.nome?.message}</Form.Control.Feedback>
            </Form.Group>
            <Form.Group className="mb-3" controlId="matricula">
              <Form.Label>Matrícula</Form.Label>
              <Form.Control
                inputMode="numeric"
                {...register('matricula', {
                  pattern: { value: /^\d*$/, message: 'A matrícula só tem números' },
                })}
                isInvalid={!!errors.matricula}
              />
              <Form.Text>Obrigatória para alunos.</Form.Text>
              <Form.Control.Feedback type="invalid">
                {errors.matricula?.message}
              </Form.Control.Feedback>
            </Form.Group>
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
            <Form.Check
              className="mb-3"
              id="aceitaNotificacoes"
              label="Aceito receber notificações da plataforma por e-mail"
              feedback={errors.aceitaNotificacoes?.message}
              feedbackType="invalid"
              isInvalid={!!errors.aceitaNotificacoes}
              {...register('aceitaNotificacoes', {
                validate: (valor) => valor || 'É preciso aceitar para criar a conta',
              })}
            />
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
