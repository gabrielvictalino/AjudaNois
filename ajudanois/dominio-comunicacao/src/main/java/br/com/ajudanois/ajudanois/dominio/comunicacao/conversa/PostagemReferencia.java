package br.com.ajudanois.ajudanois.dominio.comunicacao.conversa;

import org.apache.commons.lang3.Validate;

import dev.sauloaraujo.d5.framework.dominio.impl.ObjetoValorStringAbstrato;

/**
 * Referência do cartão do mural cujos comentários a conversa guarda (RN003). Comunicados, materiais,
 * aulas e os demais tipos da F06 usam o próprio identificador da postagem; a atividade (F05), a
 * chamada (F11) e a avaliação postada (F13), que têm identificadores próprios, levam um prefixo.
 */
public final class PostagemReferencia extends ObjetoValorStringAbstrato {
	public static final int TAMANHO = 40;
	public static final String PREFIXO_ATIVIDADE = "atividade-";
	public static final String PREFIXO_CHAMADA = "chamada-";
	public static final String PREFIXO_AVALIACAO = "avaliacao-";

	public PostagemReferencia(String valor) {
		super(Validate.notBlank(valor, "Identificador da postagem em branco").strip());
		Validate.isTrue(toString().length() <= TAMANHO, "Identificador da postagem longo demais");
	}
}
