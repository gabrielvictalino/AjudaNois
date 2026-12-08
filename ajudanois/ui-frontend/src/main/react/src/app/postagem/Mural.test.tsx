import { QueryClientProvider } from '@tanstack/react-query';
import { render, screen, within } from '@testing-library/react';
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

const pessoa = (email: string, nome: string) => ({ email, nome });

function sala(papel: string) {
  return {
    identificador: '1',
    nome: 'Algoritmos · Turma A',
    descricao: null,
    materia: '8',
    materiaCodigo: '00008',
    materiaNome: 'Algoritmos e estrutura de dados',
    materiaArquivada: false,
    professores: [pessoa('helena@ajudanois.edu', 'Helena')],
    monitores: [],
    alunos: [pessoa('ana@aluno.edu', 'Ana'), pessoa('lucas@aluno.edu', 'Lucas')],
    maximoMonitores: null,
    codigoConvite: null,
    convites: [],
    criadaPor: pessoa('coordenacao@ajudanois.edu', 'Coordenação'),
    situacao: 'ATIVA',
    excluidaEm: null,
    prazoRestauracao: null,
    papel,
    autorizacoes: { incluir: false, buscar: true, alterar: false, excluir: false },
  };
}

const BASE_POSTAGEM = {
  sala: '1',
  tipoExcluido: false,
  autor: 'helena@ajudanois.edu',
  autorNome: 'Helena',
  editadaEm: null,
  link: null,
  anexoNome: null,
  anexoTamanho: null,
  aulaData: null,
  aulaHorario: null,
  aulaLink: null,
  unidade: null,
  fixado: false,
};

const COMUNICADO = {
  ...BASE_POSTAGEM,
  identificador: '2',
  tipo: '3',
  tipoNome: 'Comunicado',
  tipoCor: '#E0A800',
  tipoCorTexto: '#000000',
  modelo: 'COMUNICADO',
  titulo: 'Prova adiada',
  publicadaEm: '2026-12-01T10:00:00',
  texto: 'A prova passou para sexta.',
  fixado: true,
};

const AULA = {
  ...BASE_POSTAGEM,
  identificador: '1',
  tipo: '1',
  tipoNome: 'Aula',
  tipoCor: '#D32F2F',
  tipoCorTexto: '#FFFFFF',
  modelo: 'AULA',
  titulo: 'Revisão de ponteiros',
  publicadaEm: '2026-12-02T09:00:00',
  texto: null,
  aulaData: '2026-12-10',
  aulaHorario: '19:00:00',
  aulaLink: 'https://meet.google.com/abc-defg-hij',
};

const TIPOS = [
  {
    identificador: '1',
    nome: 'Aula',
    cor: '#D32F2F',
    corTexto: '#FFFFFF',
    descricao: null,
    ativo: true,
    sistema: 'AULA',
    doSistema: true,
  },
  {
    identificador: '3',
    nome: 'Comunicado',
    cor: '#E0A800',
    corTexto: '#000000',
    descricao: null,
    ativo: true,
    sistema: 'COMUNICADO',
    doSistema: true,
  },
];

/** Atividade aberta da F05, mostrada no mural ao aluno. */
const ATIVIDADE_ABERTA = {
  identificador: '4',
  titulo: 'Lista 1 · Recursão',
  prazo: '2026-12-10T23:59:00',
  quantidadeQuestoes: 3,
  totalPontos: 10,
  atraso: {
    aceita: false,
    penalidade: 'NENHUMA',
    percentualPorDia: null,
    notaMaxima: null,
    prazoFinal: null,
  },
  recebeEntregas: true,
  entregas: 0,
  aguardandoCorrecao: 0,
  minhaSituacao: 'PENDENTE',
  minhaEntrega: null,
};

function simularBackend(usuario: string, papel: string, papelNaSala: string) {
  const fetchFalso = vi.fn(async (caminho: string) => {
    if (caminho.startsWith('/backend/sala/postagem/pesquisa')) {
      const projecoes = caminho.includes('tipo=1') ? [AULA] : [COMUNICADO, AULA];
      return Response.json({ resultado: { projecoes, total: projecoes.length } });
    }
    if (caminho.startsWith('/backend/administrativo/sala/1/visualizacao')) {
      return Response.json(sala(papelNaSala));
    }
    if (caminho.startsWith('/backend/sala/chamada/mural')) {
      // A chamada pelo link está ligada à aula (F11, RN003); o código vem só para o aluno.
      return Response.json([
        {
          identificador: '9',
          titulo: 'Aula 3',
          dia: '2026-11-12',
          forma: 'PELO_LINK',
          situacao: 'ABERTA',
          aula: '1',
          presente: false,
          codigo: papelNaSala === 'ALUNO' ? 'K7P2QX' : null,
        },
      ]);
    }
    if (caminho.startsWith('/backend/sala/avaliacao/pesquisa')) {
      return Response.json({ postadas: [], avulsas: [], podePostar: true });
    }
    if (caminho.startsWith('/backend/sala/avaliacao-avulsa/inclusao')) {
      return Response.json({ postada: null });
    }
    if (caminho.startsWith('/backend/sala/tipo-postagem/pesquisa')) {
      return Response.json({ resultado: { projecoes: TIPOS, total: TIPOS.length } });
    }
    if (caminho.startsWith('/backend/sala/atividade/sala')) {
      const aluno = papelNaSala === 'ALUNO';
      return Response.json({
        gerencia: !aluno,
        alunos: 3,
        atividades: aluno ? [ATIVIDADE_ABERTA] : [],
      });
    }
    return Response.json({ usuario, autorizacoes: [papel] });
  });
  vi.stubGlobal('fetch', fetchFalso);
  return fetchFalso;
}

describe('F06 - Mural da sala', () => {
  beforeEach(() => {
    // O roteador do navegador, criado quando `rotas.tsx` é importado, já consultou a sessão sem
    // o fetch falso; limpamos o cache para a consulta valer.
    clienteConsultas.clear();
  });

  afterEach(() => {
    clienteConsultas.clear();
    vi.unstubAllGlobals();
  });

  it('mostra o comunicado fixado primeiro, com os campos de cada tipo', async () => {
    simularBackend('helena@ajudanois.edu', 'PROFESSOR', 'PROFESSOR');
    renderizar('/sala/postagem/pesquisa?sala=1');

    expect(
      await screen.findByRole('heading', { name: 'Mural' }, { timeout: 3000 }),
    ).toBeInTheDocument();
    const [comunicado, aula] = await screen.findAllByTestId('postagem');
    expect(within(comunicado!).getByText('Prova adiada')).toBeInTheDocument();
    expect(within(comunicado!).getByText('Fixado no topo')).toBeInTheDocument();
    expect(within(aula!).getByRole('link', { name: 'Entrar na aula' })).toHaveAttribute(
      'href',
      'https://meet.google.com/abc-defg-hij',
    );
    expect(within(aula!).getByTestId('etiqueta-postagem')).toHaveStyle({
      backgroundColor: '#D32F2F',
    });
    expect(screen.getByRole('link', { name: 'Nova postagem' })).toHaveAttribute(
      'href',
      '/sala/postagem/inclusao?sala=1',
    );
    expect(screen.getByRole('link', { name: 'Aula 3' })).toHaveAttribute(
      'href',
      '/sala/chamada/9/visualizacao',
    );
    expect(within(aula!).getByRole('link', { name: 'Ver a chamada desta aula' })).toHaveAttribute(
      'href',
      '/sala/chamada/9/visualizacao',
    );
    expect(screen.getByRole('link', { name: 'Postar avaliação' })).toHaveAttribute(
      'href',
      '/sala/avaliacao-postada/inclusao?sala=1',
    );
  });

  it('não mostra "Nova postagem" ao aluno, que vê o comunicado (RN001, RN006)', async () => {
    simularBackend('lucas@aluno.edu', 'ALUNO', 'ALUNO');
    renderizar('/sala/postagem/pesquisa?sala=1');

    const [comunicado] = await screen.findAllByTestId('postagem');
    expect(within(comunicado!).getByText('Prova adiada')).toBeInTheDocument();
    expect(screen.queryByRole('link', { name: 'Nova postagem' })).not.toBeInTheDocument();
  });

  it('leva de volta ao mural o aluno que abre o endereço da nova postagem (RN001)', async () => {
    simularBackend('lucas@aluno.edu', 'ALUNO', 'ALUNO');
    const roteador = renderizar('/sala/postagem/inclusao?sala=1');

    expect(await screen.findAllByTestId('postagem')).not.toHaveLength(0);
    expect(roteador.state.location.pathname).toBe('/sala/postagem/pesquisa');
  });

  it('mostra ao aluno a chamada com a etiqueta do tipo e o botão de presença na aula (F11)', async () => {
    simularBackend('lucas@aluno.edu', 'ALUNO', 'ALUNO');
    renderizar('/sala/postagem/pesquisa?sala=1');

    const chamada = await screen.findByTestId('chamada-no-mural');
    expect(within(chamada).getByText('Chamada')).toBeInTheDocument();
    expect(within(chamada).getByText('Aberta')).toBeInTheDocument();
    expect(within(chamada).getByRole('link', { name: 'Estou presente' })).toHaveAttribute(
      'href',
      '/sala/chamada/presenca?codigo=K7P2QX',
    );
    const [, aula] = screen.getAllByTestId('postagem');
    expect(within(aula!).getByRole('link', { name: 'Marcar presença' })).toHaveAttribute(
      'href',
      '/sala/chamada/presenca?codigo=K7P2QX',
    );
  });

  it('mostra ao aluno a atividade aberta da F05, com a situação e o botão de responder', async () => {
    simularBackend('lucas@aluno.edu', 'ALUNO', 'ALUNO');
    renderizar('/sala/postagem/pesquisa?sala=1');

    expect(await screen.findByRole('link', { name: 'Lista 1 · Recursão' })).toHaveAttribute(
      'href',
      '/sala/atividade/4/visualizacao',
    );
    expect(screen.getByText('Pendente')).toBeInTheDocument();
    expect(screen.getByRole('link', { name: 'Responder' })).toHaveAttribute(
      'href',
      '/sala/atividade/4/entrega',
    );
  });

  it('filtra o mural por tipo pela URL (RN013)', async () => {
    const fetchFalso = simularBackend('ana@aluno.edu', 'ALUNO', 'ALUNO');
    const roteador = renderizar('/sala/postagem/pesquisa?sala=1');

    await userEvent.selectOptions(await screen.findByLabelText('Filtrar por tipo'), 'Aula');

    expect(roteador.state.location.search).toBe('?sala=1&tipo=1');
    await vi.waitFor(() =>
      expect(fetchFalso).toHaveBeenCalledWith(expect.stringContaining('tipo=1'), expect.anything()),
    );
    await vi.waitFor(() => expect(screen.getAllByTestId('postagem')).toHaveLength(1));
  });
});
