package br.com.ajudanois.ajudanois.ui.backend.seguranca;

import java.util.Map;
import java.util.NoSuchElementException;

import org.springframework.core.Ordered;
import org.springframework.core.annotation.Order;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

/**
 * Troca a mensagem "Corpo da requisição inválido.", do D5, por uma que a pessoa entende. Quando a
 * causa é uma regra do domínio, continua valendo a mensagem da regra.
 */
@RestControllerAdvice
@Order(Ordered.HIGHEST_PRECEDENCE)
public class CorpoInvalidoManipulador {
	static final String MENSAGEM = "Não foi possível entender os dados enviados. Confira os campos preenchidos, como datas e horários, e tente de novo.";

	@ExceptionHandler(HttpMessageNotReadableException.class)
	ResponseEntity<Object> tratar(HttpMessageNotReadableException excecao) {
		for (var causa = excecao.getCause(); causa != null; causa = causa.getCause()) {
			var mensagem = causa.getMessage();
			if (mensagem == null) {
				continue;
			}
			if (causa instanceof IllegalStateException) {
				return corpo(HttpStatus.CONFLICT, mensagem);
			}
			if (causa instanceof NoSuchElementException) {
				return corpo(HttpStatus.NOT_FOUND, mensagem);
			}
			if (causa instanceof IllegalArgumentException || causa instanceof NullPointerException) {
				return corpo(HttpStatus.UNPROCESSABLE_CONTENT, mensagem);
			}
		}
		return corpo(HttpStatus.BAD_REQUEST, MENSAGEM);
	}

	private static ResponseEntity<Object> corpo(HttpStatus status, String mensagem) {
		return ResponseEntity.status(status).body(Map.of("mensagem", mensagem));
	}
}
