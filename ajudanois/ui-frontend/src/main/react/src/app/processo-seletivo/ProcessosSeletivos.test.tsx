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

const EXEMPLO = {
  identificador: '7',
  titulo: 'Seleção de monitores · exemplo',
  materiaCodigo: '00008',
  materiaNome: 'Algoritmos e estrutura de dados',
  semestre: '2026.2',
  vagas: 2,
  inicio: '2026-11-10',
  fim: '2026-11-28',
  situacao: 'EM_AVALIACAO',
  inscritos: 2,
  aprovados: 0,
};

describe('F02 - Processos seletivos', () => {
  let chamadas: string[];

  beforeEach(() => {
    clienteConsultas.clear();
    chamadas = [];
    vi.stubGlobal(
      'fetch',
      vi.fn(async (caminho: string) => {
        chamadas.push(caminho);
        if (caminho.startsWith('/backend/selecao/processo-seletivo/pesquisa')) {
          return Response.json({ resultado: { projecoes: [EXEMPLO], total: 1 } });
        }
        if (caminho.startsWith('/backend/selecao/processo-seletivo/opcoes')) {
          return Response.json([]);
        }
        return Response.json({ usuario: 'helena@ajudanois.edu', autorizacoes: ['PROFESSOR'] });
      }),
    );
  });

  afterEach(() => {
    clienteConsultas.clear();
    vi.unstubAllGlobals();
  });

  it('lista os processos com a situação e o link dos detalhes', async () => {
    renderizar('/selecao/processo-seletivo/pesquisa');
    expect(
      await screen.findByRole('link', { name: 'Seleção de monitores · exemplo' }),
    ).toHaveAttribute('href', '/selecao/processo-seletivo/7/visualizacao');
    expect(screen.getByText('00008 - Algoritmos e estrutura de dados')).toBeInTheDocument();
    expect(screen.getAllByText('Em avaliação').length).toBeGreaterThan(0);
  });

  it('a aba de situação filtra a pesquisa no backend', async () => {
    renderizar('/selecao/processo-seletivo/pesquisa');
    await screen.findByRole('link', { name: 'Seleção de monitores · exemplo' });
    await userEvent.click(screen.getByRole('button', { name: 'Inscrições abertas' }));
    await screen.findByRole('link', { name: 'Seleção de monitores · exemplo' });
    expect(chamadas.some((caminho) => caminho.includes('situacao=INSCRICOES_ABERTAS'))).toBe(true);
  });

  it('o botão Novo processo leva à página de cadastro', async () => {
    const roteador = renderizar('/selecao/processo-seletivo/pesquisa');
    await userEvent.click(await screen.findByRole('link', { name: 'Novo processo' }));
    expect(
      await screen.findByRole('heading', { name: 'Novo processo seletivo' }),
    ).toBeInTheDocument();
    expect(roteador.state.location.pathname).toBe('/selecao/processo-seletivo/inclusao');
  });
});
