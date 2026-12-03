import { useSuspenseQuery } from '@tanstack/react-query';
import { Button, Card, Form, Nav } from 'react-bootstrap';
import { useForm } from 'react-hook-form';
import { useSearchParams } from 'react-router';
import { TabelaCertificados } from './TabelaCertificados';
import { consultaCertificados, type SituacaoCertificado } from './api';

const SITUACOES: { valor: SituacaoCertificado | ''; rotulo: string }[] = [
  { valor: '', rotulo: 'Todos' },
  { valor: 'AGUARDANDO_AVAL', rotulo: 'Aguardando aval' },
  { valor: 'DISPONIVEL', rotulo: 'Disponíveis' },
  { valor: 'RECUSADO', rotulo: 'Recusados' },
  { valor: 'CANCELADO', rotulo: 'Cancelados' },
];

/** A pesquisa da página, pelos filtros guardados na URL. */
export function consultaDaPagina(parametros: URLSearchParams) {
  return consultaCertificados({
    situacao: (parametros.get('situacao') as SituacaoCertificado | null) ?? undefined,
    semestre: parametros.get('semestre') ?? undefined,
    monitor: parametros.get('monitor') ?? undefined,
  });
}

interface Props {
  /** Professor e coordenação filtram pelo monitor e veem a coluna dele. */
  avaliador: boolean;
}

export function PainelCertificados({ avaliador }: Props) {
  const [parametros, setParametros] = useSearchParams();
  const situacao = parametros.get('situacao') ?? '';
  const { data: certificados } = useSuspenseQuery(consultaDaPagina(parametros));
  const { register, handleSubmit } = useForm({
    values: {
      semestre: parametros.get('semestre') ?? '',
      monitor: parametros.get('monitor') ?? '',
    },
  });

  const filtrar = (valores: Record<string, string>) => {
    const novos = new URLSearchParams(parametros);
    for (const [chave, valor] of Object.entries(valores)) {
      if (valor.trim()) novos.set(chave, valor.trim());
      else novos.delete(chave);
    }
    setParametros(novos);
  };

  return (
    <Card className="shadow-sm">
      <Card.Header className="bg-body">
        <Nav variant="pills" className="flex-wrap gap-1 mb-3">
          {SITUACOES.map(({ valor, rotulo }) => (
            <Nav.Item key={rotulo}>
              <Nav.Link active={situacao === valor} onClick={() => filtrar({ situacao: valor })}>
                {rotulo}
              </Nav.Link>
            </Nav.Item>
          ))}
        </Nav>
        <Form className="d-flex flex-wrap gap-2" onSubmit={handleSubmit(filtrar)}>
          <Form.Control
            aria-label="Semestre"
            placeholder="Semestre, ex.: 2026.2"
            style={{ maxWidth: '14rem' }}
            {...register('semestre')}
          />
          {avaliador && (
            <Form.Control
              aria-label="Monitor"
              placeholder="Nome ou e-mail do monitor"
              style={{ maxWidth: '20rem' }}
              {...register('monitor')}
            />
          )}
          <Button type="submit" variant="outline-primary">
            Buscar
          </Button>
        </Form>
      </Card.Header>
      {certificados.length === 0 ? (
        <Card.Body>
          <p className="text-secondary mb-0">Nenhum certificado encontrado.</p>
        </Card.Body>
      ) : (
        <TabelaCertificados certificados={certificados} comMonitor={avaliador} />
      )}
    </Card>
  );
}
