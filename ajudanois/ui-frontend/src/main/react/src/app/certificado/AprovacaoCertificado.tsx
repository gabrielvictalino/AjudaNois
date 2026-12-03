import { useSuspenseQuery } from '@tanstack/react-query';
import { Button, Card, Form } from 'react-bootstrap';
import { useForm } from 'react-hook-form';
import { Link, useParams, type LoaderFunctionArgs } from 'react-router';
import { clienteConsultas } from '../../d5';
import { PreviaDoAval } from './PreviaDoAval';
import { Voltar } from './Voltar';
import { aprovarCertificado, caminhoCertificado, consultaCertificado } from './api';
import { useAcaoCertificado } from './useAcaoCertificado';

export const loader = ({ params }: LoaderFunctionArgs) =>
  clienteConsultas.ensureQueryData(consultaCertificado(params['id']!));

const OBSERVACAO_MAXIMA = 500;

/** RN008: o aval, com a observação opcional, depois de ver a prévia das horas. */
export function AprovacaoCertificado() {
  const { id = '' } = useParams();
  const { data: certificado } = useSuspenseQuery(consultaCertificado(id));
  const { register, handleSubmit, formState } = useForm({ defaultValues: { observacao: '' } });
  const aprovar = useAcaoCertificado(
    ({ observacao }: { observacao: string }) => aprovarCertificado(id, observacao),
    'Certificado aprovado: o monitor foi avisado por e-mail.',
    caminhoCertificado(id, 'visualizacao'),
  );

  return (
    <div>
      <Voltar />
      <h1 className="h3 mb-1">Aprovar certificado</h1>
      <p className="text-secondary">
        {certificado.monitorNome} · {certificado.materia} · semestre {certificado.semestre}
      </p>
      {certificado.previaAval && (
        <PreviaDoAval previa={certificado.previaAval} monitor={certificado.monitorNome} />
      )}
      <Card className="shadow-sm">
        <Card.Body>
          <Form noValidate onSubmit={handleSubmit((campos) => aprovar.mutate(campos))}>
            <Form.Group className="mb-3" controlId="observacao">
              <Form.Label>Observação (opcional)</Form.Label>
              <Form.Control
                as="textarea"
                rows={3}
                isInvalid={!!formState.errors.observacao}
                {...register('observacao', {
                  maxLength: {
                    value: OBSERVACAO_MAXIMA,
                    message: `Até ${OBSERVACAO_MAXIMA} caracteres`,
                  },
                })}
              />
              <Form.Control.Feedback type="invalid">
                {formState.errors.observacao?.message}
              </Form.Control.Feedback>
            </Form.Group>
            <div className="d-flex gap-2">
              <Button type="submit" variant="success" disabled={aprovar.isPending}>
                Aprovar certificado
              </Button>
              <Link
                to={caminhoCertificado(id, 'visualizacao')}
                className="btn btn-outline-secondary"
              >
                Cancelar
              </Link>
            </div>
          </Form>
        </Card.Body>
      </Card>
    </div>
  );
}
