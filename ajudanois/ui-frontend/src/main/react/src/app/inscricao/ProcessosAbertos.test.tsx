import { QueryClientProvider } from '@tanstack/react-query';
import { render, screen } from '@testing-library/react';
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

/** As páginas carregam com lazy: com todos os testes rodando juntos, a primeira demora mais. */
const ESPERA = { timeout: 5000 };

const ALUNA = {
  usuario: 'ana@aluno.edu',
  autorizacoes: ['ALUNO'],
  inscricao: { incluir: false, buscar: true, alterar: false, excluir: false, inscrever: true, cancelar: false },
};

const PROFESSORA = {
  usuario: 'helena@ajudanois.edu',
  autorizacoes: ['PROFESSOR'],
  inscricao: { incluir: false, buscar: false, alterar: false, excluir: false, inscrever: false, cancelar: false },
};

const ABERTO = {
  identificador: '3',
  titulo: 'Seleção de Algoritmos · 2027.1',
  materiaCodigo: '00008',
  materiaNome: 'Algoritmos e estrutura de dados',
  semestre: '2027.1',
  vagas: 2,
  inicio: '2027-02-01',
  fim: '2027-02-20',
  notaMinima: 7,
  situacao: 'INSCRICOES_ABERTAS',
  minhaInscricao: null,
};

const INSCRITO = {
  ...ABERTO,
  identificador: '1',
  titulo: 'Seleção de monitores · exemplo',
  situacao: 'EM_AVALIACAO',
  minhaInscricao: { identificador: '5', situacao: 'AGUARDANDO_RESULTADO', ativa: true },
};

const PROCESSO = {
  identificador: '3',
  titulo: 'Seleção de Algoritmos · 2027.1',
  materia: '1',
  materiaCodigo: '00008',
  materiaNome: 'Algoritmos e estrutura de dados',
  semestre: '2027.1',
  vagas: 2,
  inicio: '2027-02-01',
  fim: '2027-02-20',
  salas: [],
  notaMinima: 7,
  descricao: null,
  responsavel: { email: 'helena@ajudanois.edu', nome: 'Helena' },
  situacao: 'INSCRICOES_ABERTAS',
  versaoFormulario: 1,
  perguntas: [
    { numero: 1, enunciado: 'Por que quer ser monitor?', tipo: 'TEXTO_LONGO', obrigatoria: true, opcoes: [] },
  ],
  candidatos: 0,
  vagasPreenchidas: 0,
  aguardando: 0,
  minhaInscricao: null,
};

function simularBackend(usuario: object, autorizacoesProcesso: { buscar: boolean; gerencia: boolean }) {
  const { buscar, gerencia } = autorizacoesProcesso;
  vi.stubGlobal(
    'fetch',
    vi.fn(async (caminho: string) => {
      if (caminho.startsWith('/backend/selecao/inscricao/processos')) {
        return Response.json([ABERTO, INSCRITO]);
      }
      if (caminho.startsWith('/backend/selecao/processo-seletivo/3/visualizacao')) {
        return Response.json({
          ...PROCESSO,
          autorizacoes: {
            incluir: gerencia,
            buscar,
            alterar: gerencia,
            excluir: gerencia,
            cancelar: gerencia,
            montarFormulario: gerencia,
            avaliar: gerencia,
            finalizar: gerencia,
          },
        });
      }
      return Response.json(usuario);
    }),
  );
}

describe('F03 - Processos abertos e inscrição', () => {
  beforeEach(() => clienteConsultas.clear());

  afterEach(() => {
    clienteConsultas.clear();
    vi.unstubAllGlobals();
  });

  it('a aluna vê os processos abertos e as próprias inscrições, com o botão certo em cada um', async () => {
    simularBackend(ALUNA, { buscar: true, gerencia: false });
    renderizar('/selecao/inscricao/pesquisa');

    expect(
      await screen.findByRole('link', { name: 'Seleção de Algoritmos · 2027.1' }, ESPERA),
    ).toHaveAttribute('href', '/selecao/processo-seletivo/3/visualizacao');
    expect(screen.getByRole('link', { name: 'Inscrever-se' })).toHaveAttribute(
      'href',
      '/selecao/inscricao/formulario?processo=3',
    );
    expect(screen.getByRole('link', { name: 'Ver inscrição' })).toHaveAttribute(
      'href',
      '/selecao/inscricao/5/visualizacao',
    );
    expect(screen.getByText('Aguardando resultado')).toBeInTheDocument();
    expect(screen.getAllByRole('link', { name: /Inscrever-se/ })).toHaveLength(1);
  });

  it('a aluna vê a página do processo aberto com o Inscrever-se, sem as ações da gestão', async () => {
    simularBackend(ALUNA, { buscar: true, gerencia: false });
    renderizar('/selecao/processo-seletivo/3/visualizacao');

    expect(await screen.findByRole('link', { name: 'Inscrever-se' }, ESPERA)).toHaveAttribute(
      'href',
      '/selecao/inscricao/formulario?processo=3',
    );
    expect(screen.queryByRole('link', { name: /Candidatos/ })).not.toBeInTheDocument();
    expect(screen.queryByRole('link', { name: 'Editar' })).not.toBeInTheDocument();
    expect(screen.getByRole('link', { name: '← Processos abertos' })).toBeInTheDocument();
  });

  it('a professora vê os candidatos e não vê o Inscrever-se', async () => {
    simularBackend(PROFESSORA, { buscar: true, gerencia: true });
    renderizar('/selecao/processo-seletivo/3/visualizacao');

    expect(await screen.findByRole('link', { name: /Candidatos/ }, ESPERA)).toBeInTheDocument();
    expect(screen.queryByRole('link', { name: /Inscrever-se/ })).not.toBeInTheDocument();
  });
});
