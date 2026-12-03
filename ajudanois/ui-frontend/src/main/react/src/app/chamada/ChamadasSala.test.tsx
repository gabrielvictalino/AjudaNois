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

const CHAMADA = {
  identificador: '7',
  titulo: 'Monitoria de 12/11',
  dia: '2026-11-12',
  forma: 'PELO_LINK',
  situacao: 'ABERTA',
  abertaEm: '2026-11-12T14:00:00',
  encerradaEm: null,
  quantidadeAlunos: 3,
  quantidadePresentes: 1,
};

function simularBackend(papel: string, autorizacao: string) {
  vi.stubGlobal(
    'fetch',
    vi.fn(async (caminho: string) => {
      if (caminho.startsWith('/backend/administrativo/sala/1/visualizacao')) {
        return Response.json(sala(papel));
      }
      if (caminho.startsWith('/backend/sala/chamada/pesquisa')) {
        return Response.json({ resultado: { projecoes: [CHAMADA], total: 1 } });
      }
      if (caminho.startsWith('/backend/sala/chamada/frequencia')) {
        return Response.json({ sala: '1', nomeSala: 'Algoritmos · Turma A', chamadasEncerradas: 0, alunos: [] });
      }
      if (caminho.startsWith('/backend/sala/chamada/minha-presenca')) {
        return Response.json({
          sala: '1',
          nomeSala: 'Algoritmos · Turma A',
          naSala: true,
          presencas: 3,
          chamadas: 4,
          percentual: 75,
          chamadasDoAluno: [
            { identificador: '7', dia: '2026-11-12', titulo: 'Monitoria de 12/11', situacao: 'ENCERRADA', presente: false },
          ],
        });
      }
      return Response.json({ usuario: 'quem@ajudanois.edu', autorizacoes: [autorizacao] });
    }),
  );
}

describe('F11 - Aba Presença da sala', () => {
  beforeEach(() => clienteConsultas.clear());

  afterEach(() => {
    clienteConsultas.clear();
    vi.unstubAllGlobals();
  });

  it('o professor vê as chamadas da sala e o botão de abrir chamada', async () => {
    simularBackend('PROFESSOR', 'PROFESSOR');
    renderizar('/sala/chamada/pesquisa?sala=1');
    expect(await screen.findByText('Monitoria de 12/11')).toBeInTheDocument();
    expect(screen.getByText('1 de 3')).toBeInTheDocument();
    expect(screen.getByRole('link', { name: 'Ver chamada' })).toHaveAttribute(
      'href',
      '/sala/chamada/7/visualizacao',
    );
    expect(screen.getByRole('link', { name: 'Abrir chamada' })).toHaveAttribute(
      'href',
      '/sala/chamada/abertura?sala=1',
    );
  });

  it('o botão Resumo de presença leva ao resumo da sala', async () => {
    simularBackend('PROFESSOR', 'PROFESSOR');
    const roteador = renderizar('/sala/chamada/pesquisa?sala=1');
    await userEvent.click(await screen.findByRole('link', { name: 'Resumo de presença' }));
    expect(await screen.findByRole('heading', { name: 'Resumo de presença' })).toBeInTheDocument();
    expect(roteador.state.location.pathname).toBe('/sala/chamada/frequencia');
    expect(roteador.state.location.search).toBe('?sala=1');
  });

  it('o aluno vê o próprio percentual e as chamadas', async () => {
    simularBackend('ALUNO', 'ALUNO');
    renderizar('/sala/chamada/pesquisa?sala=1');
    expect(await screen.findByText('75%')).toBeInTheDocument();
    expect(screen.getByText('3 de 4 chamadas encerradas')).toBeInTheDocument();
    expect(screen.getByText('Ausente')).toBeInTheDocument();
    expect(screen.queryByRole('link', { name: 'Abrir chamada' })).not.toBeInTheDocument();
  });
});
