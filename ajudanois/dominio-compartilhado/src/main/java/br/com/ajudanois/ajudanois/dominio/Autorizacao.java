package br.com.ajudanois.ajudanois.dominio;

/**
 * Papéis globais de acesso (F09). Ser monitor não é um papel: um aluno é monitor apenas das salas em
 * que foi alocado por um processo seletivo (F02).
 */
public enum Autorizacao {
	COORDENADOR, PROFESSOR, ALUNO
}
