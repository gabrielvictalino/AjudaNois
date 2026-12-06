package br.com.ajudanois.ajudanois.infraestrutura.administrativo;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import br.com.ajudanois.ajudanois.dominio.administrativo.sala.OuvinteSaidaSalasAoRemoverUsuario;
import br.com.ajudanois.ajudanois.dominio.administrativo.sala.spi.ISalaRepositorio;
import br.com.ajudanois.ajudanois.dominio.administrativo.usuario.OuvinteAlteracaoMateriasProfessor;
import br.com.ajudanois.ajudanois.dominio.administrativo.usuario.spi.IUsuarioRepositorio;

/** Registra os ouvintes de eventos do subdomínio administrativo (padrão Observer). */
@Configuration
public class AdministrativoEventosConfiguracao {
	@Bean
	OuvinteSaidaSalasAoRemoverUsuario ouvinteSaidaSalasAoRemoverUsuario(ISalaRepositorio salas) {
		return new OuvinteSaidaSalasAoRemoverUsuario(salas);
	}

	@Bean
	OuvinteAlteracaoMateriasProfessor ouvinteAlteracaoMateriasProfessor(IUsuarioRepositorio usuarios) {
		return new OuvinteAlteracaoMateriasProfessor(usuarios);
	}
}
