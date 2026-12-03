package br.com.ajudanois.ajudanois.dominio.selecao.historico;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Objects;

import org.apache.commons.lang3.Validate;
import org.jspecify.annotations.Nullable;

import br.com.ajudanois.ajudanois.dominio.administrativo.materia.MateriaCodigo;
import dev.sauloaraujo.d5.framework.dominio.IObjetoValor;

/**
 * Disciplina com situação "Aprovado" extraída do histórico (F03, RN004): código, nome e média. O
 * código é o mesmo da matéria (F10, RN002), e é ele que a inscrição confere (RN008).
 */
public final class DisciplinaAprovada implements IObjetoValor {
	public static final int NOME_TAMANHO = 120;
	public static final String NOME_EM_BRANCO = "A disciplina do histórico está sem nome";
	public static final String NOME_LONGO = "O nome da disciplina tem no máximo " + NOME_TAMANHO + " caracteres";
	public static final String MEDIA_INVALIDA = "A média da disciplina deve ficar entre 0 e 10";

	private static final BigDecimal DEZ = BigDecimal.TEN;

	private final MateriaCodigo codigo;
	private final String nome;
	private final BigDecimal media;

	public DisciplinaAprovada(MateriaCodigo codigo, String nome, BigDecimal media) {
		this.codigo = Objects.requireNonNull(codigo);
		this.nome = Validate.notBlank(nome, NOME_EM_BRANCO).strip().replaceAll("\\s+", " ");
		Validate.isTrue(this.nome.length() <= NOME_TAMANHO, NOME_LONGO);
		Objects.requireNonNull(media);
		Validate.isTrue(media.signum() >= 0 && media.compareTo(DEZ) <= 0, MEDIA_INVALIDA);
		this.media = media.setScale(2, RoundingMode.HALF_UP);
	}

	public MateriaCodigo getCodigo() {
		return codigo;
	}

	public String getNome() {
		return nome;
	}

	public BigDecimal getMedia() {
		return media;
	}

	@Override
	public boolean equals(@Nullable Object outro) {
		return outro instanceof DisciplinaAprovada disciplina && disciplina.codigo.equals(codigo)
				&& disciplina.nome.equals(nome) && disciplina.media.equals(media);
	}

	@Override
	public int hashCode() {
		return Objects.hash(codigo, nome, media);
	}

	@Override
	public String toString() {
		return codigo + " " + nome + " " + media;
	}
}
