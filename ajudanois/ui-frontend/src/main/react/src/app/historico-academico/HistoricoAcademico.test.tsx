import { QueryClientProvider } from '@tanstack/react-query';
import { render, screen } from '@testing-library/react';
import userEvent from '@testing-library/user-event';
import { createMemoryRouter } from 'react-router';
import { RouterProvider } from 'react-router/dom';
import { clienteConsultas } from '../../d5';
import { rotas } from '../rotas';
import type { Historico } from './api';

function renderizar(caminho: string) {
  const roteador = createMemoryRouter(rotas, { initialEntries: [caminho] });
  render(
    <QueryClientProvider client={clienteConsultas}>
      <RouterProvider router={roteador} />
    </QueryClientProvider>,
  );
  return roteador;
}

const SEM_HISTORICO: Historico = {
  semestreAtual: '2026.2',
  valeNoSemestreAtual: false,
  confirmado: null,
  pendente: null,
};

const ENVIO = {
  semestre: '2026.2',
  enviadoEm: '2026-09-15T10:00:00',
  formato: 'Histórico acadêmico (modelo atual)',
  disciplinas: [
    { codigo: '00008', nome: 'ALGORITMOS E ESTRUTURA DE DADOS', media: 7.86 },
    { codigo: '00031', nome: 'CÁLCULO II', media: 8.5 },
  ],
};

describe('F03 - Histórico acadêmico', () => {
  let historico: Historico;

  beforeEach(() => {
    // O roteador do navegador, criado quando `rotas.tsx` é importado, já consultou a sessão sem
    // o fetch falso; limpamos o cache para a consulta valer.
    clienteConsultas.clear();
    vi.stubGlobal(
      'fetch',
      vi.fn(async (caminho: string) =>
        caminho.startsWith('/backend/selecao/historico-academico/visualizacao')
          ? Response.json(historico)
          : Response.json({ usuario: 'lucas@aluno.edu', autorizacoes: ['ALUNO'] }),
      ),
    );
  });

  afterEach(() => {
    clienteConsultas.clear();
    vi.unstubAllGlobals();
  });

  it('convida a enviar o histórico e leva à página de envio', async () => {
    historico = SEM_HISTORICO;
    const roteador = renderizar('/selecao/historico-academico/visualizacao');

    expect(await screen.findByText('Você ainda não enviou o histórico')).toBeInTheDocument();
    await userEvent.click(screen.getByRole('link', { name: 'Enviar histórico' }));

    expect(await screen.findByRole('heading', { name: 'Enviar histórico' })).toBeInTheDocument();
    expect(roteador.state.location.pathname).toBe('/selecao/historico-academico/envio');
    expect(screen.getByRole('link', { name: '← Histórico acadêmico' })).toHaveAttribute(
      'href',
      '/selecao/historico-academico/visualizacao',
    );
  });

  it('mostra as disciplinas do histórico válido e o aviso do envio a conferir', async () => {
    historico = { ...SEM_HISTORICO, valeNoSemestreAtual: true, confirmado: ENVIO, pendente: ENVIO };
    renderizar('/selecao/historico-academico/visualizacao');

    expect(await screen.findByText('Válido neste semestre')).toBeInTheDocument();
    expect(screen.getAllByRole('row')).toHaveLength(3);
    expect(screen.getByText('7,86')).toBeInTheDocument();
    expect(screen.getByRole('link', { name: 'Conferir disciplinas' })).toHaveAttribute(
      'href',
      '/selecao/historico-academico/conferencia',
    );
    expect(screen.getByRole('link', { name: 'Enviar novo histórico' })).toBeInTheDocument();
  });

  it('oferece o histórico teste para baixar embaixo da escolha do PDF', async () => {
    historico = SEM_HISTORICO;
    renderizar('/selecao/historico-academico/envio');

    const link = await screen.findByRole('link', { name: 'Baixar histórico teste' });
    expect(link).toHaveAttribute('href', '/historico-teste.pdf');
    expect(link).toHaveAttribute('download', 'historico-teste.pdf');
  });

  it('mostra na conferência as disciplinas extraídas com os botões de confirmar e descartar', async () => {
    historico = { ...SEM_HISTORICO, pendente: ENVIO };
    renderizar('/selecao/historico-academico/conferencia');

    expect(await screen.findByText('CÁLCULO II')).toBeInTheDocument();
    expect(screen.getByRole('button', { name: 'Confirmar disciplinas' })).toBeEnabled();
    expect(screen.getByRole('button', { name: 'Descartar envio' })).toBeEnabled();
  });
});
