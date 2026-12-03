package br.com.ajudanois.ajudanois.ui.backend.seguranca;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import org.springframework.boot.ApplicationRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.password.PasswordEncoder;

import br.com.ajudanois.ajudanois.dominio.Autorizacao;
import br.com.ajudanois.ajudanois.dominio.Email;
import br.com.ajudanois.ajudanois.dominio.administrativo.usuario.AlteracaoUsuario;
import br.com.ajudanois.ajudanois.dominio.administrativo.usuario.Convite;
import br.com.ajudanois.ajudanois.dominio.administrativo.usuario.SituacaoUsuario;
import br.com.ajudanois.ajudanois.dominio.administrativo.usuario.Usuario;
import br.com.ajudanois.ajudanois.dominio.administrativo.usuario.spi.IUsuarioRepositorio;
import br.com.ajudanois.ajudanois.dominio.comunicacao.notificacao.AceiteNotificacaoServico;

/**
 * Usuários cadastrados ao iniciar a aplicação (F09): os seis usuários de teste do guia, já ativos e
 * com a senha {@value #SENHA_TESTE}, e o primeiro coordenador (RN008), com o convite pendente.
 */
@Configuration
public class UsuariosIniciaisConfiguracao {
	static final String SENHA_TESTE = "ajudanois";

	private static final String SISTEMA = "sistema";
	private static final String PRIMEIRO_COORDENADOR = "primeiro.coordenador@ajudanois.edu";

	private record UsuarioTeste(String email, Autorizacao papel, String nome, Optional<String> matricula) {
	}

	private static final List<UsuarioTeste> USUARIOS_TESTE = List.of(
			new UsuarioTeste("coordenacao@ajudanois.edu", Autorizacao.COORDENADOR, "Coordenação", Optional.empty()),
			new UsuarioTeste("helena@ajudanois.edu", Autorizacao.PROFESSOR, "Helena Martins", Optional.empty()),
			new UsuarioTeste("ricardo@ajudanois.edu", Autorizacao.PROFESSOR, "Ricardo Alves", Optional.empty()),
			new UsuarioTeste("lucas@aluno.edu", Autorizacao.ALUNO, "Lucas Lima", Optional.of("2024100010")),
			new UsuarioTeste("ana@aluno.edu", Autorizacao.ALUNO, "Ana Souza", Optional.of("2024100011")),
			new UsuarioTeste("bruno@aluno.edu", Autorizacao.ALUNO, "Bruno Costa", Optional.of("2024100012")));

	@Bean
	ApplicationRunner carregarUsuariosIniciais(IUsuarioRepositorio repositorio, PasswordEncoder codificadorSenha,
			AceiteNotificacaoServico aceites) {
		return argumentos -> {
			var senha = codificadorSenha.encode(SENHA_TESTE);
			for (var teste : USUARIOS_TESTE) {
				var email = new Email(teste.email());
				// Os usuários de teste já entram ativos, como se tivessem feito o primeiro acesso com
				// o aceite de e-mails (EX01, R001); aceitar de novo não muda nada (R002).
				aceites.aceitar(email);
				if (!repositorio.existePorIdentificador(email)) {
					var alteracao = new AlteracaoUsuario(LocalDateTime.now(), "Usuário de teste cadastrado ao iniciar",
							SISTEMA);
					repositorio.incluir(new Usuario(email, teste.papel(), SituacaoUsuario.ATIVO,
							Optional.of(teste.nome()), teste.matricula(), List.of(), Optional.empty(),
							List.of(alteracao)));
					repositorio.definirSenha(email, senha);
				}
			}

			var primeiro = new Email(PRIMEIRO_COORDENADOR);
			if (!repositorio.existePorIdentificador(primeiro)) {
				var alteracao = new AlteracaoUsuario(LocalDateTime.now(), "Primeiro coordenador cadastrado ao criar o site",
						SISTEMA);
				repositorio.incluir(Usuario.autorizar(primeiro, Autorizacao.COORDENADOR, List.of(),
						Convite.novo(UUID.randomUUID().toString(), LocalDate.now()), alteracao));
			}
		};
	}
}
