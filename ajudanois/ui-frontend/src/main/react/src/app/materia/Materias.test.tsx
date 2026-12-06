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

const ALGORITMOS = {
  identificador: '1',
  codigo: '00008',
  nome: 'Algoritmos e estrutura de dados',
  arquivada: false,
  quantidadeProfessores: 2,
  quantidadeSalas: 3,
  quantidadeProcessosSeletivos: 1,
};

describe('F10 - Matérias', () => {
  beforeEach(() => {
    clienteConsultas.clear();
    vi.stubGlobal(
      'fetch',
      vi.fn(async (caminho: string) =>
        caminho.startsWith('/backend/administrativo/materia/pesquisa')
          ? Response.json({ resultado: { projecoes: [ALGORITMOS], total: 1 } })
          : Response.json({ usuario: 'coordenacao@ajudanois.edu', autorizacoes: ['COORDENADOR'] }),
      ),
    );
  });

  afterEach(() => {
    clienteConsultas.clear();
    vi.unstubAllGlobals();
  });

  it('lista as matérias com as ações de cada uma', async () => {
    renderizar('/administrativo/materia/pesquisa');
    expect(await screen.findByText('Algoritmos e estrutura de dados')).toBeInTheDocument();
    expect(screen.getByText('3')).toBeInTheDocument();
    expect(screen.getByText('1')).toBeInTheDocument();
    expect(screen.getByRole('button', { name: 'Arquivar' })).toBeInTheDocument();
    expect(screen.getByRole('link', { name: 'Excluir' })).toHaveAttribute(
      'href',
      '/administrativo/materia/1/exclusao',
    );
  });

  it('o botão Nova matéria leva à página de cadastro', async () => {
    const roteador = renderizar('/administrativo/materia/pesquisa');
    await userEvent.click(await screen.findByRole('link', { name: 'Nova matéria' }));
    expect(await screen.findByRole('heading', { name: 'Nova matéria' })).toBeInTheDocument();
    expect(roteador.state.location.pathname).toBe('/administrativo/materia/inclusao');
  });
});
