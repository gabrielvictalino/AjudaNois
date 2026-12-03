package br.com.ajudanois.ajudanois.dominio.comunicacao.conversa;

import org.apache.commons.lang3.Validate;

import dev.sauloaraujo.d5.framework.dominio.impl.ObjetoValorStringAbstrato;

/**
 * Identificador da postagem (F06) cujos comentários a conversa guarda (RN003). Provisório: a F06
 * ainda não está pronta, então a conversa guarda só o identificador. Quando ela chegar, este objeto
 * de valor dá lugar ao identificador da postagem do subdomínio sala.
 */
public final class PostagemReferencia extends ObjetoValorStringAbstrato {
	public static final int TAMANHO = 40;

	public PostagemReferencia(String valor) {
		super(Validate.notBlank(valor, "Identificador da postagem em branco").strip());
		Validate.isTrue(toString().length() <= TAMANHO, "Identificador da postagem longo demais");
	}
}
