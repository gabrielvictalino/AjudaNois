package br.com.ajudanois.ajudanois.dominio.sala.relatoriomonitoria;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Objects;
import java.util.Optional;

import org.apache.commons.lang3.Validate;
import org.jspecify.annotations.Nullable;

import br.com.ajudanois.ajudanois.dominio.Email;
import br.com.ajudanois.ajudanois.dominio.administrativo.sala.SalaIdentificador;
import dev.sauloaraujo.d5.framework.dominio.IAgregado;

/**
 * Relatório que o monitor escreve sobre a monitoria de uma sala (F12). Nasce como rascunho, que só
 * o autor vê (RN006); depois de enviado, é lido pelos professores da sala e pela coordenação
 * (RN002 e RN007); se o autor o excluir depois do envio, fica só como excluído (RN008).
 */
public final class RelatorioMonitoria implements IAgregado<RelatorioMonitoriaIdentificador> {
	public static final int TITULO_TAMANHO = 100;
	public static final int TEXTO_TAMANHO = 5000;

	public static final String TITULO_EM_BRANCO = "Informe o título do relatório";
	public static final String TITULO_LONGO = "O título do relatório tem no máximo " + TITULO_TAMANHO + " caracteres";
	public static final String TEXTO_EM_BRANCO = "Informe o texto do relatório";
	public static final String TEXTO_LONGO = "O texto do relatório tem no máximo " + TEXTO_TAMANHO + " caracteres";
	public static final String DATAS_INCOERENTES = "As datas de envio e de exclusão não combinam com a situação do relatório";
	public static final String NAO_E_RASCUNHO = "Só o rascunho pode ser enviado";
	public static final String NAO_ENVIADO = "Só o relatório enviado fica guardado como excluído";
	public static final int ANEXOS_MAXIMO = 3;
	public static final String MUITOS_ANEXOS = "O relatório tem no máximo " + ANEXOS_MAXIMO + " anexos";

	private final Optional<RelatorioMonitoriaIdentificador> identificador;
	private final SalaIdentificador sala;
	private final Email monitor;
	private final String titulo;
	private final PeriodoCoberto periodo;
	private final String texto;
	private final List<AnexoRelatorio> anexos;
	private final SituacaoRelatorio situacao;
	private final Optional<LocalDateTime> enviadoEm;
	private final Optional<LocalDateTime> excluidoEm;

	/**
	 * Sem situação, o relatório é um rascunho: é assim que ele chega na inclusão e na alteração, que
	 * não mexem na situação nem nas datas (RN006). Sem anexos, a lista fica vazia (RN003).
	 */
	public RelatorioMonitoria(Optional<RelatorioMonitoriaIdentificador> identificador, SalaIdentificador sala,
			Email monitor, String titulo, PeriodoCoberto periodo, String texto, @Nullable List<AnexoRelatorio> anexos,
			Optional<SituacaoRelatorio> situacao,
			Optional<LocalDateTime> enviadoEm, Optional<LocalDateTime> excluidoEm) {
		this.identificador = Objects.requireNonNull(identificador);
		this.sala = Objects.requireNonNull(sala);
		this.monitor = Objects.requireNonNull(monitor);
		// RN003.
		this.titulo = Validate.notBlank(titulo, TITULO_EM_BRANCO).strip();
		Validate.isTrue(this.titulo.length() <= TITULO_TAMANHO, TITULO_LONGO);
		this.periodo = Objects.requireNonNull(periodo);
		this.texto = Validate.notBlank(texto, TEXTO_EM_BRANCO).strip();
		Validate.isTrue(this.texto.length() <= TEXTO_TAMANHO, TEXTO_LONGO);
		this.anexos = anexos == null ? List.of() : List.copyOf(anexos);
		Validate.isTrue(this.anexos.size() <= ANEXOS_MAXIMO, MUITOS_ANEXOS);
		this.situacao = Objects.requireNonNull(situacao).orElse(SituacaoRelatorio.RASCUNHO);
		this.enviadoEm = Objects.requireNonNull(enviadoEm);
		this.excluidoEm = Objects.requireNonNull(excluidoEm);
		var coerente = switch (this.situacao) {
		case RASCUNHO -> enviadoEm.isEmpty() && excluidoEm.isEmpty();
		case ENVIADO -> enviadoEm.isPresent() && excluidoEm.isEmpty();
		case EXCLUIDO -> enviadoEm.isPresent() && excluidoEm.isPresent();
		};
		Validate.isTrue(coerente, DATAS_INCOERENTES);
	}

	/** RN007: o rascunho passa a enviado e guarda a data e a hora do envio. */
	public RelatorioMonitoria enviar(LocalDateTime momento) {
		Objects.requireNonNull(momento);
		Validate.validState(rascunho(), NAO_E_RASCUNHO);
		return new RelatorioMonitoria(identificador, sala, monitor, titulo, periodo, texto, anexos,
				Optional.of(SituacaoRelatorio.ENVIADO), Optional.of(momento), Optional.empty());
	}

	/** RN008: o enviado passa a excluído, para sempre; o rascunho é apagado pelo serviço. */
	public RelatorioMonitoria marcarExcluido(LocalDateTime momento) {
		Objects.requireNonNull(momento);
		Validate.validState(situacao == SituacaoRelatorio.ENVIADO, NAO_ENVIADO);
		return new RelatorioMonitoria(identificador, sala, monitor, titulo, periodo, texto, anexos,
				Optional.of(SituacaoRelatorio.EXCLUIDO), enviadoEm, Optional.of(momento));
	}

	/** Não é getter, para não entrar no JSON do agregado. */
	public boolean rascunho() {
		return situacao == SituacaoRelatorio.RASCUNHO;
	}

	/** RN001: o autor é o monitor que escreveu o relatório. */
	public boolean escritoPor(Email pessoa) {
		Objects.requireNonNull(pessoa);
		return monitor.equals(pessoa);
	}

	/**
	 * RN002 e RN006: o autor sempre vê o próprio relatório; quem lê a sala (professor dela ou
	 * coordenador) só o vê depois do envio.
	 */
	public boolean legivelPor(Email leitor, boolean leitorDaSala) {
		Objects.requireNonNull(leitor);
		return escritoPor(leitor) || (!rascunho() && leitorDaSala);
	}

	@Override
	public Optional<RelatorioMonitoriaIdentificador> getIdentificador() {
		return identificador;
	}

	public SalaIdentificador getSala() {
		return sala;
	}

	public Email getMonitor() {
		return monitor;
	}

	public String getTitulo() {
		return titulo;
	}

	public PeriodoCoberto getPeriodo() {
		return periodo;
	}

	public String getTexto() {
		return texto;
	}

	public List<AnexoRelatorio> getAnexos() {
		return anexos;
	}

	public SituacaoRelatorio getSituacao() {
		return situacao;
	}

	public Optional<LocalDateTime> getEnviadoEm() {
		return enviadoEm;
	}

	public Optional<LocalDateTime> getExcluidoEm() {
		return excluidoEm;
	}
}
