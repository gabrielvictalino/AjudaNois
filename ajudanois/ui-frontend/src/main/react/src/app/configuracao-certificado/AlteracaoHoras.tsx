import { useSuspenseQuery } from '@tanstack/react-query';
import { Alert, Button, Card, Form } from 'react-bootstrap';
import { useForm } from 'react-hook-form';
import { Link, useParams } from 'react-router';
import { clienteConsultas } from '../../d5';
import { Voltar } from './Voltar';
import { alterarHoras, CAMINHO_CONFIGURACOES, consultaHoras, type ConfiguracaoHoras } from './api';
import { useSalvarConfiguracao } from './useSalvarConfiguracao';

export const loader = () => clienteConsultas.ensureQueryData(consultaHoras);

const inteiroPositivo = (mensagem: string) => ({
  valueAsNumber: true as const,
  validate: (valor: number) => (Number.isInteger(valor) && valor > 0) || mensagem,
});

/** RN003: só a coordenação define as horas; valem as do dia da inscrição no processo (RN004). */
export function AlteracaoHoras() {
  const { id = '' } = useParams();
  const { data } = useSuspenseQuery(consultaHoras);
  const { register, handleSubmit, formState } = useForm<ConfiguracaoHoras>({
    values: data.agregado ?? { horasPorMonitoria: 10, monitoriasComHoras: 2 },
  });
  const erros = formState.errors;
  const salvar = useSalvarConfiguracao(
    (configuracao: ConfiguracaoHoras) => alterarHoras(id, configuracao),
    'Configuração de horas alterada.',
  );

  return (
    <div>
      <Voltar />
      <h1 className="h3 mb-4">Alterar horas complementares</h1>
      <Alert variant="info">
        As horas novas valem para quem se inscrever num processo seletivo a partir de agora. Quem já
        se inscreveu fica com as horas do dia da inscrição.
      </Alert>
      <Card className="shadow-sm">
        <Card.Body>
          <Form noValidate onSubmit={handleSubmit((campos) => salvar.mutate(campos))}>
            <Form.Group
              className="mb-3"
              controlId="horasPorMonitoria"
              style={{ maxWidth: '16rem' }}
            >
              <Form.Label>Horas por monitoria</Form.Label>
              <Form.Control
                type="number"
                min={1}
                isInvalid={!!erros.horasPorMonitoria}
                {...register(
                  'horasPorMonitoria',
                  inteiroPositivo(
                    'As horas por monitoria devem ser um número inteiro maior que zero',
                  ),
                )}
              />
              <Form.Control.Feedback type="invalid">
                {erros.horasPorMonitoria?.message}
              </Form.Control.Feedback>
            </Form.Group>
            <Form.Group
              className="mb-3"
              controlId="monitoriasComHoras"
              style={{ maxWidth: '16rem' }}
            >
              <Form.Label>Monitorias que rendem horas</Form.Label>
              <Form.Control
                type="number"
                min={1}
                isInvalid={!!erros.monitoriasComHoras}
                {...register(
                  'monitoriasComHoras',
                  inteiroPositivo(
                    'O limite de monitorias com horas deve ser um número inteiro maior que zero',
                  ),
                )}
              />
              <Form.Text>O limite vale para todo o curso do aluno.</Form.Text>
              <Form.Control.Feedback type="invalid">
                {erros.monitoriasComHoras?.message}
              </Form.Control.Feedback>
            </Form.Group>
            <div className="d-flex gap-2">
              <Button type="submit" disabled={salvar.isPending}>
                Salvar
              </Button>
              <Link to={CAMINHO_CONFIGURACOES} className="btn btn-outline-secondary">
                Cancelar
              </Link>
            </div>
          </Form>
        </Card.Body>
      </Card>
    </div>
  );
}
