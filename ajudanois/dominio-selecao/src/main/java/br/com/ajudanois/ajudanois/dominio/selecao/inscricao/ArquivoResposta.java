package br.com.ajudanois.ajudanois.dominio.selecao.inscricao;

import java.nio.charset.StandardCharsets;
import java.util.Arrays;
import java.util.Objects;

import org.apache.commons.lang3.Validate;
import org.jspecify.annotations.Nullable;

import dev.sauloaraujo.d5.framework.dominio.IObjetoValor;

/**
 * PDF enviado na resposta a uma pergunta de envio de arquivo (F03, RN011): só PDF, de até 5 MB. O
 * conteúdo fica guardado com a inscrição, para o aluno e para quem avalia (F02, RN010).
 */
public final class ArquivoResposta implements IObjetoValor {
	public static final long TAMANHO_MAXIMO = 5L * 1024 * 1024;
	public static final int NOME_TAMANHO = 200;
	public static final String NOME_EM_BRANCO_MODELO = "Informe o nome do arquivo da pergunta %d";
	public static final String NOME_LONGO_MODELO = "O nome do arquivo da pergunta %d tem no máximo " + NOME_TAMANHO
			+ " caracteres";
	public static final String VAZIO_MODELO = "O arquivo da pergunta %d está vazio";
	public static final String NAO_PDF_MODELO = "O arquivo da pergunta %d precisa ser um PDF";
	public static final String GRANDE_MODELO = "O arquivo da pergunta %d tem no máximo 5 MB";

	private static final byte[] ASSINATURA_PDF = "%PDF-".getBytes(StandardCharsets.US_ASCII);

	private final int pergunta;
	private final String nome;
	private final byte[] conteudo;

	public ArquivoResposta(int pergunta, String nome, byte[] conteudo) {
		Validate.isTrue(pergunta >= 1, RespostaFormulario.PERGUNTA_INVALIDA);
		this.pergunta = pergunta;
		Validate.isTrue(nome != null && !nome.isBlank(), NOME_EM_BRANCO_MODELO, pergunta);
		this.nome = nome.strip();
		Validate.isTrue(this.nome.length() <= NOME_TAMANHO, NOME_LONGO_MODELO, pergunta);
		Objects.requireNonNull(conteudo);
		Validate.isTrue(conteudo.length > 0, VAZIO_MODELO, pergunta);
		Validate.isTrue(ehPdf(this.nome, conteudo), NAO_PDF_MODELO, pergunta);
		Validate.isTrue(conteudo.length <= TAMANHO_MAXIMO, GRANDE_MODELO, pergunta);
		this.conteudo = conteudo.clone();
	}

	/** RN011: o nome termina em .pdf e o conteúdo começa com a assinatura de um PDF. */
	private static boolean ehPdf(String nome, byte[] conteudo) {
		return nome.toLowerCase(java.util.Locale.ROOT).endsWith(".pdf") && conteudo.length >= ASSINATURA_PDF.length
				&& Arrays.equals(Arrays.copyOf(conteudo, ASSINATURA_PDF.length), ASSINATURA_PDF);
	}

	public int getPergunta() {
		return pergunta;
	}

	public String getNome() {
		return nome;
	}

	public byte[] getConteudo() {
		return conteudo.clone();
	}

	public int getTamanho() {
		return conteudo.length;
	}

	@Override
	public boolean equals(@Nullable Object outro) {
		return outro instanceof ArquivoResposta arquivo && arquivo.pergunta == pergunta && arquivo.nome.equals(nome)
				&& Arrays.equals(arquivo.conteudo, conteudo);
	}

	@Override
	public int hashCode() {
		return Objects.hash(pergunta, nome, Arrays.hashCode(conteudo));
	}

	@Override
	public String toString() {
		return pergunta + ": " + nome;
	}
}
