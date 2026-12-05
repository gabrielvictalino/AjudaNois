package br.com.ajudanois.ajudanois.ui.backend.frontend;

import java.io.IOException;

import org.jspecify.annotations.Nullable;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.io.Resource;
import org.springframework.web.servlet.config.annotation.ResourceHandlerRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;
import org.springframework.web.servlet.resource.PathResourceResolver;

import dev.sauloaraujo.d5.framework.ui.Backend;

/**
 * No ar, o backend também entrega o frontend já compilado, que o Dockerfile copia para
 * {@code static/}. Um caminho que não é arquivo (como {@code /certificados}) recebe o
 * {@code index.html}, e o React decide a tela. No computador nada muda: sem a pasta, o frontend
 * continua no Vite, na porta 4200.
 */
@Configuration
public class FrontendConfiguracao implements WebMvcConfigurer {
	private static final String INICIO = "index.html";

	@Override
	public void addResourceHandlers(ResourceHandlerRegistry registro) {
		registro.addResourceHandler("/**").addResourceLocations("classpath:/static/").resourceChain(true)
				.addResolver(new PathResourceResolver() {
					@Override
					protected @Nullable Resource getResource(String caminho, Resource local) throws IOException {
						if (caminho.startsWith(Backend.PREFIXO)) {
							return null;
						}
						var recurso = local.createRelative(caminho);
						if (recurso.exists() && recurso.isReadable()) {
							return recurso;
						}
						var inicio = local.createRelative(INICIO);
						return inicio.exists() ? inicio : null;
					}
				});
	}
}
