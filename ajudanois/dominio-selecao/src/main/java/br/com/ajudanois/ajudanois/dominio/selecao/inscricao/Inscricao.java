package br.com.ajudanois.ajudanois.dominio.selecao.inscricao;

import java.time.LocalDateTime;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Objects;
import java.util.Optional;

import org.apache.commons.lang3.Validate;

import br.com.ajudanois.ajudanois.dominio.Email;
import br.com.ajudanois.ajudanois.dominio.administrativo.sala.SalaIdentificador;
import br.com.ajudanois.ajudanois.dominio.selecao.processoseletivo.ProcessoSeletivoIdentificador;
import dev.sauloaraujo.d5.framework.dominio.IAgregado;

/**
 * Candidatura do aluno a um processo seletivo, com as respostas do formulário (F03). A avaliação é da
 * F02: aprovar, com as salas em que o monitor fica, ou reprovar.
 */
public final class Inscricao implements IAgregado<InscricaoIdentificador> {
	public static final String VERSAO_INVALIDA = "A inscrição responde a um formulário já montado";
	public static final String SALAS_SO_NA_APROVACAO = "Só a inscrição aprovada tem salas alocadas";
	public static final String APROVADA_SEM_SALAS = "O aprovado fica em pelo menos uma sala";
	public static final String JA_AVALIADA = "O candidato já foi avaliado";
	public static final String CANCELADA = "A inscrição foi cancelada pelo aluno";

	private final Optional<InscricaoIdentificador> identificador;
	private final ProcessoSeletivoIdentificador processo;
	private final Email aluno;
	private final int versaoFormulario;
	private final List<RespostaFormulario> respostas;
	private final LocalDateTime inscritaEm;
	private final SituacaoInscricao situacao;
	private final List<SalaIdentificador> salasAlocadas;

	public Inscricao(Optional<InscricaoIdentificador> identificador, ProcessoSeletivoIdentificador processo,
			Email aluno, int versaoFormulario, List<RespostaFormulario> respostas, LocalDateTime inscritaEm,
			SituacaoInscricao situacao, List<SalaIdentificador> salasAlocadas) {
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
				SituacaoInscricao.APROVADA, salas);
	}

	/** F02, RN010 e RN014: o candidato reprovado vai para a lista de espera. */
	public Inscricao reprovar() {
		validarAguardando();
		return new Inscricao(identificador, processo, aluno, versaoFormulario, respostas, inscritaEm,
				SituacaoInscricao.REPROVADA, List.of());
	}

	/** Candidato do processo: toda inscrição que não foi cancelada. */
	public boolean isCandidato() {
		return situacao != SituacaoInscricao.CANCELADA;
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
}
