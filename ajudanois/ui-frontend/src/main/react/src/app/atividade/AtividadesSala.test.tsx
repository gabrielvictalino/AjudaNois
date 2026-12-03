import { QueryClientProvider } from '@tanstack/react-query';
import { render, screen } from '@testing-library/react';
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

const HELENA = { email: 'helena@ajudanois.edu', nome: 'Helena Prado' };

function sala(papel: string) {
  return {
    identificador: '1',
    nome: 'Algoritmos · Turma A',
    descricao: null,
    materia: '1',
    materiaCodigo: '00008',
    materiaNome: 'Algoritmos',
    materiaArquivada: false,
    professores: [HELENA],
    monitores: [],
    alunos: [],
    maximoMonitores: null,
    codigoConvite: null,
    convites: [],
    criadaPor: HELENA,
    situacao: 'ATIVA',
    excluidaEm: null,
    prazoRestauracao: null,
    papel,
    autorizacoes: {},
  };
}

const NAO_ACEITA = {
  aceita: false,
  penalidade: 'NENHUMA',
  percentualPorDia: null,
  notaMaxima: null,
  prazoFinal: null,
};

function atividade(extra: object) {
  return {
    identificador: '4',
    titulo: 'Lista 1 · Recursão',
    prazo: '2026-12-10T23:59:00',
    publicadaEm: '2026-12-01T10:00:00',
    quantidadeQuestoes: 3,
    totalPontos: 10,
    correcaoAutomatica: false,
    atraso: NAO_ACEITA,
    prazoTerminou: false,
    recebeEntregas: true,
    entregas: 0,
    aguardandoCorrecao: 0,
    minhaSituacao: null,
    minhaEntrega: null,
    ...extra,
  };
}

function simularBackend(papel: string, atividades: object[], gerencia: boolean) {
  vi.stubGlobal(
    'fetch',
    vi.fn(async (caminho: string) => {
      if (caminho.startsWith('/backend/administrativo/sala/1/visualizacao')) {
        return Response.json(sala(papel));
      }
      if (caminho.startsWith('/backend/sala/atividade/sala')) {
        return Response.json({
          sala: '1',
          nomeSala: 'Algoritmos · Turma A',
          situacaoSala: 'ATIVA',
          gerencia,
          podePublicar: gerencia,
          alunos: 3,
          atividades,
        });
      }
      return Response.json({ usuario: 'quem@ajudanois.edu', autorizacoes: [papel] });
    }),
  );
}

describe('F05 - Aba Atividades da sala', () => {
  beforeEach(() => clienteConsultas.clear());

  afterEach(() => {
    clienteConsultas.clear();
    vi.unstubAllGlobals();
  });

  it('a professora vê as entregas e o botão de nova atividade', async () => {
    simularBackend('PROFESSOR', [atividade({ entregas: 2, aguardandoCorrecao: 1 })], true);
    renderizar('/sala/atividade/pesquisa?sala=1');
    expect(await screen.findByRole('link', { name: 'Lista 1 · Recursão' })).toHaveAttribute(
      'href',
      '/sala/atividade/4/visualizacao',
    );
    expect(screen.getByText('2 de 3')).toBeInTheDocument();
    expect(screen.getByRole('link', { name: 'Nova atividade' })).toHaveAttribute(
      'href',
      '/sala/atividade/inclusao?sala=1',
    );
    expect(screen.getByRole('link', { name: 'Acompanhar entregas' })).toHaveAttribute(
      'href',
      '/sala/atividade/4/acompanhamento',
    );
  });

  it('o aluno vê a própria situação e responde, sem publicar', async () => {
    simularBackend('ALUNO', [atividade({ minhaSituacao: 'PENDENTE' })], false);
    renderizar('/sala/atividade/pesquisa?sala=1');
    expect(await screen.findByText('Pendente')).toBeInTheDocument();
    expect(screen.getByRole('link', { name: 'Responder' })).toHaveAttribute(
      'href',
      '/sala/atividade/4/entrega',
    );
    expect(screen.queryByRole('link', { name: 'Nova atividade' })).not.toBeInTheDocument();
  });

  it('o aluno vê a nota da atividade corrigida', async () => {
    simularBackend(
      'ALUNO',
      [
        atividade({
          minhaSituacao: 'CORRIGIDA',
          minhaEntrega: {
            identificador: '9',
            entregueEm: '2026-12-11T10:00:00',
            atrasada: true,
            nota: { calculada: 9, desconto: 1, valor: 8, diasAtraso: 1 },
          },
        }),
      ],
      false,
    );
    renderizar('/sala/atividade/pesquisa?sala=1');
    expect(await screen.findByText('Corrigida')).toBeInTheDocument();
    expect(screen.getByText('Entregue com atraso')).toBeInTheDocument();
    expect(screen.getByText('8,00')).toBeInTheDocument();
    expect(screen.getByRole('link', { name: 'Ver entrega' })).toHaveAttribute(
      'href',
      '/sala/entrega/9/visualizacao',
    );
  });
});
