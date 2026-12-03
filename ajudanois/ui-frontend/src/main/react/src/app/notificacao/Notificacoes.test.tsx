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

const EMAIL = {
  identificador: '4',
  destinatario: 'ana@aluno.edu',
  assunto: 'Resultado do processo seletivo',
  link: '/selecao/inscricao/pesquisa',
  enviadaEm: '2026-12-03T10:15:00',
};

describe('EX01 - Notificações por e-mail', () => {
  let fetchFalso: ReturnType<typeof vi.fn>;
  let aceiteEm: string | null;

  beforeEach(() => {
    // Ver TiposPostagem.test.tsx: o cache guarda a sessão consultada sem o fetch falso.
    clienteConsultas.clear();
    aceiteEm = null;
    fetchFalso = vi.fn(async (caminho: string) => {
      if (caminho.startsWith('/backend/comunicacao/notificacao/pesquisa')) {
        return Response.json({ resultado: { projecoes: [EMAIL], total: 1 } });
      }
      if (caminho === '/backend/comunicacao/preferencia-notificacao/aceitar') {
        aceiteEm = '2026-12-03T11:00:00';
        return Response.json({ aceiteEm });
      }
      if (caminho === '/backend/comunicacao/preferencia-notificacao') {
        return Response.json({ aceiteEm });
      }
      return Response.json({ usuario: 'coordenacao@ajudanois.edu', autorizacoes: ['COORDENADOR'] });
    });
    vi.stubGlobal('fetch', fetchFalso);
  });

  afterEach(() => {
    clienteConsultas.clear();
    vi.unstubAllGlobals();
  });

  it('lista a caixa de saída com o link para ler cada e-mail', async () => {
    renderizar('/comunicacao/notificacao/pesquisa');

    expect(
      await screen.findByRole('heading', { name: 'Caixa de saída de e-mails' }),
    ).toBeInTheDocument();
    expect(await screen.findByText('Resultado do processo seletivo')).toBeInTheDocument();
    expect(
      screen.getByRole('link', {
        name: 'Ler o e-mail "Resultado do processo seletivo" para ana@aluno.edu',
      }),
    ).toHaveAttribute('href', '/comunicacao/notificacao/4/visualizacao');
    expect(
      screen.getByRole('button', { name: 'Enviar e-mail de teste para mim' }),
    ).toBeInTheDocument();
  });

  it('busca pelo destinatário ou assunto pela URL', async () => {
    const roteador = renderizar('/comunicacao/notificacao/pesquisa');

    await userEvent.type(
      await screen.findByRole('textbox', { name: 'Buscar por destinatário ou assunto' }),
      'ana',
    );
    await userEvent.click(screen.getByRole('button', { name: 'Buscar' }));

    expect(roteador.state.location.search).toBe('?termo=ana');
    await vi.waitFor(() =>
      expect(fetchFalso).toHaveBeenCalledWith(
        expect.stringContaining('termo=ana'),
        expect.anything(),
      ),
    );
  });

  it('exige marcar o aceite e depois mostra que ele é permanente', async () => {
    renderizar('/comunicacao/preferencia-notificacao/visualizacao');

    const salvar = await screen.findByRole('button', { name: 'Salvar' });
    await userEvent.click(salvar);
    expect(await screen.findByText('Marque a opção para aceitar.')).toBeInTheDocument();

    await userEvent.click(
      screen.getByRole('checkbox', { name: 'Aceito receber notificações por e-mail' }),
    );
    await userEvent.click(salvar);

    expect(await screen.findByText(/O aceite é permanente/)).toBeInTheDocument();
    expect(screen.queryByRole('checkbox')).not.toBeInTheDocument();
  });
});
