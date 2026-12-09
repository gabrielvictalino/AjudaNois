package br.com.ajudanois.ajudanois.ui.backend.seguranca;

import java.io.Serializable;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.regex.Pattern;

import org.jspecify.annotations.Nullable;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.DeferredSecurityContext;
import org.springframework.security.core.context.SecurityContext;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.web.context.HttpRequestResponseHolder;
import org.springframework.security.web.context.SecurityContextRepository;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

/**
 * Guarda um login para cada aba do navegador. O cookie da sessão é o mesmo em todas as abas; por
 * isso, dentro da sessão, cada aba tem o seu usuário, e entrar com outra conta em uma aba não muda
 * as demais. O código da aba não dá acesso a nada sem o cookie da sessão.
 */
class LoginPorAbaRepositorio implements SecurityContextRepository {
	static final String CABECALHO_ABA = "X-Aba";
	/** Enviado pela aba recém-aberta, que começa com o último login feito no navegador. */
	static final String CABECALHO_ABA_NOVA = "X-Aba-Nova";
	/** Usado nos links de arquivo, em que o navegador não envia cabeçalhos próprios. */
	static final String PARAMETRO_ABA = "aba";

	private static final String ATRIBUTO = LoginPorAbaRepositorio.class.getName();
	private static final Pattern FORMATO_ABA = Pattern.compile("[A-Za-z0-9-]{1,64}");

	@Override
	public DeferredSecurityContext loadDeferredContext(HttpServletRequest requisicao) {
		return new DeferredSecurityContext() {
			private @Nullable SecurityContext contexto;
			private boolean vazio;

			@Override
			public SecurityContext get() {
				if (contexto == null) {
					var guardado = buscar(requisicao);
					vazio = guardado == null;
					// Sempre um contexto novo: o Spring o esvazia ao sair, e as abas não podem dividi-lo.
					contexto = SecurityContextHolder.createEmptyContext();
					contexto.setAuthentication(guardado);
				}
				return contexto;
			}

			@Override
			public boolean isGenerated() {
				get();
				return vazio;
			}
		};
	}

	@Override
	@Deprecated
	public SecurityContext loadContext(HttpRequestResponseHolder requisicaoResposta) {
		return loadDeferredContext(requisicaoResposta.getRequest()).get();
	}

	/** Um contexto sem autenticação encerra o login da aba. */
	@Override
	public void saveContext(SecurityContext contexto, HttpServletRequest requisicao, HttpServletResponse resposta) {
		var autenticacao = contexto.getAuthentication();
		var sessao = requisicao.getSession(autenticacao != null);
		if (sessao == null) {
			return;
		}
		var logins = (Logins) sessao.getAttribute(ATRIBUTO);
		if (autenticacao != null) {
			if (logins == null) {
				logins = new Logins();
			}
			logins.entrar(aba(requisicao), autenticacao);
			sessao.setAttribute(ATRIBUTO, logins);
		} else if (logins != null) {
			logins.sair(aba(requisicao));
		}
	}

	@Override
	public boolean containsContext(HttpServletRequest requisicao) {
		return buscar(requisicao) != null;
	}

	private static @Nullable Authentication buscar(HttpServletRequest requisicao) {
		var sessao = requisicao.getSession(false);
		var logins = sessao == null ? null : (Logins) sessao.getAttribute(ATRIBUTO);
		return logins == null ? null
				: logins.buscar(aba(requisicao), requisicao.getHeader(CABECALHO_ABA_NOVA) != null);
	}

	private static @Nullable String aba(HttpServletRequest requisicao) {
		var aba = requisicao.getHeader(CABECALHO_ABA);
		if (aba == null && "GET".equals(requisicao.getMethod())) {
			aba = requisicao.getParameter(PARAMETRO_ABA);
		}
		return aba != null && FORMATO_ABA.matcher(aba).matches() ? aba : null;
	}

	/** Os logins de um navegador: o de cada aba e o último, usado por quem não informa a aba. */
	private static class Logins implements Serializable {
		private static final long serialVersionUID = 1L;
		private static final int MAXIMO_ABAS = 100;

		/** Da aba usada há mais tempo para a mais recente, que é a última a ser esquecida. */
		private final Map<String, Authentication> porAba = new LinkedHashMap<>(16, 0.75f, true);
		private @Nullable Authentication ultimo;

		synchronized @Nullable Authentication buscar(@Nullable String aba, boolean nova) {
			if (aba == null) {
				return ultimo;
			}
			var autenticacao = porAba.get(aba);
			if (autenticacao == null && nova && ultimo != null) {
				autenticacao = ultimo;
				guardar(aba, autenticacao);
			}
			return autenticacao;
		}

		synchronized void entrar(@Nullable String aba, Authentication autenticacao) {
			ultimo = autenticacao;
			if (aba != null) {
				guardar(aba, autenticacao);
			}
		}

		/**
		 * Sai só da aba: quem abre outra aba e sai nela para trocar de conta continua na primeira. Uma
		 * aba nova também deixa de começar com a conta que saiu.
		 */
		synchronized void sair(@Nullable String aba) {
			var autenticacao = aba == null ? ultimo : porAba.remove(aba);
			if (autenticacao != null && ultimo != null && ultimo.getName().equals(autenticacao.getName())) {
				ultimo = null;
			}
		}

		private void guardar(String aba, Authentication autenticacao) {
			porAba.put(aba, autenticacao);
			if (porAba.size() > MAXIMO_ABAS) {
				porAba.remove(porAba.keySet().iterator().next());
			}
		}
	}
}
