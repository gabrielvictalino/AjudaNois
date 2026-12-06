import { QueryClientProvider } from '@tanstack/react-query';
import { render, screen, within } from '@testing-library/react';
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

const SALA = {
  identificador: '1',
  nome: 'Algoritmos · Turma A',
  materiaCodigo: '00008',
  materiaNome: 'Algoritmos e estrutura de dados',
  situacao: 'ATIVA',
  prazoRestauracao: null,
  quantidadeAlunos: 3,
  quantidadeMonitores: 0,
  maximoMonitores: 2,
};

function simularBackend(usuario: string, papel: string) {
  const fetchFalso = vi.fn(async (caminho: string) => {
    if (caminho.startsWith('/backend/administrativo/sala/pesquisa')) {
      return Response.json({ resultado: { projecoes: [SALA], total: 1 } });
    }
    if (caminho.startsWith('/backend/administrativo/sala/convites')) {
      return Response.json([
        {
          sala: '2',
          nome: 'Cálculo · Turma B',
          materiaCodigo: '00030',
          materiaNome: 'Cálculo I',
          enviadoEm: '2026-12-03',
        },
      ]);
    }
    if (caminho.startsWith('/backend/administrativo/sala/materias')) {
      return Response.json([]);
    }
    if (caminho.startsWith('/backend/administrativo/sala/1/visualizacao')) {
      return Response.json({
        identificador: '1',
        nome: 'Algoritmos · Turma A',
        descricao: null,
        materia: '1',
        materiaCodigo: '00008',
        materiaNome: 'Algoritmos e estrutura de dados',
        materiaArquivada: false,
        materiaBloqueada: false,
        professores: [{ email: 'helena@ajudanois.edu', nome: 'Helena Prado' }],
        monitores: [],
        alunos: [],
        maximoMonitores: 2,
        codigoConvite: 'ALG-7K2Q',
        convites: [],
        criadaPor: { email: 'helena@ajudanois.edu', nome: 'Helena Prado' },
        situacao: 'ATIVA',
        excluidaEm: null,
        prazoRestauracao: null,
        papel: 'PROFESSOR',
        autorizacoes: {
          incluir: true,
          buscar: true,
          alterar: true,
          excluir: false,
          gerenciar: true,
          arquivar: true,
          desarquivar: false,
          gerarCodigo: true,
          convidar: true,
          removerAluno: true,
          restaurar: false,
          sair: false,
        },
      });
    }
    return Response.json({ usuario, autorizacoes: [papel] });
  });
  vi.stubGlobal('fetch', fetchFalso);
  return fetchFalso;
}

describe('F04 - Gerenciamento de salas', () => {
  beforeEach(() => {
    // O roteador do navegador, criado quando `rotas.tsx` é importado, já consultou a sessão sem
    // o fetch falso; limpamos o cache para a consulta valer.
    clienteConsultas.clear();
  });

  afterEach(() => {
    clienteConsultas.clear();
    vi.unstubAllGlobals();
  });

  it('mostra as salas da professora com as abas, a ocupação e os links de cada sala', async () => {
    const fetchFalso = simularBackend('helena@ajudanois.edu', 'PROFESSOR');
    renderizar('/administrativo/sala/pesquisa');

    expect(await screen.findByRole('heading', { name: 'Minhas salas' })).toBeInTheDocument();
    const link = await screen.findByRole('link', { name: 'Algoritmos · Turma A' });
    expect(link).toHaveAttribute('href', '/administrativo/sala/1/visualizacao');
    const linha = link.closest('tr')!;
    expect(within(linha).getByText('0 de 2')).toBeInTheDocument();
    expect(within(linha).getByRole('link', { name: 'Pessoas' })).toHaveAttribute(
      'href',
      '/administrativo/sala/1/participantes',
    );
    expect(screen.getByRole('button', { name: 'Arquivadas' })).toBeInTheDocument();
    // Excluídas recentemente é só da coordenação (RN012)
    expect(screen.queryByRole('link', { name: 'Excluídas recentemente' })).not.toBeInTheDocument();
    expect(fetchFalso).toHaveBeenCalledWith(
      expect.stringContaining('aba=ATIVAS'),
      expect.anything(),
    );
  });

  it('leva o botão "Nova sala" à página de criação', async () => {
    simularBackend('coordenacao@ajudanois.edu', 'COORDENADOR');
    const roteador = renderizar('/administrativo/sala/pesquisa');

    expect(await screen.findByRole('link', { name: 'Excluídas recentemente' })).toHaveAttribute(
      'href',
      '/administrativo/sala/excluidas',
    );
    await userEvent.click(screen.getByRole('link', { name: 'Nova sala' }));

    expect(await screen.findByRole('heading', { name: 'Nova sala' })).toBeInTheDocument();
    expect(roteador.state.location.pathname).toBe('/administrativo/sala/inclusao');
  });

  it('mostra ao aluno os convites pendentes e a entrada por código', async () => {
    simularBackend('lucas@aluno.edu', 'ALUNO');
    const roteador = renderizar('/administrativo/sala/pesquisa');

    expect(await screen.findByText('Cálculo · Turma B')).toBeInTheDocument();
    expect(screen.getByRole('button', { name: 'Aceitar' })).toBeInTheDocument();
    expect(await screen.findByRole('link', { name: 'Algoritmos · Turma A' })).toBeInTheDocument();
    // O aluno não vê o máximo de monitores (RN005)
    expect(screen.queryByText('0 de 2')).not.toBeInTheDocument();

    await userEvent.click(screen.getByRole('link', { name: 'Entrar com código' }));
    expect(await screen.findByRole('heading', { name: 'Entrar numa sala' })).toBeInTheDocument();
    expect(roteador.state.location.pathname).toBe('/administrativo/sala/entrada');
  });

  it('leva a aba Pessoas à página de participantes da sala', async () => {
    simularBackend('helena@ajudanois.edu', 'PROFESSOR');
    const roteador = renderizar('/administrativo/sala/participantes?sala=1');

    await vi.waitFor(() =>
      expect(roteador.state.location.pathname).toBe('/administrativo/sala/1/participantes'),
    );
    expect(
      await screen.findByRole('img', { name: 'QR Code de convite da sala Algoritmos · Turma A' }),
    ).toBeInTheDocument();
  });
});
