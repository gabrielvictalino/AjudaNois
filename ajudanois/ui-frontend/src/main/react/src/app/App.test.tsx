import { QueryClientProvider } from '@tanstack/react-query';
import { render, screen, within } from '@testing-library/react';
import { createMemoryRouter } from 'react-router';
import { RouterProvider } from 'react-router/dom';
import { clienteConsultas } from '../d5';
import { rotas } from './rotas';

function renderizar(caminho: string) {
  const roteador = createMemoryRouter(rotas, { initialEntries: [caminho] });
  render(
    <QueryClientProvider client={clienteConsultas}>
      <RouterProvider router={roteador} />
    </QueryClientProvider>,
  );
  return roteador;
}

describe('App', () => {
  afterEach(() => {
    clienteConsultas.clear();
    vi.unstubAllGlobals();
  });

  it('envia o usuário anônimo para o login', async () => {
    vi.stubGlobal('fetch', vi.fn(async () => new Response(null, { status: 401 })));

    const roteador = renderizar('/inicio');

    expect(await screen.findByRole('heading', { name: 'Entrar' })).toBeInTheDocument();
    expect(roteador.state.location.pathname).toBe('/login');
    expect(roteador.state.location.search).toBe('?retorno=%2Finicio');
    expect(document.querySelector('.navbar-brand')).toHaveTextContent('AjudaNois');
  });

  it('mostra o início com o menu do papel do usuário', async () => {
    vi.stubGlobal(
      'fetch',
      vi.fn(async () =>
        Response.json({
          usuario: 'ana@aluno.edu',
          autorizacoes: ['ALUNO'],
          inscricao: { buscar: true, inscrever: true },
        }),
      ),
    );

    renderizar('/');

    expect(await screen.findByRole('heading', { name: 'Olá!' })).toBeInTheDocument();
    expect(screen.getByRole('button', { name: 'Sair' })).toBeInTheDocument();
    const menu = screen.getByRole('navigation', { name: 'Menu principal' });
    expect(within(menu).getByRole('link', { name: 'Processos abertos' })).toBeInTheDocument();
    expect(within(menu).queryByRole('link', { name: 'Usuários' })).not.toBeInTheDocument();
  });

  it('leva cada botão do menu a uma página própria', async () => {
    vi.stubGlobal(
      'fetch',
      vi.fn(async (caminho: string) =>
        caminho.startsWith('/backend/administrativo/materia/pesquisa')
          ? Response.json({ resultado: { projecoes: [], total: 0 } })
          : Response.json({ usuario: 'coordenacao@ajudanois.edu', autorizacoes: ['COORDENADOR'] }),
      ),
    );

    const roteador = renderizar('/administrativo/materia/pesquisa');

    expect(await screen.findByRole('heading', { name: 'Matérias' })).toBeInTheDocument();
    expect(roteador.state.location.pathname).toBe('/administrativo/materia/pesquisa');
  });

  it('mostra as abas da sala nas páginas da sala', async () => {
    vi.stubGlobal(
      'fetch',
      vi.fn(async () => Response.json({ usuario: 'helena@ajudanois.edu', autorizacoes: ['PROFESSOR'] })),
    );

    renderizar('/sala/atividade/pesquisa?sala=7');

    expect(await screen.findByRole('heading', { name: 'Atividades' })).toBeInTheDocument();
    const abas = screen.getByRole('navigation', { name: 'Abas da sala' });
    expect(within(abas).getByRole('link', { name: 'Mural' })).toHaveAttribute(
      'href',
      '/sala/postagem/pesquisa?sala=7',
    );
  });
});
