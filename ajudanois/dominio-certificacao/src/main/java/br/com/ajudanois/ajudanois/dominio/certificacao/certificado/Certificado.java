package br.com.ajudanois.ajudanois.dominio.certificacao.certificado;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.Optional;

import org.apache.commons.lang3.Validate;

import br.com.ajudanois.ajudanois.dominio.Email;
import br.com.ajudanois.ajudanois.dominio.administrativo.materia.MateriaIdentificador;
import br.com.ajudanois.ajudanois.dominio.administrativo.sala.SalaIdentificador;
import br.com.ajudanois.ajudanois.dominio.certificacao.assinatura.CopiaAssinatura;
import br.com.ajudanois.ajudanois.dominio.selecao.historico.Semestre;
import dev.sauloaraujo.d5.framework.dominio.IAgregado;

/**
 * Certificado de uma monitoria (F08). Guarda só os identificadores do monitor, da matéria e das salas.
 * Nasce aguardando o aval (RN006); aprovado, recebe código, horas, data e a cópia da assinatura
 * (RN008); recusado, a justificativa (RN009). Cada mudança fica no histórico (RN016).
 */
public final class Certificado implements IAgregado<CertificadoIdentificador> {
	public static final int TEXTO_TAMANHO = 500;

	public static final String SEM_SALAS = "O certificado tem pelo menos uma sala";
	public static final String VERSAO_INVALIDA = "A versão do certificado começa em 1";
	public static final String SEM_HISTORICO = "O certificado tem pelo menos a geração no histórico";
	public static final String HORAS_INVALIDAS = "As horas do certificado não podem ser negativas";
	public static final String DADOS_INCOERENTES = "Os dados da emissão não combinam com a situação do certificado";
	public static final String JUSTIFICATIVA_EM_BRANCO = "Informe a justificativa da recusa";
	public static final String JUSTIFICATIVA_LONGA = "A justificativa tem no máximo " + TEXTO_TAMANHO + " caracteres";
	public static final String OBSERVACAO_LONGA = "A observação tem no máximo " + TEXTO_TAMANHO + " caracteres";
	public static final String NAO_AGUARDA_AVAL = "Só o certificado aguardando aval pode ser aprovado ou recusado";
	public static final String NAO_RECUSADO = "Só o certificado recusado pode ser reaberto";
	public static final String NAO_DISPONIVEL = "Só o certificado disponível pode ser reemitido ou cancelado";

	private final Optional<CertificadoIdentificador> identificador;
	private final Optional<CodigoCertificado> codigo;
	private final Email monitor;
	private final MateriaIdentificador materia;
	private final Semestre semestre;
	private final List<SalaIdentificador> salas;
	private final Optional<Integer> horasNaInscricao;
	private final SituacaoCertificado situacao;
	private final Optional<Integer> horas;
	private final Optional<LocalDate> emitidoEm;
	private final Optional<CopiaAssinatura> assinatura;
	private final Optional<Email> aprovadoPor;
	private final Optional<String> observacao;
	private final Optional<String> justificativaRecusa;
	private final int versao;
	private final List<EventoCertificado> historico;

	public Certificado(Optional<CertificadoIdentificador> identificador, Optional<CodigoCertificado> codigo,
			Email monitor, MateriaIdentificador materia, Semestre semestre, List<SalaIdentificador> salas,
			Optional<Integer> horasNaInscricao, SituacaoCertificado situacao, Optional<Integer> horas, Optional<LocalDate> emitidoEm,
			Optional<CopiaAssinatura> assinatura, Optional<Email> aprovadoPor, Optional<String> observacao,
			Optional<String> justificativaRecusa, int versao, List<EventoCertificado> historico) {
		this.identificador = Objects.requireNonNull(identificador);
		this.codigo = Objects.requireNonNull(codigo);
		this.monitor = Objects.requireNonNull(monitor);
		this.materia = Objects.requireNonNull(materia);
		this.semestre = Objects.requireNonNull(semestre);
		this.salas = List.copyOf(salas);
		Validate.isTrue(!this.salas.isEmpty(), SEM_SALAS);
		this.horasNaInscricao = Objects.requireNonNull(horasNaInscricao);
		Validate.isTrue(horasNaInscricao.orElse(0) >= 0, HORAS_INVALIDAS);
		this.situacao = Objects.requireNonNull(situacao);
		this.horas = Objects.requireNonNull(horas);
		Validate.isTrue(horas.orElse(0) >= 0, HORAS_INVALIDAS);
		this.emitidoEm = Objects.requireNonNull(emitidoEm);
		this.assinatura = Objects.requireNonNull(assinatura);
		this.aprovadoPor = Objects.requireNonNull(aprovadoPor);
		this.observacao = Objects.requireNonNull(observacao).map(String::strip).filter(texto -> !texto.isEmpty());
		Validate.isTrue(this.observacao.orElse("").length() <= TEXTO_TAMANHO, OBSERVACAO_LONGA);
		this.justificativaRecusa = Objects.requireNonNull(justificativaRecusa).map(String::strip)
				.filter(texto -> !texto.isEmpty());
		Validate.isTrue(this.justificativaRecusa.orElse("").length() <= TEXTO_TAMANHO, JUSTIFICATIVA_LONGA);
		Validate.isTrue(versao >= 1, VERSAO_INVALIDA);
		this.versao = versao;
		this.historico = List.copyOf(historico);
		Validate.isTrue(!this.historico.isEmpty(), SEM_HISTORICO);

		var emitido = codigo.isPresent() && horas.isPresent() && emitidoEm.isPresent() && assinatura.isPresent()
				&& aprovadoPor.isPresent();
		var semEmissao = codigo.isEmpty() && horas.isEmpty() && emitidoEm.isEmpty() && assinatura.isEmpty()
				&& aprovadoPor.isEmpty();
		var coerente = switch (situacao) {
		case AGUARDANDO_AVAL -> semEmissao && this.justificativaRecusa.isEmpty();
		case RECUSADO -> semEmissao && this.justificativaRecusa.isPresent();
		case DISPONIVEL, CANCELADO -> emitido && this.justificativaRecusa.isEmpty();
		};
		Validate.isTrue(coerente, DADOS_INCOERENTES);
	}

	/** RN006: o certificado de uma monitoria nasce aguardando o aval, na versão 1. */
	public static Certificado gerar(Monitoria monitoria, LocalDateTime momento, String responsavel) {
		Objects.requireNonNull(monitoria);
		return new Certificado(Optional.empty(), Optional.empty(), monitoria.aluno(), monitoria.materia(),
				monitoria.semestre(), monitoria.salas(), monitoria.horasNaInscricao(),
				SituacaoCertificado.AGUARDANDO_AVAL, Optional.empty(),
				Optional.empty(), Optional.empty(), Optional.empty(), Optional.empty(), Optional.empty(), 1,
				List.of(new EventoCertificado(TipoEventoCertificado.GERACAO, momento, responsavel)));
	}

	private List<EventoCertificado> comEvento(TipoEventoCertificado tipo, LocalDateTime momento, Email responsavel) {
		var novo = new ArrayList<>(historico);
		novo.add(new EventoCertificado(tipo, momento, responsavel.toString()));
		return novo;
	}

	/** RN004, RN005 e RN008: passa a disponível com o código, as horas, a data e a cópia da assinatura. */
	public Certificado aprovar(CodigoCertificado novoCodigo, int novasHoras, CopiaAssinatura copia,
			Email responsavel, Optional<String> novaObservacao, LocalDateTime momento) {
		Validate.validState(situacao == SituacaoCertificado.AGUARDANDO_AVAL, NAO_AGUARDA_AVAL);
		return new Certificado(identificador, Optional.of(novoCodigo), monitor, materia, semestre, salas, horasNaInscricao,
				SituacaoCertificado.DISPONIVEL, Optional.of(novasHoras), Optional.of(momento.toLocalDate()),
				Optional.of(copia), Optional.of(responsavel), novaObservacao, Optional.empty(), versao,
				comEvento(TipoEventoCertificado.APROVACAO, momento, responsavel));
	}

	/** RN009: a recusa exige justificativa, que o monitor vê. */
	public Certificado recusar(String justificativa, Email responsavel, LocalDateTime momento) {
		Validate.validState(situacao == SituacaoCertificado.AGUARDANDO_AVAL, NAO_AGUARDA_AVAL);
		Validate.notBlank(justificativa, JUSTIFICATIVA_EM_BRANCO);
		return new Certificado(identificador, codigo, monitor, materia, semestre, salas, horasNaInscricao,
				SituacaoCertificado.RECUSADO, horas, emitidoEm, assinatura, aprovadoPor, observacao,
				Optional.of(justificativa), versao, comEvento(TipoEventoCertificado.RECUSA, momento, responsavel));
	}

	/** RN009: o recusado volta a aguardar o aval. */
	public Certificado reabrir(Email responsavel, LocalDateTime momento) {
		Validate.validState(situacao == SituacaoCertificado.RECUSADO, NAO_RECUSADO);
		return new Certificado(identificador, codigo, monitor, materia, semestre, salas, horasNaInscricao,
				SituacaoCertificado.AGUARDANDO_AVAL, horas, emitidoEm, assinatura, aprovadoPor, observacao,
				Optional.empty(), versao, comEvento(TipoEventoCertificado.REABERTURA, momento, responsavel));
	}

	private Certificado cancelado(TipoEventoCertificado motivo, Email responsavel, LocalDateTime momento) {
		Validate.validState(situacao == SituacaoCertificado.DISPONIVEL, NAO_DISPONIVEL);
		return new Certificado(identificador, codigo, monitor, materia, semestre, salas, horasNaInscricao,
				SituacaoCertificado.CANCELADO, horas, emitidoEm, assinatura, aprovadoPor, observacao,
				justificativaRecusa, versao, comEvento(motivo, momento, responsavel));
	}

	/** RN012: a coordenação cancela sem reemitir; a vaga no limite de horas é liberada. */
	public Certificado cancelar(Email responsavel, LocalDateTime momento) {
		return cancelado(TipoEventoCertificado.CANCELAMENTO, responsavel, momento);
	}

	/** RN011: a versão atual é cancelada por ter sido substituída por uma reemissão. */
	public Certificado substituir(Email responsavel, LocalDateTime momento) {
		return cancelado(TipoEventoCertificado.REEMISSAO, responsavel, momento);
	}

	/**
	 * RN011: a nova versão, com novo código e a assinatura atual. Ela continua na vaga da anterior e com
	 * as mesmas horas, que vêm da inscrição no processo seletivo (RN004).
	 */
	public Certificado reemitida(CodigoCertificado novoCodigo, CopiaAssinatura copia, Email responsavel,
			LocalDateTime momento) {
		Validate.validState(situacao == SituacaoCertificado.DISPONIVEL, NAO_DISPONIVEL);
		return new Certificado(Optional.empty(), Optional.of(novoCodigo), monitor, materia, semestre, salas, horasNaInscricao,
				SituacaoCertificado.DISPONIVEL, horas, Optional.of(momento.toLocalDate()),
				Optional.of(copia), aprovadoPor, observacao, Optional.empty(), versao + 1,
				comEvento(TipoEventoCertificado.REEMISSAO, momento, responsavel));
	}

	/** RN005: só o certificado disponível com horas ocupa vaga no limite de monitorias com horas. */
	public boolean ocupaVagaComHoras() {
		return situacao == SituacaoCertificado.DISPONIVEL && horas.orElse(0) > 0;
	}

	/** RN015: válido é o certificado disponível. */
	public boolean valido() {
		return situacao == SituacaoCertificado.DISPONIVEL;
	}

	public boolean ehDe(Email pessoa) {
		return monitor.equals(pessoa);
	}

	@Override
	public Optional<CertificadoIdentificador> getIdentificador() {
		return identificador;
	}

	public Optional<CodigoCertificado> getCodigo() {
		return codigo;
	}

	public Email getMonitor() {
		return monitor;
	}

	public MateriaIdentificador getMateria() {
		return materia;
	}

	public Semestre getSemestre() {
		return semestre;
	}

	public List<SalaIdentificador> getSalas() {
		return salas;
	}

	/** RN004: as horas que a monitoria valia quando o monitor se inscreveu no processo seletivo. */
	public Optional<Integer> getHorasNaInscricao() {
		return horasNaInscricao;
	}

	public SituacaoCertificado getSituacao() {
		return situacao;
	}

	public Optional<Integer> getHoras() {
		return horas;
	}

	public Optional<LocalDate> getEmitidoEm() {
		return emitidoEm;
	}

	public Optional<CopiaAssinatura> getAssinatura() {
		return assinatura;
	}

	public Optional<Email> getAprovadoPor() {
		return aprovadoPor;
	}

	public Optional<String> getObservacao() {
		return observacao;
	}

	public Optional<String> getJustificativaRecusa() {
		return justificativaRecusa;
	}

	public int getVersao() {
		return versao;
	}

	public List<EventoCertificado> getHistorico() {
		return historico;
	}
}
