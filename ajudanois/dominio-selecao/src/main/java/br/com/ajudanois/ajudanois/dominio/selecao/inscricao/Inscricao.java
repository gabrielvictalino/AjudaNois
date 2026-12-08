package br.com.ajudanois.ajudanois.dominio.selecao.inscricao;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Objects;
import java.util.Optional;

import org.apache.commons.lang3.Validate;

import br.com.ajudanois.ajudanois.dominio.Email;
import br.com.ajudanois.ajudanois.dominio.administrativo.sala.SalaIdentificador;
import br.com.ajudanois.ajudanois.dominio.selecao.processoseletivo.Formulario;
import br.com.ajudanois.ajudanois.dominio.selecao.processoseletivo.Pergunta;
import br.com.ajudanois.ajudanois.dominio.selecao.processoseletivo.ProcessoSeletivoIdentificador;
import br.com.ajudanois.ajudanois.dominio.selecao.processoseletivo.TipoPergunta;
import dev.sauloaraujo.d5.framework.dominio.IAgregado;

/**
 * Candidatura do aluno a um processo seletivo, com as respostas do formulário (F03). A avaliação é da
 * F02: aprovar, com as salas em que o monitor fica, ou reprovar.
 */
public final class Inscricao implements IAgregado<InscricaoIdentificador> {
	public static final String VERSAO_INVALIDA = "A inscrição responde a um formulário já montado";
	public static final String SALAS_SO_NA_APROVACAO = "Só a inscrição aprovada tem salas alocadas";
	public static final String APROVADA_SEM_SALAS = "O aprovado fica em pelo menos uma sala";
	public static final String HORAS_INVALIDAS = "As horas da monitoria são maiores que zero";
	public static final String JA_AVALIADA = "O candidato já foi avaliado";
	public static final String CANCELADA = "A inscrição foi cancelada pelo aluno";
	public static final String SO_CANCELADA_REABRE = "Só a inscrição cancelada pode ser feita de novo";
	public static final String FORMULARIO_NAO_MONTADO = "O processo ainda não tem formulário de inscrição";
	public static final String PERGUNTA_INEXISTENTE_MODELO = "O formulário não tem a pergunta %d";
	public static final String RESPOSTA_REPETIDA_MODELO = "A pergunta %d foi respondida mais de uma vez";
	public static final String SEM_RESPOSTA_OBRIGATORIA_MODELO = "Responda à pergunta obrigatória %d: %s";
	public static final String UMA_RESPOSTA_MODELO = "A pergunta %d tem uma única resposta";
	public static final String UMA_OPCAO_MODELO = "Marque uma única opção na pergunta %d";
	public static final String OPCAO_INEXISTENTE_MODELO = "A opção \"%s\" não existe na pergunta %d";
	public static final String OPCAO_REPETIDA_MODELO = "A opção \"%s\" foi marcada mais de uma vez na pergunta %d";
	public static final String ARQUIVO_FORA_DO_LUGAR_MODELO = "A pergunta %d não é de envio de arquivo";
	public static final String RESPOSTA_SEM_ARQUIVO_MODELO = "Envie o PDF da pergunta %d";

	private final Optional<InscricaoIdentificador> identificador;
	private final ProcessoSeletivoIdentificador processo;
	private final Email aluno;
	private final int versaoFormulario;
	private final List<RespostaFormulario> respostas;
	private final LocalDateTime inscritaEm;
	private final SituacaoInscricao situacao;
	private final List<SalaIdentificador> salasAlocadas;
	private final Optional<Integer> horasMonitoria;

	public Inscricao(Optional<InscricaoIdentificador> identificador, ProcessoSeletivoIdentificador processo,
			Email aluno, int versaoFormulario, List<RespostaFormulario> respostas, LocalDateTime inscritaEm,
			SituacaoInscricao situacao, List<SalaIdentificador> salasAlocadas, Optional<Integer> horasMonitoria) {
		this.identificador = Objects.requireNonNull(identificador);
		this.processo = Objects.requireNonNull(processo);
		this.aluno = Objects.requireNonNull(aluno);
		Validate.isTrue(versaoFormulario >= 1, VERSAO_INVALIDA);
		this.versaoFormulario = versaoFormulario;
		this.respostas = List.copyOf(Objects.requireNonNull(respostas));
		this.inscritaEm = Objects.requireNonNull(inscritaEm);
		this.situacao = Objects.requireNonNull(situacao);
		this.salasAlocadas = List.copyOf(new LinkedHashSet<>(Objects.requireNonNull(salasAlocadas)));
		if (situacao == SituacaoInscricao.APROVADA) {
			Validate.isTrue(!this.salasAlocadas.isEmpty(), APROVADA_SEM_SALAS);
		} else {
			Validate.isTrue(this.salasAlocadas.isEmpty(), SALAS_SO_NA_APROVACAO);
		}
		this.horasMonitoria = Objects.requireNonNull(horasMonitoria);
		Validate.isTrue(horasMonitoria.orElse(1) > 0, HORAS_INVALIDAS);
	}

	/**
	 * F03, RN008 e RN010 a RN012: inscrição nova, que responde à versão atual do formulário. As
	 * respostas às perguntas de envio de arquivo são os nomes dos PDFs enviados. A inscrição guarda as
	 * horas que a monitoria vale neste momento, usadas depois no certificado (F08, RN004).
	 */
	public static Inscricao nova(ProcessoSeletivoIdentificador processo, Email aluno, Formulario formulario,
			List<RespostaFormulario> respostas, List<ArquivoResposta> arquivos, LocalDateTime agora,
			Optional<Integer> horasMonitoria) {
		return new Inscricao(Optional.empty(), processo, aluno, versaoMontada(formulario),
				conferirRespostas(formulario, respostas, arquivos), agora, SituacaoInscricao.INSCRITA, List.of(),
				horasMonitoria);
	}

	/** F03, RN014: depois de cancelar, o aluno se inscreve de novo no mesmo processo, com respostas novas e as horas de agora. */
	public Inscricao reabrir(Formulario formulario, List<RespostaFormulario> novasRespostas,
			List<ArquivoResposta> arquivos, LocalDateTime agora, Optional<Integer> novasHoras) {
		Validate.validState(situacao == SituacaoInscricao.CANCELADA, SO_CANCELADA_REABRE);
		return new Inscricao(identificador, processo, aluno, versaoMontada(formulario),
				conferirRespostas(formulario, novasRespostas, arquivos), agora, SituacaoInscricao.INSCRITA, List.of(),
				novasHoras);
	}

	/** F03, RN014: só a inscrição que ainda não foi avaliada é cancelada. */
	public Inscricao cancelar() {
		validarAguardando();
		return new Inscricao(identificador, processo, aluno, versaoFormulario, respostas, inscritaEm,
				SituacaoInscricao.CANCELADA, List.of(), horasMonitoria);
	}

	private static int versaoMontada(Formulario formulario) {
		Objects.requireNonNull(formulario);
		Validate.validState(formulario.isMontado(), FORMULARIO_NAO_MONTADO);
		return formulario.getVersao();
	}

	/**
	 * F03, RN010 e RN011: percorre as perguntas do formulário (padrão Iterator) e confere cada resposta
	 * com o tipo da pergunta. Devolve as respostas na ordem das perguntas, com os nomes dos arquivos.
	 */
	private static List<RespostaFormulario> conferirRespostas(Formulario formulario,
			List<RespostaFormulario> respostas, List<ArquivoResposta> arquivos) {
		Objects.requireNonNull(respostas);
		Objects.requireNonNull(arquivos);
		var quantidade = formulario.getQuantidade();
		var respondidas = new HashSet<Integer>();
		for (var resposta : respostas) {
			Objects.requireNonNull(resposta);
			Validate.isTrue(resposta.getPergunta() <= quantidade, PERGUNTA_INEXISTENTE_MODELO, resposta.getPergunta());
			Validate.isTrue(respondidas.add(resposta.getPergunta()), RESPOSTA_REPETIDA_MODELO, resposta.getPergunta());
		}
		for (var arquivo : arquivos) {
			Objects.requireNonNull(arquivo);
			Validate.isTrue(arquivo.getPergunta() <= quantidade, PERGUNTA_INEXISTENTE_MODELO, arquivo.getPergunta());
			Validate.isTrue(respondidas.add(arquivo.getPergunta()), RESPOSTA_REPETIDA_MODELO, arquivo.getPergunta());
		}

		var conferidas = new ArrayList<RespostaFormulario>();
		for (var iterador = formulario.iterator(); iterador.hasNext();) {
			var pergunta = iterador.next();
			var numero = iterador.getNumero();
			var valores = respostas.stream().filter(resposta -> resposta.getPergunta() == numero).findFirst()
					.map(RespostaFormulario::getValores).orElse(List.of());
			var arquivo = arquivos.stream().filter(enviado -> enviado.getPergunta() == numero).findFirst();
			if (pergunta.getTipo() == TipoPergunta.ENVIO_ARQUIVO) {
				Validate.isTrue(valores.isEmpty(), RESPOSTA_SEM_ARQUIVO_MODELO, numero);
				valores = arquivo.map(enviado -> List.of(enviado.getNome())).orElse(List.of());
			} else {
				Validate.isTrue(arquivo.isEmpty(), ARQUIVO_FORA_DO_LUGAR_MODELO, numero);
				conferirValores(pergunta, numero, valores);
			}
			Validate.isTrue(!pergunta.isObrigatoria() || !valores.isEmpty(), SEM_RESPOSTA_OBRIGATORIA_MODELO, numero,
					pergunta.getEnunciado());
			if (!valores.isEmpty()) {
				conferidas.add(new RespostaFormulario(numero, valores));
			}
		}
		return conferidas;
	}

	/** Texto: uma resposta; múltipla escolha: uma opção; caixas de seleção: opções do formulário sem repetir. */
	private static void conferirValores(Pergunta pergunta, int numero, List<String> valores) {
		if (!pergunta.getTipo().isDeMarcar()) {
			Validate.isTrue(valores.size() <= 1, UMA_RESPOSTA_MODELO, numero);
			return;
		}
		if (pergunta.getTipo() == TipoPergunta.MULTIPLA_ESCOLHA) {
			Validate.isTrue(valores.size() <= 1, UMA_OPCAO_MODELO, numero);
		}
		var marcadas = new HashSet<String>();
		for (var valor : valores) {
			Validate.isTrue(pergunta.getOpcoes().contains(valor), OPCAO_INEXISTENTE_MODELO, valor, numero);
			Validate.isTrue(marcadas.add(valor), OPCAO_REPETIDA_MODELO, valor, numero);
		}
	}

	private void validarAguardando() {
		Validate.validState(situacao != SituacaoInscricao.CANCELADA, CANCELADA);
		Validate.validState(situacao == SituacaoInscricao.INSCRITA, JA_AVALIADA);
	}

	/** F02, RN010 a RN012: o candidato aprovado vira monitor nas salas escolhidas. */
	public Inscricao aprovar(List<SalaIdentificador> salas) {
		Objects.requireNonNull(salas);
		Validate.isTrue(!salas.isEmpty(), APROVADA_SEM_SALAS);
		validarAguardando();
		return new Inscricao(identificador, processo, aluno, versaoFormulario, respostas, inscritaEm,
				SituacaoInscricao.APROVADA, salas, horasMonitoria);
	}

	/** F02, RN010 e RN014: o candidato reprovado vai para a lista de espera. */
	public Inscricao reprovar() {
		validarAguardando();
		return new Inscricao(identificador, processo, aluno, versaoFormulario, respostas, inscritaEm,
				SituacaoInscricao.REPROVADA, List.of(), horasMonitoria);
	}

	/** Candidato do processo: toda inscrição que não foi cancelada. */
	public boolean isCandidato() {
		return situacao != SituacaoInscricao.CANCELADA;
	}

	/**
	 * F03, RN009: a inscrição ativa aguarda avaliação, ou foi aprovada num processo que ainda vale. Quem
	 * decide se o processo vale é o serviço, que conhece o processo.
	 */
	public boolean isAprovada() {
		return situacao == SituacaoInscricao.APROVADA;
	}

	public boolean isAguardandoAvaliacao() {
		return situacao == SituacaoInscricao.INSCRITA;
	}

	@Override
	public Optional<InscricaoIdentificador> getIdentificador() {
		return identificador;
	}

	public ProcessoSeletivoIdentificador getProcesso() {
		return processo;
	}

	public Email getAluno() {
		return aluno;
	}

	public int getVersaoFormulario() {
		return versaoFormulario;
	}

	public List<RespostaFormulario> getRespostas() {
		return respostas;
	}

	public LocalDateTime getInscritaEm() {
		return inscritaEm;
	}

	public SituacaoInscricao getSituacao() {
		return situacao;
	}

	public List<SalaIdentificador> getSalasAlocadas() {
		return salasAlocadas;
	}

	/** F02, RN010: cada sala em que o monitor aprovado atua ocupa uma vaga do processo. */
	public int getVagasOcupadas() {
		return salasAlocadas.size();
	}

	/** F08, RN004: as horas que a monitoria valia na inscrição; vazio nas inscrições antigas. */
	public Optional<Integer> getHorasMonitoria() {
		return horasMonitoria;
	}
}
