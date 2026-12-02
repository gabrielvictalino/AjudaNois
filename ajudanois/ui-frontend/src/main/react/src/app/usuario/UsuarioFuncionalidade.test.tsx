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

describe('F09 - Gerenciamento de usuários', () => {
  // Importar as rotas cria o roteador do navegador, que já consulta a sessão (sem o fetch
  // simulado) e guarda "anônimo" no cache: limpar antes de cada teste.
  beforeEach(() => clienteConsultas.clear());

  afterEach(() => {
    clienteConsultas.clear();
    vi.unstubAllGlobals();
  });

  it('mostra os botões da funcionalidade e leva cada um à sua parte', async () => {
    vi.stubGlobal(
      'fetch',
      vi.fn(async () =>
        Response.json({ usuario: 'coordenacao@ajudanois.edu', autorizacoes: ['COORDENADOR'] }),
      ),
    );

    const roteador = renderizar('/administrativo/usuario/pesquisa');

    expect(await screen.findByRole('heading', { name: 'Usuários' })).toBeInTheDocument();
    expect(screen.getByRole('link', { name: 'Ver usuários removidos' })).toHaveAttribute(
      'href',
      '/administrativo/usuario/lista?situacao=REMOVIDO',
    );

    await userEvent.click(screen.getByRole('link', { name: 'Autorizar e-mails' }));

    expect(await screen.findByRole('heading', { name: 'Autorizar e-mails' })).toBeInTheDocument();
    expect(roteador.state.location.pathname).toBe('/administrativo/usuario/autorizar');
  });

  it('abre o primeiro acesso sem login', async () => {
    vi.stubGlobal(
      'fetch',
      vi.fn(async () => new Response(null, { status: 401 })),
    );

    renderizar('/primeiro-acesso?email=nova%40aluno.edu&codigo=abc');

    expect(await screen.findByRole('heading', { name: 'Primeiro acesso' })).toBeInTheDocument();
    expect(screen.getByText('nova@aluno.edu')).toBeInTheDocument();
  });
});
