import { Button, Card, Form } from 'react-bootstrap';
import { useForm } from 'react-hook-form';
import { Link } from 'react-router';
import { Voltar } from './Voltar';
import { CAMINHO_PESQUISA, gerarCertificados, ultimoSemestreTerminado } from './api';
import { useAcaoCertificado } from './useAcaoCertificado';

/** RN006: a coordenação pede a geração de um semestre que já terminou. */
export function GeracaoCertificados() {
  const { register, handleSubmit, formState } = useForm({
    defaultValues: { semestre: ultimoSemestreTerminado() },
  });
  const gerar = useAcaoCertificado(
    ({ semestre }: { semestre: string }) => gerarCertificados(semestre),
    'Geração concluída.',
    CAMINHO_PESQUISA,
  );

  return (
    <div>
      <Voltar />
      <h1 className="h3 mb-1">Gerar certificados</h1>
      <p className="text-secondary">
        Cada aluno aprovado num processo seletivo do semestre ganha um certificado aguardando aval.
        Quem já tem o certificado da matéria naquele semestre não ganha outro.
      </p>
      <Card className="shadow-sm">
        <Card.Body>
          <Form noValidate onSubmit={handleSubmit((campos) => gerar.mutate(campos))}>
            <Form.Group className="mb-3" controlId="semestre" style={{ maxWidth: '14rem' }}>
              <Form.Label>Semestre</Form.Label>
              <Form.Control
                isInvalid={!!formState.errors.semestre}
                {...register('semestre', {
                  pattern: { value: /^\d{4}\.[12]$/, message: 'Use o formato 2026.2' },
                })}
              />
              <Form.Control.Feedback type="invalid">
                {formState.errors.semestre?.message}
              </Form.Control.Feedback>
            </Form.Group>
            <div className="d-flex gap-2">
              <Button type="submit" disabled={gerar.isPending}>
                Gerar certificados
              </Button>
              <Link to={CAMINHO_PESQUISA} className="btn btn-outline-secondary">
                Cancelar
              </Link>
            </div>
          </Form>
        </Card.Body>
      </Card>
    </div>
  );
}
