package br.com.ajudanois.ajudanois.aplicacao.comunicacao.mensagem;

import java.util.Objects;

import org.apache.commons.lang3.Validate;

import br.com.ajudanois.ajudanois.aplicacao.comunicacao.mensagem.spi.IMensagemAplicacaoRepositorio;
import br.com.ajudanois.ajudanois.dominio.comunicacao.conversa.ConversaServico;
import br.com.ajudanois.ajudanois.dominio.comunicacao.mensagem.Mensagem;
import br.com.ajudanois.ajudanois.dominio.comunicacao.mensagem.MensagemAutorizacoes;
import br.com.ajudanois.ajudanois.dominio.comunicacao.mensagem.MensagemIdentificador;
import br.com.ajudanois.ajudanois.dominio.comunicacao.mensagem.MensagemServico;
import dev.sauloaraujo.d5.framework.aplicacao.IConsultaResultado;
import dev.sauloaraujo.d5.framework.aplicacao.impl.AgregadoAplicacaoServicoAbstrato;

/** Pesquisa das mensagens de uma conversa, só para quem pode lê-la. */
public final class MensagemAplicacaoServico extends AgregadoAplicacaoServicoAbstrato<MensagemIdentificador, Mensagem,
		MensagemAutorizacoes, MensagemProjecao, MensagemConsulta> {
	public static final String SEM_CONVERSA = "Informe a conversa das mensagens";

	private final ConversaServico conversaServico;

	public MensagemAplicacaoServico(IMensagemAplicacaoRepositorio repositorio, MensagemServico servico,
			ConversaServico conversaServico) {
		super(repositorio, servico);
		this.conversaServico = Objects.requireNonNull(conversaServico);
	}

	@Override
	public IConsultaResultado<MensagemProjecao> pesquisar(MensagemConsulta consulta) {
		Objects.requireNonNull(consulta);
		Validate.isTrue(consulta.getConversa().isPresent(), SEM_CONVERSA);
		conversaServico.buscar(consulta.getConversa().get());
		return super.pesquisar(consulta);
	}
}
