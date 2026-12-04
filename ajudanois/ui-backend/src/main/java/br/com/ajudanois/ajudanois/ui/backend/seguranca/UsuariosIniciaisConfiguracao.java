package br.com.ajudanois.ajudanois.ui.backend.seguranca;

import org.springframework.boot.ApplicationRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import br.com.ajudanois.ajudanois.dominio.administrativo.usuario.UsuarioServico;

/**
 * F09, RN008: ao criar o site, o coordenador inicial (coord@email.com, senha "senha") é cadastrado
 * já ativo. As outras pessoas entram pelos convites que ele mandar.
 */
@Configuration
public class UsuariosIniciaisConfiguracao {
	@Bean
	ApplicationRunner cadastrarCoordenadorInicial(UsuarioServico usuarios) {
		return argumentos -> usuarios.cadastrarCoordenadorInicial();
	}
}
