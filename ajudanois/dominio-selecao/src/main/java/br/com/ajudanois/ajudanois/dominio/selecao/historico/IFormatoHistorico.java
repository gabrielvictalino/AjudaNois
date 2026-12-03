package br.com.ajudanois.ajudanois.dominio.selecao.historico;

/**
 * Padrão de projeto Strategy: cada formato de PDF do histórico emitido pela instituição é uma
 * estratégia de extração. O {@link HistoricoAcademicoServico} pergunta a cada estratégia se ela
 * reconhece o texto do PDF e usa a primeira que reconhecer, sem {@code if} por formato espalhado no
 * serviço. Um formato novo é só uma implementação nova desta interface.
 */
public interface IFormatoHistorico {
	/** Nome do formato, guardado com o envio. */
	String getNome();

	/** RN002: se o texto tem o cabeçalho e a seção de disciplinas deste formato. */
	boolean reconhece(String texto);

	/**
	 * Extrai a matrícula e todas as disciplinas do texto, com a situação de cada uma; quem filtra as
	 * aprovadas é o {@link HistoricoExtraido} (RN004).
	 *
	 * @throws IllegalArgumentException se o texto não tiver a matrícula ou nenhuma disciplina legível.
	 */
	HistoricoExtraido extrair(String texto);
}
