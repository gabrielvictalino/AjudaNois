package br.com.ajudanois.ajudanois.dominio.sala.chamada;

/**
 * Forma de registro escolhida ao abrir a chamada (RN014), que não muda depois. Só a chamada pelo
 * link tem link de presença, e só nela o próprio aluno marca a presença.
 */
public enum FormaRegistro {
	PELO_LINK, MANUAL;

	public boolean temLink() {
		return this == PELO_LINK;
	}
}
