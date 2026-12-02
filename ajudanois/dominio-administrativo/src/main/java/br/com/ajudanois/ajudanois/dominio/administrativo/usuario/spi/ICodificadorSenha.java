package br.com.ajudanois.ajudanois.dominio.administrativo.usuario.spi;

/** Codifica a senha criada no primeiro acesso antes de guardá-la (a senha nunca é guardada pura). */
@FunctionalInterface
public interface ICodificadorSenha {
	String codificar(String senha);
}
