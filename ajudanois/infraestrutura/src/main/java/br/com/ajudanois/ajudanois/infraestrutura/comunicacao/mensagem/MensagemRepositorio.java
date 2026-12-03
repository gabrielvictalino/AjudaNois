package br.com.ajudanois.ajudanois.infraestrutura.comunicacao.mensagem;

import java.util.List;
import java.util.Objects;
import java.util.Optional;

import br.com.ajudanois.ajudanois.dominio.Email;
import br.com.ajudanois.ajudanois.dominio.comunicacao.conversa.ConversaIdentificador;
import br.com.ajudanois.ajudanois.dominio.comunicacao.mensagem.AnexoMensagem;
import br.com.ajudanois.ajudanois.dominio.comunicacao.mensagem.LeituraMensagem;
import br.com.ajudanois.ajudanois.dominio.comunicacao.mensagem.Mensagem;
import br.com.ajudanois.ajudanois.dominio.comunicacao.mensagem.MensagemIdentificador;
import br.com.ajudanois.ajudanois.dominio.comunicacao.mensagem.MensagemServico;
import br.com.ajudanois.ajudanois.dominio.comunicacao.mensagem.SituacaoMensagem;
import br.com.ajudanois.ajudanois.dominio.comunicacao.mensagem.spi.IMensagemRepositorio;
import br.com.ajudanois.ajudanois.infraestrutura.comunicacao.conversa.IConversaRepositorioJpa;
import dev.sauloaraujo.d5.framework.dominio.AgregadoInexistenteExcecao;
import dev.sauloaraujo.d5.framework.infraestrutura.AgregadoRepositorioAbstrato;

public class MensagemRepositorio extends AgregadoRepositorioAbstrato<MensagemIdentificador, Mensagem, Long, MensagemJpa>
		implements IMensagemRepositorio {
	private final IMensagemRepositorioJpa repositorioJpa;
	private final IConversaRepositorioJpa conversaRepositorioJpa;

	public MensagemRepositorio(IMensagemRepositorioJpa repositorioJpa, IConversaRepositorioJpa conversaRepositorioJpa) {
		super(repositorioJpa, MensagemServico.IDENTIFICADOR_INEXISTENTE_MODELO);
		this.repositorioJpa = Objects.requireNonNull(repositorioJpa);
		this.conversaRepositorioJpa = Objects.requireNonNull(conversaRepositorioJpa);
	}

	private static Optional<Long> converter(String identificador) {
		try {
			return Optional.of(Long.valueOf(identificador));
		} catch (NumberFormatException excecao) {
			return Optional.empty();
		}
	}

	private static Long conversa(ConversaIdentificador conversa) {
		return converter(conversa.toString()).orElseThrow(() -> new AgregadoInexistenteExcecao(
				MensagemServico.CONVERSA_INEXISTENTE_MODELO.formatted(conversa)));
	}

	@Override
	protected MensagemJpa paraJpa(Mensagem agregado) {
		Objects.requireNonNull(agregado);
		var identificador = agregado.getIdentificador().map(this::paraIdentificadorJpa).orElse(null);
		var anexo = agregado.getAnexo();
		var leituras = agregado.getLeituras().stream()
				.map(leitura -> new LeituraMensagemJpa(leitura.leitor().toString(), leitura.lidaEm())).toList();
		return new MensagemJpa(identificador, conversaRepositorioJpa.getReferenceById(conversa(agregado.getConversa())),
				agregado.getAutor().toString(), agregado.getTexto().orElse(null),
				anexo.map(AnexoMensagem::getNome).orElse(null), anexo.map(AnexoMensagem::getTipoConteudo).orElse(null),
				anexo.map(arquivo -> (int) arquivo.getTamanhoEmBytes()).orElse(null),
				anexo.map(AnexoMensagem::conteudo).orElse(null),
				agregado.getRespostaA().map(resposta -> repositorioJpa.getReferenceById(paraIdentificadorJpa(resposta)))
						.orElse(null),
				agregado.getEnviadaEm(), agregado.getEditadaEm().orElse(null), agregado.getSituacao(), leituras);
	}

	@Override
	protected Mensagem paraAgregado(MensagemJpa jpa) {
		Objects.requireNonNull(jpa);
		var identificador = new MensagemIdentificador(Objects.requireNonNull(jpa.getIdentificador()).toString());
		var conteudo = jpa.getAnexoConteudo();
		Optional<AnexoMensagem> anexo = jpa.getAnexoNome() == null || conteudo == null ? Optional.empty()
				: Optional.of(new AnexoMensagem(jpa.getAnexoNome(), Objects.requireNonNull(jpa.getAnexoTipo()), conteudo));
		var resposta = Optional.ofNullable(jpa.getRespostaA())
				.map(original -> new MensagemIdentificador(Objects.requireNonNull(original.getIdentificador()).toString()));
		var leituras = jpa.getLeituras().stream()
				.map(leitura -> new LeituraMensagem(new Email(leitura.getLeitor()), leitura.getLidaEm())).toList();
		return new Mensagem(Optional.of(identificador),
				new ConversaIdentificador(Objects.requireNonNull(jpa.getConversa().getIdentificador()).toString()),
				new Email(jpa.getAutor()), Optional.ofNullable(jpa.getTexto()), anexo, resposta, jpa.getEnviadaEm(),
				Optional.ofNullable(jpa.getEditadaEm()), jpa.getSituacao(), leituras);
	}

	@Override
	protected Long paraIdentificadorJpa(MensagemIdentificador identificador) {
		Objects.requireNonNull(identificador);
		return converter(identificador.toString()).orElseThrow(() -> new AgregadoInexistenteExcecao(
				MensagemServico.IDENTIFICADOR_INEXISTENTE_MODELO.formatted(identificador)));
	}

	@Override
	public boolean existePorIdentificador(MensagemIdentificador identificador) {
		Objects.requireNonNull(identificador);
		return converter(identificador.toString()).map(repositorioJpa::existsById).orElse(false);
	}

	@Override
	public List<MensagemIdentificador> naoLidas(ConversaIdentificador conversa, Email leitor) {
		Objects.requireNonNull(conversa);
		Objects.requireNonNull(leitor);
		return repositorioJpa.naoLidas(conversa(conversa), leitor.toString(), SituacaoMensagem.VISIVEL).stream()
				.map(identificador -> new MensagemIdentificador(identificador.toString())).toList();
	}
}
