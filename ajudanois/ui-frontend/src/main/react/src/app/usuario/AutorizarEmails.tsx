import { useMutation, useQueryClient } from '@tanstack/react-query';
import { useState } from 'react';
import { Alert, Button, Form } from 'react-bootstrap';
import { useForm } from 'react-hook-form';
import { mensagemErro, useNotificacoes } from '../../d5';
import { NOMES_PAPEIS, type Papel } from '../navegacao';
import { autorizarEmails, separarMaterias, type ResultadoAutorizacao } from './api';
import { VoltarUsuarios } from './UsuarioFuncionalidade';

interface Campos {
  emails: string;
  papel: Papel;
  materias: string;
}

/** F09, RN002 e RN003: autoriza vários e-mails com o mesmo papel; cada um recebe um convite. */
export function AutorizarEmails() {
  const { publicar } = useNotificacoes();
  const clienteConsultas = useQueryClient();
  const [resultado, setResultado] = useState<ResultadoAutorizacao | null>(null);
  const { register, handleSubmit, watch } = useForm<Campos>({
    defaultValues: { emails: '', papel: 'ALUNO', materias: '' },
  });
  const papel = watch('papel');

  const { mutate, isPending } = useMutation({
    mutationFn: (campos: Campos) =>
      autorizarEmails(
        campos.emails,
        campos.papel,
        campos.papel === 'PROFESSOR' ? separarMaterias(campos.materias) : [],
      ),
    onSuccess: (resposta) => {
      setResultado(resposta);
      void clienteConsultas.invalidateQueries({ queryKey: ['usuarios'] });
    },
    onError: (erro) => publicar('erro', mensagemErro(erro)),
  });

  return (
    <div style={{ maxWidth: '40rem' }}>
      <h1 className="h3 mb-1">Autorizar e-mails</h1>
      <p className="text-secondary mb-4">
        Informe vários e-mails separados por vírgula ou um por linha. Todos recebem o mesmo papel, e
        o papel não pode ser alterado depois. Cada e-mail aceito recebe um convite que vale por 7
        dias (o envio do e-mail é simulado: o link aparece na página do usuário).
      </p>
      <Form onSubmit={handleSubmit((campos) => mutate(campos))}>
        <Form.Group className="mb-3" controlId="emails">
          <Form.Label>E-mails</Form.Label>
          <Form.Control as="textarea" rows={5} {...register('emails', { required: true })} />
        </Form.Group>
        <Form.Group className="mb-3" controlId="papel">
          <Form.Label>Papel</Form.Label>
          <Form.Select {...register('papel')}>
            {(Object.keys(NOMES_PAPEIS) as Papel[]).map((opcao) => (
              <option key={opcao} value={opcao}>
                {NOMES_PAPEIS[opcao]}
              </option>
            ))}
          </Form.Select>
        </Form.Group>
        {papel === 'PROFESSOR' && (
          <Form.Group className="mb-3" controlId="materias">
            <Form.Label>Matérias que leciona (opcional, código separado por vírgula)</Form.Label>
            <Form.Control {...register('materias')} placeholder="00008, 00010" />
          </Form.Group>
        )}
        <Button type="submit" disabled={isPending}>
          Autorizar e enviar convites
        </Button>
      </Form>

      {resultado && (
        <div className="mt-4">
          {resultado.aceitos.length > 0 && (
            <Alert variant="success">
              <strong>Aceitos ({resultado.aceitos.length}):</strong> {resultado.aceitos.join(', ')}
            </Alert>
          )}
          {resultado.recusados.length > 0 && (
            <Alert variant="danger">
              <strong>Recusados ({resultado.recusados.length}):</strong>
              <ul className="mb-0">
                {resultado.recusados.map((recusado) => (
                  <li key={recusado.email + recusado.motivo}>
                    {recusado.email}: {recusado.motivo}
                  </li>
                ))}
              </ul>
            </Alert>
          )}
        </div>
      )}
      <VoltarUsuarios />
    </div>
  );
}
