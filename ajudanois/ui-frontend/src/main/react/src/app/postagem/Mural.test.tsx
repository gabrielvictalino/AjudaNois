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
  ...[
    { identificador: '2', nome: 'Atividade', sistema: 'ATIVIDADE' },
    { identificador: '5', nome: 'Chamada', sistema: 'CHAMADA' },
    { identificador: '6', nome: 'Avaliação', sistema: 'AVALIACAO' },
  ].map((tipo) => ({
    ...tipo,
    cor: '#1565C0',
    corTexto: '#FFFFFF',
    descricao: null,
    ativo: true,
    doSistema: true,
  })),
];

/** Atividade aberta da F05, mostrada no mural ao aluno. */
const ATIVIDADE_ABERTA = {
  identificador: '4',
  titulo: 'Lista 1 · Recursão',
  prazo: '2026-12-10T23:59:00',
  publicadaEm: '2026-12-01T12:00:00',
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

function simularBackend(
  usuario: string,
  papel: string,
  papelNaSala: string,
  { postagens = [COMUNICADO, AULA] as (typeof COMUNICADO | typeof AULA)[], comChamada = true } = {},
) {
  const fetchFalso = vi.fn(async (caminho: string) => {
    if (caminho.startsWith('/backend/sala/postagem/pesquisa')) {
      const tipo = new URL(caminho, 'http://localhost').searchParams.get('tipo');
      const projecoes = postagens.filter((item) => !tipo || item.tipo === tipo);
      return Response.json({ resultado: { projecoes, total: projecoes.length } });
    }
    if (caminho.startsWith('/backend/administrativo/sala/1/visualizacao')) {
      return Response.json(sala(papelNaSala));
    }
    if (caminho.startsWith('/backend/sala/chamada/mural')) {
      if (!comChamada) {
        return Response.json([]);
      }
      // A chamada pelo link está ligada à aula (F11, RN003); o código vem só para o aluno.
      return Response.json([
        {
          identificador: '9',
          titulo: 'Aula 3',
          dia: '2026-11-12',
          abertaEm: '2026-11-12T19:00:00',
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

/** Os títulos dos cartões do mural, de cima para baixo. */
function titulosNaOrdem() {
  const titulos = ['Prova adiada', 'Revisão de ponteiros', 'Lista 1 · Recursão', 'Aula 3'];
  return screen
    .getAllByText((texto) => titulos.includes(texto))
    .map((elemento) => elemento.textContent);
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

  it('põe o filtro antes de todos os cartões do mural (RN013)', async () => {
    simularBackend('ana@aluno.edu', 'ALUNO', 'ALUNO');
    renderizar('/sala/postagem/pesquisa?sala=1');

    const filtro = await screen.findByLabelText('Filtrar por tipo');
    for (const cartao of [
      screen.getByTestId('chamada-no-mural'),
      screen.getByRole('link', { name: 'Lista 1 · Recursão' }),
      screen.getAllByTestId('postagem')[0]!,
    ]) {
      expect(filtro.compareDocumentPosition(cartao)).toBe(Node.DOCUMENT_POSITION_FOLLOWING);
    }
  });

  it('põe o fixado no topo e o resto pelo momento da publicação (RN010, RN013)', async () => {
    simularBackend('ana@aluno.edu', 'ALUNO', 'ALUNO');
    renderizar('/sala/postagem/pesquisa?sala=1');

    // O comunicado é mais antigo que a aula (02/12) e a atividade (01/12 às 12h), mas está fixado.
    await screen.findAllByTestId('postagem');
    expect(titulosNaOrdem()).toEqual([
      'Prova adiada',
      'Revisão de ponteiros',
      'Lista 1 · Recursão',
      'Aula 3',
    ]);
  });

  it('devolve o comunicado desafixado ao lugar dele pela data (RN010, RN013)', async () => {
    simularBackend('ana@aluno.edu', 'ALUNO', 'ALUNO', {
      postagens: [AULA, { ...COMUNICADO, fixado: false }],
    });
    renderizar('/sala/postagem/pesquisa?sala=1');

    await screen.findAllByTestId('postagem');
    expect(titulosNaOrdem()).toEqual([
      'Revisão de ponteiros',
      'Lista 1 · Recursão',
      'Prova adiada',
      'Aula 3',
    ]);
  });

  it('aplica o filtro aos cartões de chamada, avaliação e atividade (RN013)', async () => {
    simularBackend('ana@aluno.edu', 'ALUNO', 'ALUNO');
    renderizar('/sala/postagem/pesquisa?sala=1');
    const filtro = await screen.findByLabelText('Filtrar por tipo');
    const atividade = () => screen.queryByRole('link', { name: 'Lista 1 · Recursão' });
    const chamada = () => screen.queryByTestId('chamada-no-mural');
    const vazio = () => screen.queryByText('Nenhuma postagem deste tipo no mural.');

    await userEvent.selectOptions(filtro, 'Chamada');
    await vi.waitFor(() => expect(atividade()).not.toBeInTheDocument());
    expect(chamada()).toBeInTheDocument();
    expect(screen.queryByTestId('postagem')).not.toBeInTheDocument();
    expect(vazio()).not.toBeInTheDocument();

    await userEvent.selectOptions(filtro, 'Atividade');
    await vi.waitFor(() => expect(atividade()).toBeInTheDocument());
    expect(chamada()).not.toBeInTheDocument();
    expect(vazio()).not.toBeInTheDocument();

    // A sala não tem avaliação postada: sem cartão, a mensagem aparece.
    await userEvent.selectOptions(filtro, 'Avaliação');
    await vi.waitFor(() => expect(vazio()).toBeInTheDocument());
    expect(atividade()).not.toBeInTheDocument();

    await userEvent.selectOptions(filtro, 'Todos os tipos');
    await vi.waitFor(() => expect(screen.getAllByTestId('postagem')).toHaveLength(2));
    expect(chamada()).toBeInTheDocument();
    expect(atividade()).toBeInTheDocument();
  });

  it('não diz que o mural está vazio quando só há chamada ou atividade (RN013)', async () => {
    simularBackend('ana@aluno.edu', 'ALUNO', 'ALUNO', { postagens: [] });
    renderizar('/sala/postagem/pesquisa?sala=1');

    expect(await screen.findByTestId('chamada-no-mural')).toBeInTheDocument();
    expect(screen.queryByText('Nenhuma postagem no mural ainda.')).not.toBeInTheDocument();
  });

  it('diz que o mural está vazio quando não há nenhum cartão (RN013)', async () => {
    simularBackend('helena@ajudanois.edu', 'PROFESSOR', 'PROFESSOR', {
      postagens: [],
      comChamada: false,
    });
    renderizar('/sala/postagem/pesquisa?sala=1');

    expect(await screen.findByText('Nenhuma postagem no mural ainda.')).toBeInTheDocument();
    expect(screen.getByRole('link', { name: 'Postar avaliação' })).toBeInTheDocument();
  });

  it('mostra a quem posta só o cartão da avaliação ao filtrar por "Avaliação" (RN013)', async () => {
    simularBackend('helena@ajudanois.edu', 'PROFESSOR', 'PROFESSOR');
    renderizar('/sala/postagem/pesquisa?sala=1&tipo=6');

    expect(await screen.findByRole('link', { name: 'Postar avaliação' })).toBeInTheDocument();
    expect(screen.queryByTestId('chamada-no-mural')).not.toBeInTheDocument();
    expect(screen.queryByText('Nenhuma postagem deste tipo no mural.')).not.toBeInTheDocument();
  });
});
