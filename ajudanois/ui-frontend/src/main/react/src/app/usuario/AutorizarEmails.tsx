import { useMutation, useQueryClient } from '@tanstack/react-query';
import { useState } from 'react';
import { Alert, Button, Card, Form } from 'react-bootstrap';
import { useForm } from 'react-hook-form';
import { Link } from 'react-router';
import { mensagemErro, useNotificacoes } from '../../d5';
import { NOMES_PAPEIS, type Papel } from '../navegacao';
import { autorizarEmails, separarMaterias, type ResultadoAutorizacao } from './api';
import { CabecalhoPagina } from './CabecalhoPagina';

interface Campos {
  emails: string;
  papel: Papel | '';
  materias: string;
}

/** F09, RN002 e RN003: autoriza vários e-mails com o mesmo papel; cada um recebe um convite. */
export function AutorizarEmails() {
  const { publicar } = useNotificacoes();
  const clienteConsultas = useQueryClient();
  const [resultado, setResultado] = useState<ResultadoAutorizacao | null>(null);
  const {
    register,
    handleSubmit,
    watch,
    reset,
    formState: { errors },
  } = useForm<Campos>({ defaultValues: { emails: '', papel: '', materias: '' } });
  const papel = watch('papel');

  const { mutate, isPending } = useMutation({
    mutationFn: (campos: Campos) =>
      autorizarEmails(
        campos.emails,
        campos.papel as Papel,
        campos.papel === 'PROFESSOR' ? separarMaterias(campos.materias) : [],
      ),
    onSuccess: (resposta, campos) => {
      setResultado(resposta);
      void clienteConsultas.invalidateQueries({ queryKey: ['usuarios'] });
      // Mantém na caixa só os recusados, para corrigir e tentar de novo.
      reset({ ...campos, emails: resposta.recusados.map((recusado) => recusado.email).join('\n') });
    },
    onError: (erro) => publicar('erro', mensagemErro(erro)),
  });

  return (
    <div style={{ maxWidth: '44rem' }}>
      <CabecalhoPagina
        titulo="Autorizar e-mails"
        descricao="Cada e-mail aceito recebe um convite de primeiro acesso, válido por 7 dias."
        trilha={[{ rotulo: 'Autorizar e-mails' }]}
      />

      {resultado && (
        <div className="mb-3">
          {resultado.aceitos.length > 0 && (
            <Alert variant="success">
              <Alert.Heading as="h2" className="h6">
                {resultado.aceitos.length === 1
                  ? '1 e-mail autorizado'
                  : `${resultado.aceitos.length} e-mails autorizados`}
              </Alert.Heading>
              <p className="mb-2">{resultado.aceitos.join(', ')}</p>
              <Link
                to="/administrativo/usuario/pesquisa?situacao=CONVITE_PENDENTE"
                className="alert-link"
              >
                Ver convites pendentes
              </Link>
            </Alert>
          )}
          {resultado.recusados.length > 0 && (
            <Alert variant="danger">
              <Alert.Heading as="h2" className="h6">
                {resultado.recusados.length === 1
                  ? '1 e-mail recusado'
                  : `${resultado.recusados.length} e-mails recusados`}
              </Alert.Heading>
              <ul className="mb-0">
                {resultado.recusados.map((recusado) => (
                  <li key={recusado.email + recusado.motivo}>
                    <strong>{recusado.email}</strong>: {recusado.motivo}
                  </li>
                ))}
              </ul>
            </Alert>
          )}
        </div>
      )}

      <Card className="shadow-sm">
        <Card.Body>
          <Form noValidate onSubmit={handleSubmit((campos) => mutate(campos))}>
            <Form.Group className="mb-3" controlId="emails">
              <Form.Label>E-mails</Form.Label>
              <Form.Control
                as="textarea"
                rows={5}
                placeholder={'ana@aluno.edu\nbruno@aluno.edu'}
                isInvalid={!!errors.emails}
                {...register('emails', {
                  validate: (valor) => valor.trim().length > 0 || 'Informe pelo menos um e-mail',
                })}
              />
              <Form.Text>Separe por vírgula ou coloque um por linha.</Form.Text>
              <Form.Control.Feedback type="invalid">{errors.emails?.message}</Form.Control.Feedback>
            </Form.Group>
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
              <Form.Text>
                Todos os e-mails recebem o mesmo papel, que não pode ser alterado depois.
              </Form.Text>
              <Form.Control.Feedback type="invalid">{errors.papel?.message}</Form.Control.Feedback>
            </Form.Group>
            {papel === 'PROFESSOR' && (
              <Form.Group className="mb-3" controlId="materias">
                <Form.Label>
                  Matérias que leciona <span className="text-secondary">(opcional)</span>
                </Form.Label>
                <Form.Control {...register('materias')} placeholder="00008, 00010" />
                <Form.Text>Códigos das matérias, separados por vírgula.</Form.Text>
              </Form.Group>
            )}
            <div className="d-flex gap-2">
              <Button type="submit" disabled={isPending}>
                {isPending ? 'Autorizando...' : 'Autorizar e enviar convites'}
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
