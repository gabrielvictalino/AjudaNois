package br.com.ajudanois.ajudanois.dominio.comunicacao.conversa;

/** Os três canais da F07. */
public enum TipoConversa {
	/** Entre exatamente duas pessoas que participam de uma mesma sala (RN002). */
	INDIVIDUAL,
	/** Comentários de uma postagem do mural (RN003). */
	COMENTARIOS,
	/** Chat geral da sala, com todos os participantes ativos (RN004). */
	CHAT_DA_SALA
}
