package br.com.ajudanois.ajudanois.dominio.sala.tipopostagem;

/**
 * Tipos de postagem do sistema (RN005), que já vêm cadastrados e têm comportamento próprio nas
 * outras funcionalidades. O coordenador pode trocar o nome exibido e a cor, mas não pode desativá-los
 * nem excluí-los.
 */
public enum TipoPostagemSistema {
	AULA("Aula", "#D32F2F", "Encontro ao vivo da monitoria"),
	ATIVIDADE("Atividade", "#1E6FD9", "Exercícios com prazo de entrega"),
	COMUNICADO("Comunicado", "#E0A800", "Avisos para a turma"),
	MATERIAL_DIDATICO("Material didático", "#2E9D5B", "Arquivos e links de estudo"),
	CHAMADA("Chamada", "#0F8A8A", "Lista de presença da monitoria"),
	AVALIACAO("Avaliação", "#D4537E", "Avaliação do monitor postada pelo professor"),
	EXTRA("Extra", "#5F5E5A", "Postagem genérica, com título, texto e anexos");

	private final String nome;
	private final String cor;
	private final String descricao;

	TipoPostagemSistema(String nome, String cor, String descricao) {
		this.nome = nome;
		this.cor = cor;
		this.descricao = descricao;
	}

	public String getNome() {
		return nome;
	}

	public Cor getCor() {
		return new Cor(cor);
	}

	public String getDescricao() {
		return descricao;
	}
}
