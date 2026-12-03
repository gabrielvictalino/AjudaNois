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

const CONVERSA_COM_BRUNO = {
  identificador: '3',
  tipo: 'INDIVIDUAL',
  sala: null,
  salaNome: null,
  outraPessoa: { email: 'bruno@aluno.edu', nome: 'Bruno Lima' },
  naoLidas: 2,
  ultimaMensagemEm: '2026-11-05T14:32:00',
};

const CHAT_DA_SALA = {
  identificador: '4',
  tipo: 'CHAT_DA_SALA',
  sala: '1',
  salaNome: 'Algoritmos · Turma A',
  outraPessoa: null,
  naoLidas: 0,
  ultimaMensagemEm: null,
};

const SALAS = [
  {
    sala: '1',
    nome: 'Algoritmos · Turma A',
    professores: [{ email: 'helena@ajudanois.edu', nome: 'Helena Costa' }],
    monitores: [],
    alunos: [{ email: 'bruno@aluno.edu', nome: 'Bruno Lima' }],
  },
];

describe('F07 - Mensagens', () => {
  beforeEach(() => {
    clienteConsultas.clear();
    vi.stubGlobal(
      'fetch',
      vi.fn(async (caminho: string) => {
        if (caminho.startsWith('/backend/comunicacao/conversa/pesquisa')) {
          return Response.json({
            resultado: { projecoes: [CONVERSA_COM_BRUNO, CHAT_DA_SALA], total: 2 },
          });
        }
        if (caminho.startsWith('/backend/comunicacao/conversa/inclusao')) {
          return Response.json(SALAS);
        }
        return Response.json({
          usuario: 'ana@aluno.edu',
          autorizacoes: ['ALUNO'],
          conversa: {
            incluir: true,
            buscar: true,
            alterar: false,
            excluir: false,
            enviar: false,
            moderar: false,
          },
        });
      }),
    );
  });

  afterEach(() => {
    clienteConsultas.clear();
    vi.unstubAllGlobals();
  });

  it('lista as conversas com as mensagens não lidas', async () => {
    renderizar('/comunicacao/conversa/pesquisa');
    expect(await screen.findByText('Bruno Lima')).toBeInTheDocument();
    expect(screen.getByText('2 novas')).toBeInTheDocument();
    expect(screen.getByText('Chat da sala Algoritmos · Turma A')).toBeInTheDocument();
    expect(screen.getByRole('link', { name: /Bruno Lima/ })).toHaveAttribute(
      'href',
      '/comunicacao/conversa/3/visualizacao',
    );
  });

  it('o botão Nova conversa mostra as pessoas de cada sala', async () => {
    const roteador = renderizar('/comunicacao/conversa/pesquisa');
    await userEvent.click(await screen.findByRole('link', { name: 'Nova conversa' }));
    expect(await screen.findByRole('heading', { name: 'Nova conversa' })).toBeInTheDocument();
    expect(roteador.state.location.pathname).toBe('/comunicacao/conversa/inclusao');
    expect(screen.getByRole('button', { name: /Helena Costa/ })).toBeInTheDocument();
  });
});
