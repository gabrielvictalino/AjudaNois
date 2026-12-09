package br.com.ajudanois.ajudanois.ui.backend.seguranca;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configurers.AuthorizeHttpRequestsConfigurer;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.password.PasswordEncoder;

import br.com.ajudanois.ajudanois.dominio.Email;
import br.com.ajudanois.ajudanois.dominio.administrativo.usuario.SituacaoUsuario;
import br.com.ajudanois.ajudanois.dominio.administrativo.usuario.UsuarioServico;
import br.com.ajudanois.ajudanois.dominio.administrativo.usuario.spi.ICodificadorSenha;
import br.com.ajudanois.ajudanois.dominio.administrativo.usuario.spi.IUsuarioRepositorio;
import br.com.ajudanois.ajudanois.ui.backend.administrativo.usuario.PrimeiroAcessoControlador;
import br.com.ajudanois.ajudanois.ui.backend.certificacao.certificado.CertificadoControlador;

import dev.sauloaraujo.d5.framework.ui.Backend;
import dev.sauloaraujo.d5.framework.ui.seguranca.SegurancaConfiguracaoAbstrata;

@Configuration
public class SegurancaConfiguracao extends SegurancaConfiguracaoAbstrata {
	@Override
	protected void autorizar(
			AuthorizeHttpRequestsConfigurer<HttpSecurity>.AuthorizationManagerRequestMatcherRegistry autorizacao) {
		// As telas do frontend, entregues pelo próprio backend quando o sistema está no ar.
		autorizacao.requestMatchers(requisicao -> !requisicao.getRequestURI().startsWith("/" + Backend.PREFIXO))
				.permitAll();
		// Primeiro acesso pelo link do convite: a pessoa ainda não tem senha (F09, RN004).
		autorizacao.requestMatchers("/" + Backend.PREFIXO + PrimeiroAcessoControlador.CAMINHO + "/**").permitAll();
		// Verificação pública do certificado pelo código (F08, RN015).
		autorizacao.requestMatchers("/" + Backend.PREFIXO + CertificadoControlador.CAMINHO + "/"
				+ CertificadoControlador.VERIFICACAO).permitAll();
		autorizacao.requestMatchers(BACKEND).authenticated();
	}

	/**
	 * Cada aba do navegador tem o seu login. Por isso, sair não derruba a sessão inteira, que também
	 * guarda os logins das outras abas.
	 */
	@Bean
	Customizer<HttpSecurity> loginPorAba() {
		var repositorio = new LoginPorAbaRepositorio();
		return http -> http.securityContext(contexto -> contexto.securityContextRepository(repositorio))
				.httpBasic(basico -> basico.securityContextRepository(repositorio))
				.logout(logout -> logout.invalidateHttpSession(false));
	}

	/**
	 * Login pelo cadastro de usuários da F09: só entra quem está ativo, ou seja, tem o e-mail
	 * autorizado, não foi removido e já criou a senha no primeiro acesso (RN001 e RN004).
	 */
	@Bean
	UserDetailsService usuarios(IUsuarioRepositorio repositorio) {
		return nome -> {
			Email email;
			try {
				email = new Email(nome);
			} catch (IllegalArgumentException excecao) {
				throw new UsernameNotFoundException(UsuarioServico.SEM_ACESSO, excecao);
			}
			if (!repositorio.existePorIdentificador(email)) {
				throw new UsernameNotFoundException(UsuarioServico.SEM_ACESSO);
			}
			var usuario = repositorio.buscarPorIdentificador(email);
			var senha = repositorio.buscarSenhaCodificada(email);
			if (usuario.getSituacao() != SituacaoUsuario.ATIVO || senha.isEmpty()) {
				throw new UsernameNotFoundException(UsuarioServico.SEM_ACESSO);
			}
			return User.withUsername(email.toString()).password(senha.get())
					.authorities(usuario.getPapel().name()).build();
		};
	}

	@Bean
	ICodificadorSenha codificadorSenhaUsuario(PasswordEncoder codificadorSenha) {
		return codificadorSenha::encode;
	}
}
