package br.com.ajudanois.ajudanois.dominio.sala.chamada;

/**
 * Forma de registro escolhida ao abrir a chamada (RN014), que não muda depois. Cada forma entrega a
 * sua estratégia ({@link IRegistroPresenca}).
 */
public enum FormaRegistro {
	PELO_LINK(new RegistroPeloLink()), MANUAL(new RegistroManual());

	private final IRegistroPresenca estrategia;

	FormaRegistro(IRegistroPresenca estrategia) {
		this.estrategia = estrategia;
	}

	public IRegistroPresenca estrategia() {
		return estrategia;
	}
}
