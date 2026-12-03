import type { ComponentType } from 'react';
import { createBrowserRouter, Navigate, type LoaderFunction, type RouteObject } from 'react-router';
import { exigirAutenticacao, RotaProtegida } from '../d5';
import { ErroRota } from '../d5/bootstrap/ErroRota';
import { App } from './App';
import { EmConstrucao } from './em-construcao/EmConstrucao';
import { paginasEmConstrucao } from './navegacao';

/**
 * Uma rota por página do menu e das abas da sala (ver `navegacao.ts`). Ao programar uma
 * funcionalidade, coloque as rotas dela antes de `paginasPendentes`: a primeira rota que casa com
 * o caminho é a usada, então a página real substitui a de "em construção".
 */
/**
 * Rota que carrega com `lazy` o módulo da página, com o componente `nome` e o `loader` que ele
 * exporta (o loader busca com `clienteConsultas.ensureQueryData` os dados que o componente lê).
 */
function pagina<M>(path: string, importar: () => Promise<M>, nome: keyof M & string): RouteObject {
  return {
    path,
    lazy: async () => {
      const modulo = (await importar()) as Record<string, unknown>;
      return {
        Component: modulo[nome] as ComponentType,
        loader: modulo['loader'] as LoaderFunction | undefined,
      };
    },
  };
}

const paginasPendentes: RouteObject[] = paginasEmConstrucao().map((pagina) => ({
  path: pagina.caminho.slice(1),
  element: <EmConstrucao titulo={pagina.titulo} funcionalidade={pagina.funcionalidade} />,
}));

export const rotas: RouteObject[] = [
  {
    path: '/',
    Component: App,
    // Caminhos que não correspondem a nenhuma rota
    ErrorBoundary: ErroRota,
    children: [
      {
        path: 'login',
        lazy: async () => ({ Component: (await import('./login/Login')).Login }),
      },
      {
        // Primeiro acesso pelo link do convite: fica fora do login, como a própria tela de login.
        path: 'primeiro-acesso',
        lazy: async () => ({
          Component: (await import('./usuario/PrimeiroAcesso')).PrimeiroAcesso,
        }),
      },
      {
        // Verificação pública do certificado (F08 RN015): qualquer pessoa, sem login.
        path: 'certificacao/certificado/verificacao',
        lazy: async () => ({
          Component: (await import('./certificado/VerificacaoCertificado')).VerificacaoCertificado,
        }),
      },
      {
        Component: RotaProtegida,
        // Erros dos loaders das rotas filhas, exibidos dentro do layout, com o menu
        ErrorBoundary: ErroRota,
        loader: exigirAutenticacao,
        children: [
          { index: true, element: <Navigate to="/inicio" replace /> },
          {
            path: 'inicio',
            lazy: async () => ({ Component: (await import('./inicio/Inicio')).Inicio }),
          },
          pagina(
            'administrativo/usuario/pesquisa',
            () => import('./usuario/UsuarioPesquisa'),
            'UsuarioPesquisa',
          ),
          pagina(
            'administrativo/usuario/autorizacao',
            () => import('./usuario/AutorizarEmails'),
            'AutorizarEmails',
          ),
          pagina(
            'administrativo/usuario/:id/visualizacao',
            () => import('./usuario/UsuarioDetalhe'),
            'UsuarioDetalhe',
          ),
          pagina(
            'administrativo/usuario/:id/materias',
            () => import('./usuario/MateriasProfessor'),
            'MateriasProfessor',
          ),
          pagina(
            'administrativo/usuario/:id/historico',
            () => import('./usuario/HistoricoUsuario'),
            'HistoricoUsuario',
          ),
          pagina(
            'sala/tipo-postagem/pesquisa',
            () => import('./tipo-postagem/TiposPostagem'),
            'TiposPostagem',
          ),
          pagina(
            'sala/tipo-postagem/inclusao',
            () => import('./tipo-postagem/InclusaoTipo'),
            'InclusaoTipo',
          ),
          pagina(
            'sala/tipo-postagem/:id/visualizacao',
            () => import('./tipo-postagem/DetalhesTipo'),
            'DetalhesTipo',
          ),
          pagina(
            'sala/tipo-postagem/:id/alteracao',
            () => import('./tipo-postagem/AlteracaoTipo'),
            'AlteracaoTipo',
          ),
          pagina(
            'sala/tipo-postagem/:id/exclusao',
            () => import('./tipo-postagem/ExclusaoTipo'),
            'ExclusaoTipo',
          ),
          pagina('administrativo/materia/pesquisa', () => import('./materia/Materias'), 'Materias'),
          pagina(
            'administrativo/materia/inclusao',
            () => import('./materia/InclusaoMateria'),
            'InclusaoMateria',
          ),
          pagina(
            'administrativo/materia/:id/alteracao',
            () => import('./materia/AlteracaoMateria'),
            'AlteracaoMateria',
          ),
          pagina(
            'administrativo/materia/:id/exclusao',
            () => import('./materia/ExclusaoMateria'),
            'ExclusaoMateria',
          ),
          pagina(
            'comunicacao/preferencia-notificacao/visualizacao',
            () => import('./notificacao/PreferenciasNotificacao'),
            'PreferenciasNotificacao',
          ),
          pagina(
            'comunicacao/notificacao/pesquisa',
            () => import('./notificacao/CaixaSaida'),
            'CaixaSaida',
          ),
          pagina(
            'comunicacao/notificacao/:id/visualizacao',
            () => import('./notificacao/DetalhesNotificacao'),
            'DetalhesNotificacao',
          ),
          pagina(
            'selecao/historico-academico/visualizacao',
            () => import('./historico-academico/HistoricoAcademico'),
            'HistoricoAcademico',
          ),
          pagina(
            'selecao/historico-academico/envio',
            () => import('./historico-academico/EnvioHistorico'),
            'EnvioHistorico',
          ),
          pagina(
            'selecao/historico-academico/conferencia',
            () => import('./historico-academico/ConferenciaHistorico'),
            'ConferenciaHistorico',
          ),
          pagina('administrativo/sala/pesquisa', () => import('./sala/Salas'), 'Salas'),
          pagina(
            'administrativo/sala/inclusao',
            () => import('./sala/InclusaoSala'),
            'InclusaoSala',
          ),
          pagina('administrativo/sala/entrada', () => import('./sala/EntradaSala'), 'EntradaSala'),
          pagina(
            'administrativo/sala/excluidas',
            () => import('./sala/SalasExcluidas'),
            'SalasExcluidas',
          ),
          pagina(
            'administrativo/sala/participantes',
            () => import('./sala/RedirecionarParticipantes'),
            'RedirecionarParticipantes',
          ),
          pagina(
            'administrativo/sala/:id/visualizacao',
            () => import('./sala/SalaVisualizacao'),
            'SalaVisualizacao',
          ),
          pagina(
            'administrativo/sala/:id/participantes',
            () => import('./sala/ParticipantesSala'),
            'ParticipantesSala',
          ),
          pagina(
            'administrativo/sala/:id/alteracao',
            () => import('./sala/AlteracaoSala'),
            'AlteracaoSala',
          ),
          pagina(
            'administrativo/sala/:id/exclusao',
            () => import('./sala/ExclusaoSala'),
            'ExclusaoSala',
          ),
          pagina(
            'sala/relatorio-monitoria/pesquisa',
            () => import('./relatorio-monitoria/RelatoriosMonitoria'),
            'RelatoriosMonitoria',
          ),
          pagina(
            'sala/relatorio-monitoria/inclusao',
            () => import('./relatorio-monitoria/InclusaoRelatorio'),
            'InclusaoRelatorio',
          ),
          pagina(
            'sala/relatorio-monitoria/:id/visualizacao',
            () => import('./relatorio-monitoria/DetalhesRelatorio'),
            'DetalhesRelatorio',
          ),
          pagina(
            'sala/relatorio-monitoria/:id/alteracao',
            () => import('./relatorio-monitoria/AlteracaoRelatorio'),
            'AlteracaoRelatorio',
          ),
          pagina(
            'sala/relatorio-monitoria/:id/exclusao',
            () => import('./relatorio-monitoria/ExclusaoRelatorio'),
            'ExclusaoRelatorio',
          ),
          pagina(
            'selecao/processo-seletivo/pesquisa',
            () => import('./processo-seletivo/ProcessosSeletivos'),
            'ProcessosSeletivos',
          ),
          pagina(
            'selecao/processo-seletivo/inclusao',
            () => import('./processo-seletivo/InclusaoProcesso'),
            'InclusaoProcesso',
          ),
          pagina(
            'selecao/processo-seletivo/:id/visualizacao',
            () => import('./processo-seletivo/ProcessoVisualizacao'),
            'ProcessoVisualizacao',
          ),
          pagina(
            'selecao/processo-seletivo/:id/alteracao',
            () => import('./processo-seletivo/AlteracaoProcesso'),
            'AlteracaoProcesso',
          ),
          pagina(
            'selecao/processo-seletivo/:id/exclusao',
            () => import('./processo-seletivo/ExclusaoProcesso'),
            'ExclusaoProcesso',
          ),
          pagina(
            'selecao/processo-seletivo/:id/formulario',
            () => import('./processo-seletivo/MontagemFormulario'),
            'MontagemFormulario',
          ),
          pagina(
            'selecao/processo-seletivo/:id/inscricoes',
            () => import('./processo-seletivo/Inscricoes'),
            'Inscricoes',
          ),
          pagina(
            'selecao/processo-seletivo/:id/avaliacao',
            () => import('./processo-seletivo/Avaliacao'),
            'Avaliacao',
          ),
          pagina('sala/postagem/pesquisa', () => import('./postagem/Mural'), 'Mural'),
          pagina(
            'sala/postagem/inclusao',
            () => import('./postagem/InclusaoPostagem'),
            'InclusaoPostagem',
          ),
          pagina(
            'sala/postagem/:id/visualizacao',
            () => import('./postagem/DetalhesPostagem'),
            'DetalhesPostagem',
          ),
          pagina(
            'sala/postagem/:id/alteracao',
            () => import('./postagem/AlteracaoPostagem'),
            'AlteracaoPostagem',
          ),
          pagina(
            'sala/postagem/:id/exclusao',
            () => import('./postagem/ExclusaoPostagem'),
            'ExclusaoPostagem',
          ),
          pagina(
            'comunicacao/conversa/pesquisa',
            () => import('./conversa/Conversas'),
            'Conversas',
          ),
          pagina(
            'comunicacao/conversa/inclusao',
            () => import('./conversa/NovaConversa'),
            'NovaConversa',
          ),
          pagina(
            'comunicacao/conversa/:id/visualizacao',
            () => import('./conversa/ConversaVisualizacao'),
            'ConversaVisualizacao',
          ),
          pagina(
            'comunicacao/chat-sala/visualizacao',
            () => import('./conversa/ChatSala'),
            'ChatSala',
          ),
          pagina(
            'comunicacao/mensagem/:id/alteracao',
            () => import('./conversa/AlteracaoMensagem'),
            'AlteracaoMensagem',
          ),
          pagina('sala/chamada/pesquisa', () => import('./chamada/ChamadasSala'), 'ChamadasSala'),
          pagina('sala/chamada/abertura', () => import('./chamada/AbrirChamada'), 'AbrirChamada'),
          pagina(
            'sala/chamada/frequencia',
            () => import('./chamada/ResumoPresenca'),
            'ResumoPresenca',
          ),
          pagina('sala/chamada/presenca', () => import('./chamada/PresencaLink'), 'PresencaLink'),
          pagina('sala/chamada/painel', () => import('./chamada/MinhaPresenca'), 'MinhaPresenca'),
          pagina(
            'sala/chamada/:id/visualizacao',
            () => import('./chamada/ChamadaVisualizacao'),
            'ChamadaVisualizacao',
          ),
          pagina(
            'sala/chamada/:id/alteracao',
            () => import('./chamada/AlteracaoChamada'),
            'AlteracaoChamada',
          ),
          pagina('sala/avaliacao/pesquisa', () => import('./avaliacao/Avaliacoes'), 'Avaliacoes'),
          pagina(
            'sala/avaliacao/minhas',
            () => import('./avaliacao/MinhasAvaliacoes'),
            'MinhasAvaliacoes',
          ),
          pagina('sala/avaliacao-avulsa/inclusao', () => import('./avaliacao/Avaliar'), 'Avaliar'),
          pagina(
            'sala/avaliacao-avulsa/:id/alteracao',
            () => import('./avaliacao/AlteracaoAvaliacaoAvulsa'),
            'AlteracaoAvaliacaoAvulsa',
          ),
          pagina(
            'sala/avaliacao-avulsa/:id/exclusao',
            () => import('./avaliacao/ExclusaoAvaliacaoAvulsa'),
            'ExclusaoAvaliacaoAvulsa',
          ),
          pagina(
            'sala/avaliacao-postada/inclusao',
            () => import('./avaliacao/PostarAvaliacao'),
            'PostarAvaliacao',
          ),
          pagina(
            'sala/avaliacao-postada/:id/visualizacao',
            () => import('./avaliacao/AcompanhamentoAvaliacao'),
            'AcompanhamentoAvaliacao',
          ),
          pagina(
            'sala/avaliacao-postada/:id/resposta',
            () => import('./avaliacao/RespostaAvaliacao'),
            'RespostaAvaliacao',
          ),
          pagina(
            'selecao/inscricao/pesquisa',
            () => import('./inscricao/ProcessosAbertos'),
            'ProcessosAbertos',
          ),
          pagina(
            'selecao/inscricao/formulario',
            () => import('./inscricao/InclusaoInscricao'),
            'InclusaoInscricao',
          ),
          pagina(
            'selecao/inscricao/:id/visualizacao',
            () => import('./inscricao/MinhaInscricao'),
            'MinhaInscricao',
          ),
          pagina(
            'sala/atividade/pesquisa',
            () => import('./atividade/AtividadesSala'),
            'AtividadesSala',
          ),
          pagina(
            'sala/atividade/inclusao',
            () => import('./atividade/InclusaoAtividade'),
            'InclusaoAtividade',
          ),
          pagina(
            'sala/atividade/:id/visualizacao',
            () => import('./atividade/AtividadeVisualizacao'),
            'AtividadeVisualizacao',
          ),
          pagina(
            'sala/atividade/:id/alteracao',
            () => import('./atividade/AlteracaoAtividade'),
            'AlteracaoAtividade',
          ),
          pagina(
            'sala/atividade/:id/exclusao',
            () => import('./atividade/ExclusaoAtividade'),
            'ExclusaoAtividade',
          ),
          pagina(
            'sala/atividade/:id/acompanhamento',
            () => import('./atividade/AcompanhamentoAtividade'),
            'AcompanhamentoAtividade',
          ),
          pagina(
            'sala/atividade/:id/entrega',
            () => import('./atividade/EntregarAtividade'),
            'EntregarAtividade',
          ),
          pagina(
            'sala/entrega/:id/visualizacao',
            () => import('./atividade/EntregaVisualizacao'),
            'EntregaVisualizacao',
          ),
          pagina(
            'sala/entrega/:id/correcao',
            () => import('./atividade/CorrecaoEntrega'),
            'CorrecaoEntrega',
          ),
          pagina(
            'certificacao/certificado/pesquisa',
            () => import('./certificado/Certificados'),
            'Certificados',
          ),
          pagina(
            'certificacao/certificado/geracao',
            () => import('./certificado/GeracaoCertificados'),
            'GeracaoCertificados',
          ),
          pagina(
            'certificacao/certificado/:id/visualizacao',
            () => import('./certificado/DetalhesCertificado'),
            'DetalhesCertificado',
          ),
          pagina(
            'certificacao/certificado/:id/aprovacao',
            () => import('./certificado/AprovacaoCertificado'),
            'AprovacaoCertificado',
          ),
          pagina(
            'certificacao/certificado/:id/recusa',
            () => import('./certificado/RecusaCertificado'),
            'RecusaCertificado',
          ),
          pagina(
            'certificacao/configuracao/visualizacao',
            () => import('./configuracao-certificado/ConfiguracoesCertificado'),
            'ConfiguracoesCertificado',
          ),
          pagina(
            'certificacao/assinatura/inclusao',
            () => import('./configuracao-certificado/InclusaoAssinatura'),
            'InclusaoAssinatura',
          ),
          pagina(
            'certificacao/assinatura/:id/alteracao',
            () => import('./configuracao-certificado/AlteracaoAssinatura'),
            'AlteracaoAssinatura',
          ),
          pagina(
            'certificacao/assinatura/:id/exclusao',
            () => import('./configuracao-certificado/ExclusaoAssinatura'),
            'ExclusaoAssinatura',
          ),
          pagina(
            'certificacao/configuracao-horas/:id/alteracao',
            () => import('./configuracao-certificado/AlteracaoHoras'),
            'AlteracaoHoras',
          ),
          ...paginasPendentes,
        ],
      },
    ],
  },
];

export const roteador = createBrowserRouter(rotas);
