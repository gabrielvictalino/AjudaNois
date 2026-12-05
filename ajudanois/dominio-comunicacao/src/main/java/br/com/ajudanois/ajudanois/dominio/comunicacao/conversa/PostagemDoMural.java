package br.com.ajudanois.ajudanois.dominio.comunicacao.conversa;

import java.util.Objects;
import java.util.Set;

import br.com.ajudanois.ajudanois.dominio.Email;
import br.com.ajudanois.ajudanois.dominio.administrativo.sala.SalaIdentificador;

/**
 * O que os comentários (RN003) precisam saber de uma postagem do mural (F06): a sala dela e, num
 * comunicado para alunos específicos (F06, RN006), quem são esses alunos. Sem destinatários, a
 * postagem é para a sala toda.
 */
public record PostagemDoMural(SalaIdentificador sala, Set<Email> destinatarios) {
	public PostagemDoMural {
		Objects.requireNonNull(sala);
		destinatarios = Set.copyOf(destinatarios);
	}

	/** Se o aluno da sala vê a postagem; a equipe da sala vê todas. */
	public boolean visivelPara(Email aluno) {
		return destinatarios.isEmpty() || destinatarios.contains(Objects.requireNonNull(aluno));
	}
}
