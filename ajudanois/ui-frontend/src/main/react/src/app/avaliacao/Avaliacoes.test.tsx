import { QueryClientProvider } from '@tanstack/react-query';
import { render, screen } from '@testing-library/react';
import { createMemoryRouter } from 'react-router';
import { RouterProvider } from 'react-router/dom';
import { clienteConsultas } from '../../d5';
import { rotas } from '../rotas';
import type { AvaliacoesLidas, MinhaAvaliacao } from './api';

function renderizar(caminho: string) {
  const roteador = createMemoryRouter(rotas, { initialEntries: [caminho] });
  render(
    <QueryClientProvider client={clienteConsultas}>
      <RouterProvider router={roteador} />
    </QueryClientProvider>,
  );
  return roteador;
}

const BRUNO = { email: 'bruno@aluno.edu', nome: 'Bruno' };

const TODAS: AvaliacoesLidas = {
  sala: null,
  salaNome: null,
  podePostar: false,
  postadas: [
    {
      identificador: '7',
      sala: '1',
      salaNome: 'Algoritmos - Turma A',
      titulo: 'Avaliação do monitor',
      postadaEm: '2026-12-01T10:00:00',
      prazo: '2026-12-20',
      situacao: 'ABERTA',
      respondentes: 1,
      alunosAtivos: 3,
      medias: [{ monitor: BRUNO, media: 4.5, respostas: 2 }],
    },
  ],
  avulsas: [
    {
      tipo: 'AVULSA',
      sala: '1',
      salaNome: 'Algoritmos - Turma A',
      monitor: BRUNO,
      autor: 'Aluno anônimo',
      texto: 'Explica muito bem as listas encadeadas.',
      estrelas: null,
      enviadaEm: '2026-12-01T10:30:00',
      situacao: 'ENVIADA',
      alteradaEm: null,
    },
  ],
};

const MINHAS: MinhaAvaliacao[] = [
  {
    tipo: 'AVULSA',
    identificador: '3',
    sala: '1',
    salaNome: 'Algoritmos - Turma A',
    titulo: null,
    monitor: BRUNO,
    texto: 'Explica muito bem as listas encadeadas.',
    estrelas: null,
    enviadaEm: '2026-12-01T10:30:00',
    situacao: 'ENVIADA',
    alteradaEm: null,
    podeEditar: true,
    podeExcluir: true,
  },
];

function simularBackend(usuario: string, papel: string) {
  vi.stubGlobal(
    'fetch',
    vi.fn(async (caminho: string) => {
      if (caminho.startsWith('/backend/sala/avaliacao/pesquisa')) {
        return Response.json(TODAS);
      }
      if (caminho.startsWith('/backend/sala/avaliacao/minhas')) {
        return Response.json(MINHAS);
      }
      return Response.json({ usuario, autorizacoes: [papel] });
    }),
  );
}

describe('F13 - Avaliação', () => {
  beforeEach(() => clienteConsultas.clear());

  afterEach(() => {
    clienteConsultas.clear();
    vi.unstubAllGlobals();
  });

  it('a coordenação lê as avaliações de todas as salas, sempre de aluno anônimo', async () => {
    simularBackend('coordenacao@ajudanois.edu', 'COORDENADOR');
    renderizar('/sala/avaliacao/pesquisa');
    expect(await screen.findByText('Explica muito bem as listas encadeadas.')).toBeInTheDocument();
    expect(screen.getByText('Aluno anônimo')).toBeInTheDocument();
    expect(screen.getByRole('link', { name: 'Acompanhar' })).toHaveAttribute(
      'href',
      '/sala/avaliacao-postada/7/visualizacao',
    );
    expect(screen.queryByText(/@aluno\.edu/)).not.toBeInTheDocument();
  });

  it('o aluno vê as próprias avaliações com editar, excluir e ocultar', async () => {
    simularBackend('lucas@aluno.edu', 'ALUNO');
    renderizar('/sala/avaliacao/minhas');
    expect(await screen.findByText('Explica muito bem as listas encadeadas.')).toBeInTheDocument();
    expect(screen.getByRole('link', { name: 'Editar' })).toHaveAttribute(
      'href',
      '/sala/avaliacao-avulsa/3/alteracao',
    );
    expect(screen.getByRole('link', { name: 'Excluir' })).toHaveAttribute(
      'href',
      '/sala/avaliacao-avulsa/3/exclusao',
    );
    expect(screen.getByRole('button', { name: 'Ocultar' })).toBeInTheDocument();
  });
});
