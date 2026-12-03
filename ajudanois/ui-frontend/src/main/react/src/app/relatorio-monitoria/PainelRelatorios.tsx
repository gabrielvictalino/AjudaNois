import { useSuspenseQuery } from '@tanstack/react-query';
import { Button, Card, Form, InputGroup, Nav } from 'react-bootstrap';
import { useForm } from 'react-hook-form';
import { useSearchParams } from 'react-router';
import { FiltroSala } from './FiltroSala';
import { TabelaRelatorios } from './TabelaRelatorios';
import { consultaRelatorios, type SituacaoRelatorio } from './api';

const SITUACOES: { valor: SituacaoRelatorio | ''; rotulo: string; deAutor?: boolean }[] = [
  { valor: '', rotulo: 'Todos' },
  { valor: 'RASCUNHO', rotulo: 'Rascunhos', deAutor: true },
  { valor: 'ENVIADO', rotulo: 'Enviados' },
  { valor: 'EXCLUIDO', rotulo: 'Excluídos' },
];

/** Professor e coordenação leem relatórios de salas; o monitor, os seus. */
export function lePorSala(papeis: string[]): boolean {
  return papeis.includes('COORDENADOR') || papeis.includes('PROFESSOR');
}

/** A pesquisa da página, pelos filtros guardados na URL. */
export function consultaDaPagina(parametros: URLSearchParams) {
  return consultaRelatorios({
    sala: parametros.get('sala') ?? parametros.get('filtroSala') ?? undefined,
    monitor: parametros.get('monitor') ?? undefined,
    situacao: (parametros.get('situacao') as SituacaoRelatorio | null) ?? undefined,
  });
}

interface Props {
  /** Sala da aba; sem ela, quem lê salas pode escolher a sala no filtro. */
  sala?: string;
  /** Filtros por sala e por monitor (RN002). */
  filtrosDeLeitor: boolean;
  /** Mostra a opção "Rascunhos", que só faz sentido para o monitor. */
  comRascunhos: boolean;
}

export function PainelRelatorios({ sala, filtrosDeLeitor, comRascunhos }: Props) {
  const [parametros, setParametros] = useSearchParams();
  const situacao = parametros.get('situacao') ?? '';
  const monitor = parametros.get('monitor') ?? '';
  const { data: relatorios } = useSuspenseQuery(consultaDaPagina(parametros));
  const { register, handleSubmit } = useForm({ values: { monitor } });

  const filtrar = (chave: string, valor: string) => {
    const novos = new URLSearchParams(parametros);
    if (valor) novos.set(chave, valor);
    else novos.delete(chave);
    setParametros(novos);
  };

  const filtrado = !!(situacao || monitor || parametros.get('filtroSala'));

  return (
    <Card className="shadow-sm">
      <Card.Header className="bg-white d-flex flex-wrap justify-content-between align-items-center gap-2">
        <Nav variant="pills" activeKey={situacao} aria-label="Situação">
          {SITUACOES.filter((opcao) => comRascunhos || !opcao.deAutor).map((opcao) => (
            <Nav.Item key={opcao.valor}>
              <Nav.Link eventKey={opcao.valor} onClick={() => filtrar('situacao', opcao.valor)}>
                {opcao.rotulo}
              </Nav.Link>
            </Nav.Item>
          ))}
        </Nav>
        {filtrosDeLeitor && (
          <div className="d-flex flex-wrap gap-2">
            {!sala && (
              <FiltroSala
                valor={parametros.get('filtroSala') ?? ''}
                aoEscolher={(valor) => filtrar('filtroSala', valor)}
              />
            )}
            <Form
              role="search"
              onSubmit={handleSubmit((dados) => filtrar('monitor', dados.monitor.trim()))}
              style={{ maxWidth: '18rem' }}
            >
              <InputGroup size="sm">
                <Form.Control
                  aria-label="Buscar pelo monitor"
                  placeholder="Nome ou e-mail do monitor"
                  {...register('monitor')}
                />
                <Button type="submit" variant="outline-secondary">
                  Buscar
                </Button>
              </InputGroup>
            </Form>
          </div>
        )}
      </Card.Header>
      <Card.Body className="p-0">
        {relatorios.length === 0 ? (
          <p className="text-secondary p-4 mb-0">
            {filtrado ? 'Nenhum relatório encontrado.' : 'Nenhum relatório por aqui ainda.'}
          </p>
        ) : (
          <TabelaRelatorios relatorios={relatorios} sala={sala} />
        )}
      </Card.Body>
    </Card>
  );
}
