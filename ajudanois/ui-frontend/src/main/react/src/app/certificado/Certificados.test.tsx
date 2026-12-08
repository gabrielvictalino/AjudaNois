import { QueryClientProvider } from '@tanstack/react-query';
import { render, screen } from '@testing-library/react';
import userEvent from '@testing-library/user-event';
import { createMemoryRouter } from 'react-router';
import { RouterProvider } from 'react-router/dom';
import { clienteConsultas } from '../../d5';
import { rotas } from '../rotas';

function renderizar(caminho: string) {
  const roteador = createMemoryRouter(rotas, { initialEntries: [caminho] });
  render(
    <QueryClientProvider client={clienteConsultas}>
      <RouterProvider router={roteador} />
    </QueryClientProvider>,
  );
  return roteador;
}

const NENHUMA = {
  incluir: false,
  buscar: false,
  alterar: false,
  excluir: false,
  gerar: false,
  aprovar: false,
  recusar: false,
  reabrir: false,
  reemitir: false,
  cancelar: false,
  baixar: false,
  verHistorico: false,
};

const CERTIFICADO = {
  identificador: '1',
  codigo: null,
  monitor: 'bruno@aluno.edu',
  monitorNome: 'Bruno Costa',
  materia: '00008 · Algoritmos e estrutura de dados',
  semestre: '2026.2',
  situacao: 'AGUARDANDO_AVAL',
  horas: null,
  emitidoEm: null,
  versao: 1,
};

const DETALHES = {
  ...CERTIFICADO,
  salas: ['Algoritmos · Turma A'],
  assinaturaNome: null,
  assinaturaCargo: null,
  aprovadoPor: null,
  observacao: null,
  justificativaRecusa: null,
  previaAval: { horasPrevistas: 10, monitoriasComHorasUsadas: 0, limiteMonitorias: 2 },
  historico: [{ tipo: 'GERACAO', data: '2026-12-31T23:00:00', responsavel: 'Sistema' }],
};

function simularBackend(papel: string, certificado: object, detalhes: object = {}) {
  const chamadas: string[] = [];
  vi.stubGlobal(
    'fetch',
    vi.fn(async (caminho: string) => {
      chamadas.push(caminho);
      if (caminho.startsWith('/backend/certificacao/certificado/pesquisa')) {
        return Response.json({ resultado: { projecoes: [CERTIFICADO], total: 1 } });
      }
      if (caminho.startsWith('/backend/certificacao/certificado/resumo')) {
        return Response.json({ monitoriasComHorasUsadas: 1, limiteMonitorias: 2, totalHoras: 10 });
      }
      if (caminho.startsWith('/backend/certificacao/certificado/1/visualizacao')) {
        return Response.json({ ...DETALHES, autorizacoes: { ...NENHUMA, ...detalhes } });
      }
      if (caminho.startsWith('/backend/certificacao/certificado/verificacao')) {
        return Response.json({
          codigo: 'AN-2027-001',
          resultado: 'VALIDO',
          monitor: 'Bruno Costa',
          materia: 'Algoritmos',
          semestre: '2026.2',
          horas: 10,
          emitidoEm: '2027-01-05',
        });
      }
      return Response.json({
        usuario: 'bruno@aluno.edu',
        autorizacoes: [papel],
        certificado: { ...NENHUMA, ...certificado },
      });
    }),
  );
  return chamadas;
}

describe('F08 - Certificados de monitoria', () => {
  beforeEach(() => clienteConsultas.clear());

  afterEach(() => {
    clienteConsultas.clear();
    vi.unstubAllGlobals();
  });

  it('mostra ao monitor os próprios certificados, o resumo das horas e o "em análise"', async () => {
    simularBackend('ALUNO', { buscar: true });
    renderizar('/certificacao/certificado/pesquisa');
    expect(await screen.findByText('1 de 2')).toBeInTheDocument();
    expect(screen.getByText('10 horas')).toBeInTheDocument();
    expect(screen.getByText('Em análise')).toBeInTheDocument();
    expect(screen.queryByText('Monitor')).not.toBeInTheDocument();
  });

  it('não mostra certificados nem ações ao aluno que não é monitor', async () => {
    const chamadas = simularBackend('ALUNO', {});
    renderizar('/certificacao/certificado/pesquisa');
    expect(await screen.findByText(/Os certificados são dos monitores/)).toBeInTheDocument();
    expect(chamadas.some((caminho) => caminho.includes('/pesquisa'))).toBe(false);
  });

  it('dá à coordenação a geração e a coluna do monitor', async () => {
    simularBackend('COORDENADOR', {
      buscar: true,
      gerar: true,
      aprovar: true,
      recusar: true,
      verHistorico: true,
    });
    renderizar('/certificacao/certificado/pesquisa');
    expect(await screen.findByText('Bruno Costa')).toBeInTheDocument();
    expect(screen.getByText('Aguardando aval')).toBeInTheDocument();
    expect(screen.getByText('Gerar certificados agora')).toBeInTheDocument();
  });

  it('mostra à coordenação a prévia do aval, o histórico e os botões de decisão', async () => {
    simularBackend(
      'COORDENADOR',
      { buscar: true, aprovar: true },
      {
        buscar: true,
        aprovar: true,
        recusar: true,
        verHistorico: true,
      },
    );
    renderizar('/certificacao/certificado/1/visualizacao');
    expect(await screen.findByText(/Vai receber 10 horas/)).toBeInTheDocument();
    expect(screen.getByText('Histórico')).toBeInTheDocument();
    expect(screen.getByRole('link', { name: 'Aprovar' })).toBeInTheDocument();
    expect(screen.getByRole('link', { name: 'Recusar' })).toBeInTheDocument();
    expect(screen.queryByText('Baixar PDF')).not.toBeInTheDocument();
  });

  it('mostra ao professor os certificados, sem o resumo das horas do monitor', async () => {
    const chamadas = simularBackend('PROFESSOR', { buscar: true, verHistorico: true });
    renderizar('/certificacao/certificado/pesquisa');
    expect(await screen.findByText('Bruno Costa')).toBeInTheDocument();
    expect(chamadas.some((caminho) => caminho.includes('/resumo'))).toBe(false);
  });

  it('mostra ao professor o histórico, sem os botões de decisão', async () => {
    const acompanha = { buscar: true, verHistorico: true };
    simularBackend('PROFESSOR', acompanha, acompanha);
    renderizar('/certificacao/certificado/1/visualizacao');
    expect(await screen.findByText('Histórico')).toBeInTheDocument();
    expect(screen.queryByRole('link', { name: 'Aprovar' })).not.toBeInTheDocument();
    expect(screen.queryByRole('link', { name: 'Recusar' })).not.toBeInTheDocument();
  });

  it('exige a justificativa da recusa', async () => {
    simularBackend('COORDENADOR', { buscar: true, aprovar: true }, { buscar: true, recusar: true });
    renderizar('/certificacao/certificado/1/recusa');
    await userEvent.click(await screen.findByRole('button', { name: 'Recusar certificado' }));
    expect(await screen.findByText('Informe a justificativa da recusa')).toBeInTheDocument();
  });

  it('verifica o código sem login', async () => {
    vi.stubGlobal(
      'fetch',
      vi.fn(async (caminho: string) => {
        if (caminho.startsWith('/backend/certificacao/certificado/verificacao')) {
          return Response.json({
            codigo: 'AN-2027-001',
            resultado: 'VALIDO',
            monitor: 'Bruno Costa',
            materia: 'Algoritmos',
            semestre: '2026.2',
            horas: 10,
            emitidoEm: '2027-01-05',
          });
        }
        return new Response(null, { status: 401 });
      }),
    );
    renderizar('/certificacao/certificado/verificacao?codigo=an-2027-001');
    expect(await screen.findByText('Certificado válido')).toBeInTheDocument();
    expect(screen.getByText(/emitido em 05\/01\/2027/)).toBeInTheDocument();
  });
});
