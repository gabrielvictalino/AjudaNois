package br.com.ajudanois.ajudanois.ui.backend.administrativo.sala;

import java.util.List;
import java.util.Optional;
import java.util.Set;

import org.springframework.boot.ApplicationRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import br.com.ajudanois.ajudanois.aplicacao.administrativo.sala.spi.ISalaAplicacaoRepositorio;
import br.com.ajudanois.ajudanois.dominio.Email;
import br.com.ajudanois.ajudanois.dominio.administrativo.materia.Materia;
import br.com.ajudanois.ajudanois.dominio.administrativo.materia.MateriaCodigo;
import br.com.ajudanois.ajudanois.dominio.administrativo.materia.spi.IMateriaRepositorio;
import br.com.ajudanois.ajudanois.dominio.administrativo.sala.CodigoConvite;
import br.com.ajudanois.ajudanois.dominio.administrativo.sala.Sala;
import br.com.ajudanois.ajudanois.dominio.administrativo.sala.SalaServico;
import br.com.ajudanois.ajudanois.dominio.administrativo.sala.spi.ISalaRepositorio;

/**
 * Ao iniciar: apaga de vez as salas excluídas há mais de 30 dias (RN012) e, se ainda não há sala
 * nenhuma, cadastra a sala de exemplo "Algoritmos · Turma A" (e a matéria 00008, se faltar), para as
 * próximas funcionalidades terem dados de teste.
 */
@Configuration
public class SalaConfiguracao {
	private static final String MATERIA_CODIGO = "00008";
	private static final String MATERIA_NOME = "Algoritmos e estrutura de dados";
	private static final Email PROFESSORA = new Email("helena@ajudanois.edu");
	private static final List<String> ALUNOS = List.of("lucas@aluno.edu", "ana@aluno.edu", "bruno@aluno.edu");

	@Bean
	ApplicationRunner carregarSalas(SalaServico servico, ISalaRepositorio repositorio,
			ISalaAplicacaoRepositorio aplicacaoRepositorio, IMateriaRepositorio materiaRepositorio) {
		return argumentos -> {
			servico.apagarExcluidasVencidas();
			if (repositorio.contar() > 0) {
				return;
			}

			var codigo = new MateriaCodigo(MATERIA_CODIGO);
			if (!materiaRepositorio.existePorCodigo(codigo, Optional.empty())) {
				materiaRepositorio.incluir(new Materia(Optional.empty(), codigo, MATERIA_NOME, Optional.empty(),
						Set.of(PROFESSORA), Optional.of(false)));
			}
			// Se a matéria 00008 existir mas estiver arquivada, a sala de exemplo não é criada.
			var ativa = aplicacaoRepositorio.materiasAtivas().stream()
					.filter(materia -> materia.getCodigo().equals(codigo)).findFirst();
			if (ativa.isEmpty()) {
				return;
			}
			var materia = ativa.get().getIdentificador().orElseThrow();

			var alunos = ALUNOS.stream().map(Email::new).collect(java.util.stream.Collectors.toSet());
			var codigoConvite = CodigoConvite.gerar();
			while (repositorio.existeCodigo(codigoConvite)) {
				codigoConvite = CodigoConvite.gerar();
			}
			repositorio.incluir(new Sala(Optional.empty(), "Algoritmos · Turma A", materia,
					Optional.of("Monitoria às terças e quintas"), Set.of(PROFESSORA), Set.of(), alunos, 2,
					codigoConvite, Set.of(), PROFESSORA, false, Optional.empty(), List.of()));
		};
	}
}
