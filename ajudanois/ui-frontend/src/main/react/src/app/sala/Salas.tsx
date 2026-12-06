import { Suspense } from 'react';
import { useSuspenseQuery } from '@tanstack/react-query';
import { Button, Card, Form, InputGroup, Nav } from 'react-bootstrap';
import { useForm } from 'react-hook-form';
import { Link, useSearchParams, type LoaderFunctionArgs } from 'react-router';
import { clienteConsultas, useAutenticacao, usuarioAtual } from '../../d5';
import { papeisDe } from '../navegacao';
import {
  CAMINHO_ENTRADA,
  CAMINHO_EXCLUIDAS,
  CAMINHO_NOVA_SALA,
  consultaMateriasParaSala,
  consultaMeusConvites,
  consultaSalas,
  type Aba,
  type Pesquisa,
} from './api';
import { ConvitesPendentes } from './ConvitesPendentes';
import { MateriasLecionadas } from './MateriasLecionadas';
import { TabelaSalas } from './TabelaSalas';

const ABAS: { valor: Aba; rotulo: string }[] = [
  { valor: 'ATIVAS', rotulo: 'Ativas' },
  { valor: 'ARQUIVADAS', rotulo: 'Arquivadas' },
];

/**
 * Página da F04 - Gerenciamento de salas ("Minhas salas"). Professores e coordenação veem as abas
 * Ativas e Arquivadas (e a coordenação, as excluídas recentemente) e criam salas; o aluno vê as
 * salas de que participa, os convites pendentes e entra por código. A busca fica na URL (RN014).
 */
function papeisAtuais() {
  return papeisDe(usuarioAtual()?.autorizacoes ?? []);
}

function consultaDaPagina(parametros: URLSearchParams, gestor: boolean) {
  const aba: Aba = parametros.get('aba') === 'ARQUIVADAS' ? 'ARQUIVADAS' : 'ATIVAS';
  const pesquisa: Pesquisa = {
    termo: parametros.get('termo') || undefined,
    aba: gestor ? aba : undefined,
  };
  return consultaSalas(pesquisa);
}

export const loader = ({ request }: LoaderFunctionArgs) => {
  const papeis = papeisAtuais();
  const coordenador = papeis.includes('COORDENADOR');
  const professor = papeis.includes('PROFESSOR');
  const gestor = coordenador || professor;
  const parametros = new URL(request.url).searchParams;
  return Promise.all([
    clienteConsultas.ensureQueryData(consultaDaPagina(parametros, gestor)),
    gestor ? null : clienteConsultas.ensureQueryData(consultaMeusConvites),
    professor && !coordenador ? clienteConsultas.ensureQueryData(consultaMateriasParaSala) : null,
  ]);
};

export function Salas() {
  const { autorizacoes } = useAutenticacao();
  const papeis = papeisDe(autorizacoes);
  const coordenador = papeis.includes('COORDENADOR');
  const gestor = coordenador || papeis.includes('PROFESSOR');

  const [parametros, setParametros] = useSearchParams();
  const aba: Aba = parametros.get('aba') === 'ARQUIVADAS' ? 'ARQUIVADAS' : 'ATIVAS';
  const termo = parametros.get('termo') ?? '';
  const consulta = useSuspenseQuery(consultaDaPagina(parametros, gestor));
  const { register, handleSubmit } = useForm({ values: { termo } });

  const filtrar = (chave: string, valor: string) => {
    const novos = new URLSearchParams(parametros);
    if (valor && !(chave === 'aba' && valor === 'ATIVAS')) novos.set(chave, valor);
    else novos.delete(chave);
    setParametros(novos);
  };

  return (
    <div>
      <div className="d-flex flex-wrap justify-content-between align-items-start gap-3 mb-4">
        <div>
          <h1 className="h3 mb-1">Minhas salas</h1>
          <p className="text-secondary mb-0">
            {gestor
              ? coordenador
                ? 'Todas as salas de monitoria. Cada sala pertence a uma matéria e reúne professores, monitores e alunos.'
                : 'As salas de que você participa. Cada sala pertence a uma matéria e reúne professores, monitores e alunos.'
              : 'As salas de monitoria de que você participa. Para entrar numa sala nova, use o código ou o QR Code que o professor passou.'}
          </p>
        </div>
        {gestor ? (
          <Link to={CAMINHO_NOVA_SALA} className="btn btn-primary">
            Nova sala
          </Link>
        ) : (
          <Link to={CAMINHO_ENTRADA} className="btn btn-primary">
            Entrar com código
          </Link>
        )}
      </div>

      {!gestor && <ConvitesPendentes />}
      {papeis.includes('PROFESSOR') && !coordenador && (
        <Suspense fallback={null}>
          <MateriasLecionadas />
        </Suspense>
      )}

      <Card className="shadow-sm">
        <Card.Header className="bg-white d-flex flex-wrap justify-content-between align-items-center gap-2">
          {gestor ? (
            <Nav variant="pills" activeKey={aba} aria-label="Situação">
              {ABAS.map((opcao) => (
                <Nav.Item key={opcao.valor}>
                  <Nav.Link eventKey={opcao.valor} onClick={() => filtrar('aba', opcao.valor)}>
                    {opcao.rotulo}
                  </Nav.Link>
                </Nav.Item>
              ))}
              {coordenador && (
                <Nav.Item>
                  <Nav.Link as={Link} to={CAMINHO_EXCLUIDAS}>
                    Excluídas recentemente
                  </Nav.Link>
                </Nav.Item>
              )}
            </Nav>
          ) : (
            <span className="fw-semibold">Salas de que participo</span>
          )}
          <Form
            role="search"
            onSubmit={handleSubmit((dados) => filtrar('termo', dados.termo.trim()))}
            style={{ maxWidth: '22rem' }}
          >
            <InputGroup size="sm">
              <Form.Control
                aria-label="Buscar por nome, matéria ou código da matéria"
                placeholder="Nome, matéria ou código"
                {...register('termo')}
              />
              <Button type="submit" variant="outline-secondary">
                Buscar
              </Button>
            </InputGroup>
          </Form>
        </Card.Header>
        <Card.Body className="p-0">
          {consulta.data?.length === 0 && (
            <p className="text-secondary p-4 mb-0">
              {termo
                ? 'Nenhuma sala encontrada com essa busca.'
                : gestor
                  ? aba === 'ATIVAS'
                    ? 'Nenhuma sala ativa. Crie a primeira pelo botão "Nova sala".'
                    : 'Nenhuma sala arquivada.'
                  : 'Você ainda não participa de nenhuma sala. Entre com o código que o professor passou.'}
            </p>
          )}
          {consulta.data && consulta.data.length > 0 && (
            <TabelaSalas salas={consulta.data} gestor={gestor} />
          )}
        </Card.Body>
      </Card>
    </div>
  );
}
