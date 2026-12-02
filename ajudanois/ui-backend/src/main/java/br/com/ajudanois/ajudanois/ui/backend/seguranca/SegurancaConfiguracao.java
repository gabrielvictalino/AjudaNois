package br.com.ajudanois.ajudanois.ui.backend.seguranca;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configurers.AuthorizeHttpRequestsConfigurer;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.provisioning.InMemoryUserDetailsManager;

import br.com.ajudanois.ajudanois.dominio.Autorizacao;

import dev.sauloaraujo.d5.framework.ui.seguranca.SegurancaConfiguracaoAbstrata;

@Configuration
public class SegurancaConfiguracao extends SegurancaConfiguracaoAbstrata {
	@Override
	protected void autorizar(
			AuthorizeHttpRequestsConfigurer<HttpSecurity>.AuthorizationManagerRequestMatcherRegistry autorizacao) {
		autorizacao.requestMatchers(BACKEND).authenticated();
	}

	/** Senha de todos os usuários de teste, até a F09 trazer o cadastro de usuários no banco. */
	static final String SENHA_TESTE = "ajudanois";

	/**
	 * Usuários de teste usados até a F09 (Gerenciamento de usuários) substituir este cadastro em
	 * memória pelo cadastro no banco de dados. Os e-mails seguem os dados fictícios do protótipo.
	 */
	@Bean
	UserDetailsService usuarios(PasswordEncoder codificadorSenha) {
		var senha = codificadorSenha.encode(SENHA_TESTE);
		return new InMemoryUserDetailsManager(
				usuario("coordenacao@ajudanois.edu", senha, Autorizacao.COORDENADOR),
				usuario("helena@ajudanois.edu", senha, Autorizacao.PROFESSOR),
				usuario("ricardo@ajudanois.edu", senha, Autorizacao.PROFESSOR),
				usuario("lucas@aluno.edu", senha, Autorizacao.ALUNO),
				usuario("ana@aluno.edu", senha, Autorizacao.ALUNO),
				usuario("bruno@aluno.edu", senha, Autorizacao.ALUNO));
	}

	private static UserDetails usuario(String email, String senha, Autorizacao autorizacao) {
		return User.withUsername(email).password(senha).authorities(autorizacao.name()).build();
	}
}
