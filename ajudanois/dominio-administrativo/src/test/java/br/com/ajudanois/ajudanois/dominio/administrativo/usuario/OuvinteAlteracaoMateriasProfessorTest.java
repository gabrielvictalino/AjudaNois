package br.com.ajudanois.ajudanois.dominio.administrativo.usuario;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doAnswer;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;

import org.junit.jupiter.api.Test;

import br.com.ajudanois.ajudanois.dominio.Autorizacao;
import br.com.ajudanois.ajudanois.dominio.Email;
import br.com.ajudanois.ajudanois.dominio.administrativo.materia.MateriaCodigo;
import br.com.ajudanois.ajudanois.dominio.administrativo.materia.ProfessoresMateriaAlterados;
import br.com.ajudanois.ajudanois.dominio.administrativo.usuario.spi.IUsuarioRepositorio;

class OuvinteAlteracaoMateriasProfessorTest {
	private static final Email HELENA = new Email("helena@ajudanois.edu");
	private static final Email RICARDO = new Email("ricardo@ajudanois.edu");

	@Test
	void registraNoHistoricoDosProfessoresQuandoMateriaAlteraProfessores() {
		Map<Email, Usuario> banco = new HashMap<>();
		banco.put(HELENA, new Usuario(HELENA, Autorizacao.PROFESSOR, SituacaoUsuario.ATIVO, Optional.of("Helena"),
				Optional.empty(), List.of("00008"), Optional.empty(),
				List.of(new AlteracaoUsuario(LocalDateTime.now(), Usuario.PRIMEIRO_ACESSO, HELENA.toString()))));
		banco.put(RICARDO, new Usuario(RICARDO, Autorizacao.PROFESSOR, SituacaoUsuario.ATIVO, Optional.of("Ricardo"),
				Optional.empty(), List.of(), Optional.empty(),
				List.of(new AlteracaoUsuario(LocalDateTime.now(), Usuario.PRIMEIRO_ACESSO, RICARDO.toString()))));

		var repositorio = mock(IUsuarioRepositorio.class);
		when(repositorio.existePorIdentificador(any())).thenAnswer(c -> banco.containsKey(c.getArgument(0)));
		when(repositorio.buscarPorIdentificador(any())).thenAnswer(c -> banco.get(c.getArgument(0)));
		doAnswer(c -> {
			Usuario u = c.getArgument(0);
			banco.put(u.getEmail(), u);
			return null;
		}).when(repositorio).alterar(any());

		new OuvinteAlteracaoMateriasProfessor(repositorio).receber(new ProfessoresMateriaAlterados(
				new MateriaCodigo("00008"), Set.of(RICARDO), Set.of(HELENA), "coord@email.com"));

		assertEquals("Alocado na matéria 00008", banco.get(RICARDO).getHistorico().getLast().descricao());
		assertEquals("coord@email.com", banco.get(RICARDO).getHistorico().getLast().responsavel());
		assertEquals("Retirado da matéria 00008", banco.get(HELENA).getHistorico().getLast().descricao());
	}
}
