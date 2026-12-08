import { QueryClientProvider } from '@tanstack/react-query';
import { render, screen, within } from '@testing-library/react';
import userEvent from '@testing-library/user-event';
import { createMemoryRouter } from 'react-router';
import { RouterProvider } from 'react-router/dom';
import { clienteConsultas } from '../../d5';
import { rotas } from '../rotas';
import { corDoTexto } from './api';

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

const EVENTO = {
  identificador: '8',
  nome: 'Evento',
  cor: '#E0A800',
  corTexto: '#000000',
  descricao: null,
  ativo: true,
  sistema: null,
  doSistema: false,
};

describe('F01 - Tipos de postagem', () => {
  let fetchFalso: ReturnType<typeof vi.fn>;

  beforeEach(() => {
    // O roteador do navegador, criado quando `rotas.tsx` é importado, já consultou a sessão sem
    // o fetch falso; limpamos o cache para a consulta valer.
    clienteConsultas.clear();
    fetchFalso = vi.fn(async (caminho: string) =>
      caminho.startsWith('/backend/sala/tipo-postagem/pesquisa')
        ? Response.json({ resultado: { projecoes: [AULA, EVENTO], total: 2 } })
        : Response.json({ usuario: 'coordenacao@ajudanois.edu', autorizacoes: ['COORDENADOR'] }),
    );
    vi.stubGlobal('fetch', fetchFalso);
  });

  afterEach(() => {
    clienteConsultas.clear();
    vi.unstubAllGlobals();
  });

  it('lista os tipos com a etiqueta colorida e as ações de cada um', async () => {
    renderizar('/sala/tipo-postagem/pesquisa');

    expect(await screen.findByRole('heading', { name: 'Tipos de postagem' })).toBeInTheDocument();
    const [aula, evento] = await screen.findAllByTestId('etiqueta');
    expect(aula).toHaveStyle({ backgroundColor: '#D32F2F', color: '#FFFFFF' });
    expect(evento).toHaveStyle({ backgroundColor: '#E0A800', color: '#000000' });

    // Tipo do sistema: não se edita, desativa nem exclui (RN005)
    const linhaAula = aula!.closest('tr')!;
    expect(within(linhaAula).queryByRole('link', { name: 'Editar' })).not.toBeInTheDocument();
    expect(within(linhaAula).queryByRole('button', { name: 'Desativar' })).not.toBeInTheDocument();
    expect(within(linhaAula).queryByRole('link', { name: 'Excluir' })).not.toBeInTheDocument();

    const linhaEvento = evento!.closest('tr')!;
    expect(within(linhaEvento).getByRole('link', { name: 'Editar' })).toBeInTheDocument();
    expect(within(linhaEvento).getByRole('button', { name: 'Desativar' })).toBeInTheDocument();
    expect(within(linhaEvento).getByRole('link', { name: 'Excluir' })).toHaveAttribute(
      'href',
      '/sala/tipo-postagem/8/exclusao',
    );
  });

  it('leva o botão "Novo tipo de postagem" à página de cadastro', async () => {
    const roteador = renderizar('/sala/tipo-postagem/pesquisa');

    await userEvent.click(await screen.findByRole('link', { name: 'Novo tipo de postagem' }));

    expect(
      await screen.findByRole('heading', { name: 'Novo tipo de postagem' }),
    ).toBeInTheDocument();
    expect(roteador.state.location.pathname).toBe('/sala/tipo-postagem/inclusao');
  });

  it('não aceita a cor de outro tipo (RN003)', async () => {
    renderizar('/sala/tipo-postagem/inclusao');

    await userEvent.type(await screen.findByLabelText('Nome'), 'Palestra');
    const cor = screen.getByLabelText('Código da cor');
    await userEvent.clear(cor);
    await userEvent.type(cor, '#d32f2f');
    await userEvent.click(screen.getByRole('button', { name: 'Criar tipo' }));

    expect(await screen.findByText('Outro tipo já usa esta cor.')).toBeInTheDocument();
    expect(fetchFalso).not.toHaveBeenCalledWith(
      '/backend/sala/tipo-postagem/incluir',
      expect.anything(),
    );
  });

  it('escolhe texto preto ou branco pelo contraste (RN004)', () => {
    expect(corDoTexto('#E0A800')).toBe('#000000');
    expect(corDoTexto('#D32F2F')).toBe('#FFFFFF');
    expect(corDoTexto('#1E6FD9')).toBe('#FFFFFF');
    expect(corDoTexto('#FFFFFF')).toBe('#000000');
  });
});
