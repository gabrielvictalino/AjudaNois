// Casca comum do protótipo: barra lateral com as funcionalidades e cabeçalho que identifica a funcionalidade da tela.
const FUNCIONALIDADES = [
  { cod: 'F01', nome: 'Gerenciamento de postagens', arq: 'F01-gerenciamento-postagens.html', desc: 'A coordenação cadastra os tipos de postagem, com nome e cor.',
    passos: ['Crie um tipo chamado "Monitoria extra" e escolha uma cor.', 'Tente criar outro tipo chamado " aula ": o nome repetido é recusado.', 'Exclua o tipo "Evento" e leia a confirmação com o número de postagens.'] },
  { cod: 'F02', nome: 'Gerenciar processo seletivo', arq: 'F02-gerenciar-processo.html', desc: 'O professor cria o processo, monta o formulário de inscrição, avalia os candidatos e aloca os aprovados nas salas.',
    passos: ['Crie um processo e, em "Formulário", adicione uma pergunta de caixas de seleção: a versão aumenta ao salvar.', 'Abra o formulário da "Seleção complementar · 2026.2": ele está bloqueado porque há inscritos.', 'Em "Ver inscrições" da "Seleção complementar", leia as respostas e o histórico de um candidato e aprove escolhendo as salas.'] },
  { cod: 'F03', nome: 'Executar processo seletivo', arq: 'F03-executar-processo.html', desc: 'O aluno envia o histórico do semestre, se inscreve respondendo ao formulário, acompanha o resultado e pode cancelar.',
    passos: ['Como Vagner, envie o PDF do seu histórico ou use o histórico de exemplo e confira as disciplinas extraídas.', 'Como Ana, inscreva-se na "Seleção de monitores · 2027.1" respondendo ao formulário e depois tente a "Seleção complementar BD".', 'Como Bruno, tente se inscrever na "Seleção 2027.1": a média dele é menor que a nota mínima.'] },
  { cod: 'F04', nome: 'Gerenciamento de salas', arq: 'F04-gerenciamento-salas.html', desc: 'Criar, arquivar e excluir salas, e a entrada de alunos por e-mail, código ou QR Code.',
    passos: ['Crie uma sala e abra-a para ver o código e o QR Code.', 'Como Bruno, entre com o código da sala ou leia o QR Code.', 'Como Coordenação, exclua uma sala e restaure-a em "Excluídas recentemente".'] },
  { cod: 'F05', nome: 'Atividades', arq: 'F05-atividades.html', desc: 'Questões com pontos, entrega única, regras de atraso, correção e notas.',
    passos: ['Como Professor, crie uma atividade com uma questão de marcar e uma escrita.', 'Como Bruno, entregue o "Quiz · Condicionais" com atraso: a nota fica limitada a 8,00.', 'Volte ao professor e corrija a entrega do Bruno na Lista 03.', 'Edite o "Quiz · Condicionais" e prorrogue o prazo vencido: a entrega atrasada da Carla passa a valer no prazo.'] },
  { cod: 'F06', nome: 'Publicação de postagens', arq: 'F06-publicacao-postagens.html', desc: 'O mural da sala com aula, atividade, comunicado, material didático e extra.',
    passos: ['Escolha um tipo de postagem e veja os campos mudarem.', 'Publique um comunicado só para o Bruno e veja o mural como Ana: ele não aparece.', 'Edite um comunicado seu: as leituras são zeradas.'] },
  { cod: 'F07', nome: 'Canal de comunicação', arq: 'F07-canal-comunicacao.html', desc: 'Chat individual, comentários das postagens e chat geral da sala.',
    passos: ['Clique no avatar da Carla para abrir uma conversa individual.', 'Responda uma mensagem pela seta e clique no trecho citado.', 'Como Helena, oculte uma mensagem no chat da sala.'] },
  { cod: 'F08', nome: 'Certificados de monitoria', arq: 'F08-certificados.html', desc: 'Assinatura, horas por monitoria, aval, PDF e verificação pública.',
    passos: ['Como Coordenação, aprove os dois certificados pendentes do Lucas: o segundo sai sem horas.', 'Altere as horas na aba "Configuração de horas".', 'Como Público, verifique o código AN-2026-001.'] },
  { cod: 'F09', nome: 'Gerenciamento de usuários', arq: 'F09-gerenciamento-usuarios.html', desc: 'E-mails autorizados, papéis, convites e login com e-mail e senha.',
    passos: ['Autorize vários e-mails de uma vez como Aluno.', 'Tente autorizar de novo carla@aluno.edu como Professor: o papel dela continua Aluno, porque não pode ser alterado.', 'Na tela de login, abra o convite de bruno@aluno.edu e crie a conta.', 'Em "Editar matérias", tente tirar 00008 da Helena: ninguém mais leciona essa matéria.'] },
  { cod: 'F10', nome: 'Gerenciamento de matérias', arq: 'F10-gerenciamento-materias.html', desc: 'Cadastro, professores, arquivamento e exclusão de matérias.',
    passos: ['Arquive a matéria 00008 e veja a conta da Helena.', 'Exclua "Cálculo I", a única matéria que nunca foi usada.', 'Tente cadastrar o código 00030, que já existe arquivado.', 'Edite 00008 e tire a Helena: ela ainda participa de uma sala da matéria.'] },
  { cod: 'F11', nome: 'Registro de presença', arq: 'F11-registro-presenca.html', desc: 'Chamada por link, presença manual e painel de presença do aluno.',
    passos: ['Como Monitor, abra a chamada de hoje com tempo limite de 2 horas.', 'Como Ana, abra o link e clique em "Estou presente".', 'Mude "Agora" para 16:01 e veja a chamada encerrar sozinha.'] },
  { cod: 'F12', nome: 'Relatório de monitoria', arq: 'F12-relatorio-monitoria.html', desc: 'O monitor escreve relatórios sobre a monitoria da sala, e o professor da sala e a coordenação leem.',
    passos: ['Como Lucas, crie um relatório e tente pôr o fim do período no futuro: ele é recusado.', 'Ainda como Lucas, envie o rascunho "Relatório de novembro (parcial)" e veja-o como Helena.', 'Como Lucas, exclua o "Relatório de setembro" e veja como Coordenação: só aparece que ele foi excluído.', 'Como Ricardo, veja que só aparecem os relatórios de Banco de dados · Turma A.'] },
  { cod: 'F13', nome: 'Avaliação', arq: 'F13-avaliacao.html', desc: 'Alunos avaliam o monitor de forma anônima: a avaliação avulsa, só com texto, e a postada pelo professor no mural, com estrelas.',
    passos: ['Como Ana, tente fazer uma avaliação avulsa: ela já enviou uma neste mês. Mude "Hoje" para dezembro e envie.', 'Como Ana, abra "Ver avaliações anônimas", edite uma avaliação, exclua outra e oculte uma delas: depois de confirmar, ela some da lista dela de vez.', 'Como Helena, veja a avaliação editada e a excluída da Ana; depois poste a avaliação do monitor e veja o botão de postar sumir.', 'Como Bruno, na sala Banco de dados, abra "Avaliar monitor" no mural e responda com estrelas e texto.'] },
  { cod: 'EX01', nome: 'Notificações por e-mail', arq: 'EX01-notificacoes-email.html', desc: 'E-mails enviados quando acontece algo que a pessoa precisa saber.',
    passos: ['Clique nos eventos e acompanhe a caixa de entrada.', 'Cada e-mail traz um link direto para o item no sistema.'] }
];

const GRUPOS = [
  { nome: 'Sala de aula', itens: ['F04', 'F06', 'F05', 'F11', 'F07', 'F12', 'F13'] },
  { nome: 'Seleção de monitores', itens: ['F02', 'F03'] },
  { nome: 'Certificados', itens: ['F08'] },
  { nome: 'Administração', itens: ['F09', 'F10', 'F01'] },
  { nome: 'Extras', itens: ['EX01'] }
];

const porCodigo = cod => FUNCIONALIDADES.find(f => f.cod === cod);
const grupoDe = cod => GRUPOS.find(g => g.itens.includes(cod));

function montarLateral(atual) {
  return `<a class="marca" href="index.html"><span class="selo" aria-hidden="true">✎</span><span>AjudaNois<small>Meu monitor, minha vida · protótipo</small></span></a>
    <nav aria-label="Funcionalidades">${GRUPOS.map(g => `<div class="grupo"><div class="grupo-nome">${g.nome}</div>${g.itens.map(c => { const f = porCodigo(c); return `<a class="item ${c === atual ? 'ativo' : ''}" href="${f.arq}" ${c === atual ? 'aria-current="page"' : ''}><span class="cod">${f.cod}</span><span>${f.nome}</span></a>`; }).join('')}</div>`).join('')}</nav>`;
}

// The rules come from regras.js, generated from funcionalidades_oficiais.md by gerar_regras.py.
function mostrarRegras(cod, alvo) {
  if (typeof REGRAS === 'undefined') {
    const s = document.createElement('script');
    s.src = 'regras.js';
    s.onload = () => mostrarRegras(cod, alvo);
    document.head.appendChild(s);
    return;
  }
  const f = REGRAS[cod];
  if (!f || !f.regras.length) { alvo.remove(); return; }
  const esc = t => String(t).replace(/[&<>"]/g, c => ({ '&': '&amp;', '<': '&lt;', '>': '&gt;', '"': '&quot;' }[c]));
  const texto = linhas => {
    let h = '', lista = [];
    const fechar = () => { if (lista.length) { h += `<ul>${lista.map(i => `<li>${esc(i)}</li>`).join('')}</ul>`; lista = []; } };
    linhas.forEach(l => { if (l.startsWith('- ')) lista.push(l.slice(2)); else { fechar(); h += `<p>${esc(l)}</p>`; } });
    fechar();
    return h;
  };
  alvo.innerHTML = `<details open><summary>Regras de negócio <span>${f.regras.length}</span></summary>
    <div class="regras-lista">${f.regras.map(r => `<article class="regra"><div class="regra-tit"><span class="codigo">${r.cod}</span><h3>${esc(r.tit)}</h3></div>${texto(r.linhas)}</article>`).join('')}</div>
  </details>`;
}

function montarTopo(cod, perfis) {
  const f = porCodigo(cod), i = FUNCIONALIDADES.indexOf(f), g = grupoDe(cod);
  const ordem = GRUPOS.flatMap(x => x.itens), j = ordem.indexOf(cod);
  const anterior = porCodigo(ordem[j - 1]), proxima = porCodigo(ordem[j + 1]);
  document.title = `${f.cod} · ${f.nome}`;
  const main = document.querySelector('main');
  const shell = document.createElement('div');
  shell.className = 'shell';
  shell.innerHTML = `
    <aside class="lateral" id="lateral">${montarLateral(cod)}</aside>
    <div class="area">
      <header class="cabecalho">
        <button class="botao-menu" type="button" aria-controls="lateral" aria-expanded="false" onclick="const l=document.getElementById('lateral');const a=l.classList.toggle('aberta');this.setAttribute('aria-expanded',a)">☰ Funcionalidades</button>
        <div class="trilha"><a href="index.html">Funcionalidades</a><span aria-hidden="true">›</span><span>${g.nome}</span></div>
        <div class="titulo"><span class="codigo">${f.cod}</span><h1>${f.nome}</h1></div>
        <p class="desc">${f.desc}</p>
        ${perfis ? `<div class="perfis" aria-label="Perfis desta tela">${perfis.split(/,| e /).map(p => p.trim()).filter(Boolean).map(p => `<span>${p}</span>`).join('')}</div>` : ''}
        <details open><summary>Experimente nesta tela</summary><ol>${f.passos.map(p => `<li>${p}</li>`).join('')}</ol></details>
      </header>
      <div class="slot"></div>
      <section class="regras" aria-label="Regras de negócio"></section>
      <nav class="rodape-nav" aria-label="Navegação entre funcionalidades">
        ${anterior ? `<a href="${anterior.arq}"><small>← Anterior · ${anterior.cod}</small><span>${anterior.nome}</span></a>` : '<span></span>'}
        ${proxima ? `<a class="prox" href="${proxima.arq}"><small>Próxima · ${proxima.cod} →</small><span>${proxima.nome}</span></a>` : '<span></span>'}
      </nav>
    </div>`;
  document.body.prepend(shell);
  shell.querySelector('.slot').replaceWith(main);
  mostrarRegras(cod, shell.querySelector('.regras'));
  document.addEventListener('click', e => {
    const l = document.getElementById('lateral');
    if (l.classList.contains('aberta') && !l.contains(e.target) && !e.target.closest('.botao-menu')) {
      l.classList.remove('aberta');
      document.querySelector('.botao-menu').setAttribute('aria-expanded', 'false');
    }
  });
}
