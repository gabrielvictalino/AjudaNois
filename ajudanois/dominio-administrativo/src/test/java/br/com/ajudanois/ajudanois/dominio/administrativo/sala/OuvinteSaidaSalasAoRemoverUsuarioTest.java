package br.com.ajudanois.ajudanois.dominio.administrativo.sala;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.List;
import java.util.Optional;
import java.util.Set;

import org.junit.jupiter.api.Test;

import br.com.ajudanois.ajudanois.dominio.Autorizacao;
import br.com.ajudanois.ajudanois.dominio.Email;
import br.com.ajudanois.ajudanois.dominio.administrativo.materia.MateriaIdentificador;
import br.com.ajudanois.ajudanois.dominio.administrativo.sala.spi.ISalaRepositorio;
import br.com.ajudanois.ajudanois.dominio.administrativo.usuario.UsuarioRemovido;

class OuvinteSaidaSalasAoRemoverUsuarioTest {
	private static final Email HELENA = new Email("helena@ajudanois.edu");
	private static final Email RICARDO = new Email("ricardo@ajudanois.edu");
	private static final Email LUCAS = new Email("lucas@aluno.edu");
	private static final Email ANA = new Email("ana@aluno.edu");

	@Test
	void retiraAlunoEMonitorDasSalasQuandoUsuarioERemovido() {
		var sala = new Sala(Optional.of(new SalaIdentificador("1")), "Algoritmos · Turma A",
				new MateriaIdentificador("1"), Optional.empty(), Set.of(HELENA), Set.of(LUCAS), Set.of(LUCAS, ANA), 2,
				CodigoConvite.gerar(), Set.of(), HELENA, false, Optional.empty(), List.of());
		var repositorio = mock(ISalaRepositorio.class);
		when(repositorio.participadasPor(LUCAS)).thenReturn(List.of(sala));

		var atualizada = new Sala[1];
		org.mockito.Mockito.doAnswer(chamada -> {
			atualizada[0] = chamada.getArgument(0);
			return null;
		}).when(repositorio).alterar(any());

		new OuvinteSaidaSalasAoRemoverUsuario(repositorio).receber(new UsuarioRemovido(LUCAS, Autorizacao.ALUNO));

		assertFalse(atualizada[0].participa(LUCAS));
		assertTrue(atualizada[0].ehAluno(ANA));
		assertEquals(Set.of(HELENA), atualizada[0].getProfessores());
	}

	@Test
	void retiraProfessorCoTitularMasPreservaUltimoProfessorEmSalaArquivada() {
		var salaComDois = new Sala(Optional.of(new SalaIdentificador("1")), "Turma A",
				new MateriaIdentificador("1"), Optional.empty(), Set.of(HELENA, RICARDO), Set.of(), Set.of(), 1,
				CodigoConvite.gerar(), Set.of(), HELENA, true, Optional.empty(), List.of());
		var salaSoHelena = new Sala(Optional.of(new SalaIdentificador("2")), "Turma B",
				new MateriaIdentificador("1"), Optional.empty(), Set.of(HELENA), Set.of(), Set.of(), 1,
				CodigoConvite.gerar(), Set.of(), HELENA, true, Optional.empty(), List.of());
		var repositorio = mock(ISalaRepositorio.class);
		when(repositorio.participadasPor(HELENA)).thenReturn(List.of(salaComDois, salaSoHelena));

		new OuvinteSaidaSalasAoRemoverUsuario(repositorio).receber(new UsuarioRemovido(HELENA, Autorizacao.PROFESSOR));

		verify(repositorio).alterar(org.mockito.ArgumentMatchers.argThat(
				sala -> sala.getIdentificador().orElseThrow().toString().equals("1")
						&& sala.getProfessores().equals(Set.of(RICARDO))));
		verify(repositorio, never()).alterar(salaSoHelena);
	}
}
