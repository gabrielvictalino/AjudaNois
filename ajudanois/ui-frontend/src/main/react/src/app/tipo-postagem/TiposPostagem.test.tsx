import { QueryClientProvider } from '@tanstack/react-query';
import { render, screen } from '@testing-library/react';
import userEvent from '@testing-library/user-event';
import { createMemoryRouter } from 'react-router';
import { RouterProvider } from 'react-router/dom';
import { clienteConsultas } from '../../d5';
import { rotas } from '../rotas';
import { corDoTexto } from './api';
import { PARTES_TIPOS } from './TiposPostagem';

function renderizar(caminho: string) {
  const roteador = createMemoryRouter(rotas, { initialEntries: [caminho] });
  render(
    <QueryClientProvider client={clienteConsultas}>
      <RouterProvider router={roteador} />
    </QueryClientProvider>,
  );
  return roteador;
}

const AULA = {
  identificador: '1',
  nome: 'Aula',
  cor: '#D32F2F',
  corTexto: '#FFFFFF',
  descricao: 'Encontro ao vivo da monitoria',
  ativo: true,
  sistema: 'AULA',
  doSistema: true,
};

describe('F01 - Tipos de postagem', () => {
  beforeEach(() => {
    // O roteador do navegador, criado quando `rotas.tsx` é importado, já consultou a sessão sem
    // o fetch falso; limpamos o cache para a consulta valer.
    clienteConsultas.clear();
    vi.stubGlobal(
      'fetch',
      vi.fn(async (caminho: string) =>
        caminho.startsWith('/backend/sala/tipo-postagem/pesquisa')
          ? Response.json({ resultado: { projecoes: [AULA], total: 1 } })
          : Response.json({ usuario: 'coordenacao@ajudanois.edu', autorizacoes: ['COORDENADOR'] }),
      ),
    );
  });

  afterEach(() => {
    clienteConsultas.clear();
    vi.unstubAllGlobals();
  });

  it('mostra um botão para cada parte da funcionalidade', async () => {
    renderizar('/sala/tipo-postagem/pesquisa');

    expect(await screen.findByRole('heading', { name: 'Tipos de postagem' })).toBeInTheDocument();
    for (const parte of PARTES_TIPOS) {
      expect(screen.getByRole('link', { name: parte.rotulo })).toHaveAttribute('href', parte.caminho);
    }
  });

  it('leva o botão "Ver tipos ativos" à lista, com a etiqueta colorida', async () => {
    const roteador = renderizar('/sala/tipo-postagem/pesquisa');

    await userEvent.click(await screen.findByRole('link', { name: 'Ver tipos ativos' }));

    expect(await screen.findByRole('heading', { name: 'Tipos ativos' })).toBeInTheDocument();
    expect(roteador.state.location.pathname).toBe('/sala/tipo-postagem/ativos');
    const etiqueta = await screen.findByTestId('etiqueta');
    expect(etiqueta).toHaveTextContent('Aula');
    expect(etiqueta).toHaveStyle({ backgroundColor: '#D32F2F', color: '#FFFFFF' });
    // Tipo do sistema: pode editar, mas não desativar nem excluir (RN005)
    expect(screen.getByRole('link', { name: 'Editar' })).toBeInTheDocument();
    expect(screen.queryByRole('button', { name: 'Desativar' })).not.toBeInTheDocument();
    expect(screen.queryByRole('link', { name: 'Excluir' })).not.toBeInTheDocument();
  });

  it('escolhe texto preto ou branco pelo contraste (RN004)', () => {
    expect(corDoTexto('#E0A800')).toBe('#000000');
    expect(corDoTexto('#D32F2F')).toBe('#FFFFFF');
    expect(corDoTexto('#1E6FD9')).toBe('#FFFFFF');
    expect(corDoTexto('#FFFFFF')).toBe('#000000');
  });
});
