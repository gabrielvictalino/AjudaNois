package br.com.ajudanois.ajudanois.dominio.administrativo.materia;

import java.util.Objects;
import java.util.Set;

import br.com.ajudanois.ajudanois.dominio.Email;
import br.com.ajudanois.ajudanois.dominio.evento.IEventoDominio;

/**
 * F10 (RN011) e F09 (RN010): quando os professores de uma matéria são definidos ou alterados pela
 * F10, este evento avisa o cadastro de usuários para registrar no histórico de cada professor.
 */
public record ProfessoresMateriaAlterados(MateriaCodigo codigo, Set<Email> adicionados, Set<Email> removidos,
		String responsavel) implements IEventoDominio {
	public ProfessoresMateriaAlterados {
		Objects.requireNonNull(codigo);
		adicionados = Set.copyOf(Objects.requireNonNull(adicionados));
		removidos = Set.copyOf(Objects.requireNonNull(removidos));
		Objects.requireNonNull(responsavel);
	}
}
