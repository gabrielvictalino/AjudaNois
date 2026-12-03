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

const AUTORIZACOES = {
  incluir: true,
  buscar: true,
  alterar: true,
  excluir: true,
  visualizar: true,
  enviar: true,
};

const RELATORIOS = [
  {
    identificador: '2',
    sala: '1',
    salaNome: 'Algoritmos · Turma A',
    monitor: 'bruno@aluno.edu',
    monitorNome: 'Bruno Costa',
    titulo: 'Relatório de outubro',
    inicio: '2026-10-01',
    fim: '2026-10-31',
    situacao: 'ENVIADO',
    enviadoEm: '2026-11-03T14:30:00',
    excluidoEm: null,
  },
  {
    identificador: '1',
    sala: '1',
    salaNome: null,
    monitor: 'bruno@aluno.edu',
    monitorNome: 'Bruno Costa',
    titulo: null,
    inicio: null,
    fim: null,
    situacao: 'EXCLUIDO',
    enviadoEm: '2026-10-03T09:00:00',
    excluidoEm: '2026-11-15T09:10:00',
  },
];

function simularBackend(papel: string, autorizacoes: object) {
  vi.stubGlobal(
    'fetch',
    vi.fn(async (caminho: string) => {
      if (caminho.startsWith('/backend/sala/relatorio-monitoria/pesquisa')) {
        return Response.json({ resultado: { projecoes: RELATORIOS, total: 2 } });
      }
      if (caminho.startsWith('/backend/sala/relatorio-monitoria/inclusao')) {
        return Response.json({ salas: [{ identificador: '1', nome: 'Algoritmos · Turma A' }] });
      }
      if (caminho.startsWith('/backend/administrativo/sala/pesquisa')) {
        return Response.json({ resultado: { projecoes: [], total: 0 } });
      }
      return Response.json({
        usuario: 'bruno@aluno.edu',
        autorizacoes: [papel],
        relatorioMonitoria: autorizacoes,
      });
    }),
  );
}

describe('F12 - Relatórios de monitoria', () => {
  beforeEach(() => clienteConsultas.clear());

  afterEach(() => {
    clienteConsultas.clear();
    vi.unstubAllGlobals();
  });

  it('lista os relatórios e mostra o excluído só como excluído', async () => {
    simularBackend('ALUNO', AUTORIZACOES);
    renderizar('/sala/relatorio-monitoria/pesquisa');
    expect(await screen.findByText('Relatório de outubro')).toBeInTheDocument();
    expect(
      screen.getByText('Relatório excluído pelo monitor em 15/11/2026 às 09:10'),
    ).toBeInTheDocument();
    expect(screen.getByRole('link', { name: 'Abrir' })).toHaveAttribute(
      'href',
      '/sala/relatorio-monitoria/2/visualizacao',
    );
  });

  it('o botão Novo relatório leva à página de inclusão', async () => {
    simularBackend('ALUNO', AUTORIZACOES);
    const roteador = renderizar('/sala/relatorio-monitoria/pesquisa');
    await userEvent.click(await screen.findByRole('link', { name: 'Novo relatório' }));
    expect(
      await screen.findByRole('heading', { name: 'Novo relatório de monitoria' }),
    ).toBeInTheDocument();
    expect(roteador.state.location.pathname).toBe('/sala/relatorio-monitoria/inclusao');
  });

  it('o professor lê, mas não escreve relatórios', async () => {
    simularBackend('PROFESSOR', { ...AUTORIZACOES, incluir: false });
    renderizar('/sala/relatorio-monitoria/pesquisa');
    expect(await screen.findByText('Relatório de outubro')).toBeInTheDocument();
    expect(screen.queryByRole('link', { name: 'Novo relatório' })).not.toBeInTheDocument();
  });
});
