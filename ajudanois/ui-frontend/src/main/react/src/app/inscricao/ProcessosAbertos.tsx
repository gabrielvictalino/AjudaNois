import { useSuspenseQuery } from '@tanstack/react-query';
import { Button, Card, Form, InputGroup } from 'react-bootstrap';
import { useForm } from 'react-hook-form';
import { Link, useSearchParams, type LoaderFunctionArgs } from 'react-router';
import { clienteConsultas } from '../../d5';
import { consultaProcessosAbertos } from './api';
import { TabelaProcessosAbertos } from './TabelaProcessosAbertos';

const consultaDaPagina = (parametros: URLSearchParams) =>
  consultaProcessosAbertos(parametros.get('termo') ?? '');

export const loader = ({ request }: LoaderFunctionArgs) =>
  clienteConsultas.ensureQueryData(consultaDaPagina(new URL(request.url).searchParams));

/**
 * Página da F03 para o aluno (RN007): os processos com inscrições abertas e aqueles em que ele se
 * inscreveu, com a situação da inscrição e a busca por título ou matéria.
 */
export function ProcessosAbertos() {
  const [parametros, setParametros] = useSearchParams();
  const termo = parametros.get('termo') ?? '';
  const { data: processos } = useSuspenseQuery(consultaDaPagina(parametros));
  const { register, handleSubmit } = useForm({ values: { termo } });

  const buscar = (novoTermo: string) => {
    const novos = new URLSearchParams(parametros);
    if (novoTermo) novos.set('termo', novoTermo);
    else novos.delete('termo');
    setParametros(novos);
  };

  return (
    <div>
      <div className="d-flex flex-wrap justify-content-between align-items-start gap-3 mb-4">
        <div>
          <h1 className="h3 mb-1">Processos abertos</h1>
          <p className="text-secondary mb-0">
            Inscreva-se nos processos seletivos de monitoria e acompanhe as suas inscrições. Para se
            inscrever, envie antes o histórico acadêmico deste semestre.
          </p>
        </div>
        <Link to="/selecao/historico-academico/visualizacao" className="btn btn-outline-primary">
          Meu histórico acadêmico
        </Link>
      </div>

      <Card className="shadow-sm">
        <Card.Header className="bg-white d-flex justify-content-end">
          <Form
            role="search"
            onSubmit={handleSubmit((dados) => buscar(dados.termo.trim()))}
            style={{ maxWidth: '20rem' }}
          >
            <InputGroup size="sm">
              <Form.Control
                aria-label="Buscar por título ou matéria"
                placeholder="Buscar por título ou matéria"
                {...register('termo')}
              />
              <Button type="submit" variant="outline-secondary">
                Buscar
              </Button>
            </InputGroup>
          </Form>
        </Card.Header>
        <Card.Body className="p-0">
          {processos.length === 0 ? (
            <p className="text-secondary p-4 mb-0">
              {termo
                ? 'Nenhum processo encontrado com essa busca.'
                : 'Nenhum processo seletivo com inscrições abertas no momento.'}
            </p>
          ) : (
            <TabelaProcessosAbertos processos={processos} />
          )}
        </Card.Body>
      </Card>
    </div>
  );
}
