package br.com.ajudanois.ajudanois.dominio.sala.avaliacao;

import java.time.LocalDateTime;
import java.util.Objects;
import java.util.Optional;

import org.apache.commons.lang3.Validate;

import br.com.ajudanois.ajudanois.dominio.Email;

/**
 * Avaliação de um monitor feita por um aluno (F13): a avulsa, só com texto, ou a resposta à
 * avaliação postada pelo professor, com estrelas. É o assunto do padrão Proxy: quem lê recebe a
 * avaliação embrulhada em {@link AvaliacaoAnonima}, que não entrega o autor (RN008).
 */
public interface IAvaliacao {
	int TEXTO_TAMANHO = 1000;
	String TEXTO_EM_BRANCO = "Escreva a avaliação";
	String TEXTO_LONGO = "A avaliação tem no máximo " + TEXTO_TAMANHO + " caracteres";

	Email getMonitor();

	/** Quem enviou. Só o próprio aluno e os serviços de domínio leem o autor (RN008). */
	Email getAutor();

	/** Como o autor aparece para quem lê. */
	String getAutorExibido();

	String getTexto();

	/** Nota de 1 a 5 estrelas, só nas respostas à avaliação postada (RN006). */
	Optional<Integer> getEstrelas();

	LocalDateTime getEnviadaEm();

	SituacaoAvaliacao getSituacao();

	/** Quando foi editada ou excluída (RN010). */
	Optional<LocalDateTime> getAlteradaEm();

	/** RN002 e RN006: texto obrigatório, com até {@value #TEXTO_TAMANHO} caracteres. */
	static String validarTexto(String texto) {
		Objects.requireNonNull(texto);
		var limpo = texto.strip();
		Validate.isTrue(!limpo.isEmpty(), TEXTO_EM_BRANCO);
		Validate.isTrue(limpo.length() <= TEXTO_TAMANHO, TEXTO_LONGO);
		return limpo;
	}
}
