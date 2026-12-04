import { useMutation, useQueryClient } from '@tanstack/react-query';
import { Button, Card, Form } from 'react-bootstrap';
import { Controller, useForm } from 'react-hook-form';
import { Link, useNavigate } from 'react-router';
import { mensagemErro, useNotificacoes } from '../../d5';
import { NOMES_PAPEIS, type Papel } from '../navegacao';
import { adicionarUsuario, caminhoUsuario } from './api';
import { CabecalhoPagina } from './CabecalhoPagina';
import { SeletorMaterias } from './SeletorMaterias';

interface Campos {
  email: string;
  papel: Papel | '';
  nome: string;
  matricula: string;
  materias: string[];
}

/**
 * F09, RN002 e RN003: a coordenação adiciona um usuário por vez, com o e-mail, o papel, o nome
 * completo e, se for aluno, a matrícula. A pessoa recebe o convite por e-mail e só cria a senha.
 */
export function InclusaoUsuarios() {
  const { publicar } = useNotificacoes();
  const navegar = useNavigate();
  const clienteConsultas = useQueryClient();
  const {
    register,
    handleSubmit,
    watch,
    control,
    formState: { errors },
  } = useForm<Campos>({
    defaultValues: { email: '', papel: '', nome: '', matricula: '', materias: [] },
  });
  const papel = watch('papel');

  const { mutate, isPending } = useMutation({
    mutationFn: (campos: Campos) =>
      adicionarUsuario({
        email: campos.email.trim(),
        papel: campos.papel as Papel,
        nome: campos.nome.trim(),
        matricula: campos.papel === 'ALUNO' ? campos.matricula.trim() : null,
        materias: campos.papel === 'PROFESSOR' ? campos.materias : [],
      }),
    onSuccess: async (_resposta, campos) => {
      await clienteConsultas.invalidateQueries({ queryKey: ['usuarios'] });
      publicar('sucesso', `Usuário adicionado. O convite foi enviado para ${campos.email.trim()}.`);
      navegar(caminhoUsuario(campos.email.trim(), 'visualizacao'));
    },
    onError: (erro) => publicar('erro', mensagemErro(erro)),
  });

  return (
    <div style={{ maxWidth: '40rem' }}>
      <CabecalhoPagina
        titulo="Adicionar usuário"
        descricao="A pessoa recebe por e-mail um convite de primeiro acesso, em que só cria a senha."
        trilha={[{ rotulo: 'Adicionar usuário' }]}
      />

      <Card className="shadow-sm">
        <Card.Body>
          <Form noValidate onSubmit={handleSubmit((campos) => mutate(campos))}>
            <Form.Group className="mb-3" controlId="papel">
              <Form.Label>Papel</Form.Label>
              <Form.Select
                isInvalid={!!errors.papel}
                {...register('papel', { required: 'Escolha o papel' })}
              >
                <option value="">Escolha...</option>
                {(Object.keys(NOMES_PAPEIS) as Papel[]).map((opcao) => (
                  <option key={opcao} value={opcao}>
                    {NOMES_PAPEIS[opcao]}
                  </option>
                ))}
              </Form.Select>
              <Form.Text>O papel não pode ser alterado depois.</Form.Text>
              <Form.Control.Feedback type="invalid">{errors.papel?.message}</Form.Control.Feedback>
            </Form.Group>
            <Form.Group className="mb-3" controlId="email">
              <Form.Label>E-mail</Form.Label>
              <Form.Control
                type="email"
                isInvalid={!!errors.email}
                {...register('email', {
                  validate: (valor) => valor.trim().length > 0 || 'Informe o e-mail',
                })}
              />
              <Form.Control.Feedback type="invalid">{errors.email?.message}</Form.Control.Feedback>
            </Form.Group>
            <Form.Group className="mb-3" controlId="nome">
              <Form.Label>Nome completo</Form.Label>
              <Form.Control
                isInvalid={!!errors.nome}
                {...register('nome', {
                  validate: (valor) => valor.trim().length > 0 || 'Informe o nome completo',
                })}
              />
              <Form.Control.Feedback type="invalid">{errors.nome?.message}</Form.Control.Feedback>
            </Form.Group>
            {papel === 'ALUNO' && (
              <Form.Group className="mb-3" controlId="matricula">
                <Form.Label>Matrícula</Form.Label>
                <Form.Control
                  inputMode="numeric"
                  isInvalid={!!errors.matricula}
                  {...register('matricula', {
                    validate: (valor) =>
                      /^\d+$/.test(valor.trim()) || 'Informe a matrícula, só com números',
                  })}
                />
                <Form.Control.Feedback type="invalid">
                  {errors.matricula?.message}
                </Form.Control.Feedback>
              </Form.Group>
            )}
            {papel === 'PROFESSOR' && (
              <Form.Group className="mb-3" controlId="materias">
                <Form.Label>
                  Matérias que leciona <span className="text-secondary">(opcional)</span>
                </Form.Label>
                <Controller
                  control={control}
                  name="materias"
                  render={({ field }) => (
                    <SeletorMaterias id="materias" valor={field.value} aoMudar={field.onChange} />
                  )}
                />
                <Form.Text>
                  Clique numa matéria para adicionar; clique de novo para retirar.
                </Form.Text>
              </Form.Group>
            )}
            <div className="d-flex gap-2">
              <Button type="submit" disabled={isPending}>
                {isPending ? 'Adicionando...' : 'Adicionar e enviar convite'}
              </Button>
              <Link to="/administrativo/usuario/pesquisa" className="btn btn-outline-secondary">
                Voltar
              </Link>
            </div>
          </Form>
        </Card.Body>
      </Card>
    </div>
  );
}
