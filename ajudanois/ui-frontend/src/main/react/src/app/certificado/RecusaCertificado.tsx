import { useSuspenseQuery } from '@tanstack/react-query';
import { Button, Card, Form } from 'react-bootstrap';
import { useForm } from 'react-hook-form';
import { Link, useParams, type LoaderFunctionArgs } from 'react-router';
import { clienteConsultas } from '../../d5';
import { Voltar } from './Voltar';
import { caminhoCertificado, consultaCertificado, recusarCertificado } from './api';
import { useAcaoCertificado } from './useAcaoCertificado';

export const loader = ({ params }: LoaderFunctionArgs) =>
  clienteConsultas.ensureQueryData(consultaCertificado(params['id']!));

const JUSTIFICATIVA_MAXIMA = 500;

/** RN009: a recusa, sempre com a justificativa, que o monitor vai ver. */
export function RecusaCertificado() {
  const { id = '' } = useParams();
  const { data: certificado } = useSuspenseQuery(consultaCertificado(id));
  const { register, handleSubmit, formState } = useForm({ defaultValues: { justificativa: '' } });
  const recusar = useAcaoCertificado(
    ({ justificativa }: { justificativa: string }) => recusarCertificado(id, justificativa),
    'Certificado recusado: o monitor foi avisado por e-mail.',
    caminhoCertificado(id, 'visualizacao'),
  );

  return (
    <div>
      <Voltar />
      <h1 className="h3 mb-1">Recusar certificado</h1>
      <p className="text-secondary">
        {certificado.monitorNome} · {certificado.materia} · semestre {certificado.semestre}
      </p>
      <Card className="shadow-sm">
        <Card.Body>
          <Form noValidate onSubmit={handleSubmit((campos) => recusar.mutate(campos))}>
            <Form.Group className="mb-3" controlId="justificativa">
              <Form.Label>Justificativa</Form.Label>
              <Form.Control
                as="textarea"
                rows={3}
                isInvalid={!!formState.errors.justificativa}
                {...register('justificativa', {
                  validate: (valor) => valor.trim() !== '' || 'Informe a justificativa da recusa',
                  maxLength: {
                    value: JUSTIFICATIVA_MAXIMA,
                    message: `Até ${JUSTIFICATIVA_MAXIMA} caracteres`,
                  },
                })}
              />
              <Form.Text>O monitor vê a justificativa.</Form.Text>
              <Form.Control.Feedback type="invalid">
                {formState.errors.justificativa?.message}
              </Form.Control.Feedback>
            </Form.Group>
            <div className="d-flex gap-2">
              <Button type="submit" variant="danger" disabled={recusar.isPending}>
                Recusar certificado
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
