package br.com.ajudanois.ajudanois.dominio.administrativo.materia;

import java.util.List;

/**
 * Matérias cadastradas ao criar o site (F10), tiradas da grade do Bacharelado em Ciência da
 * Computação. O professor inicial (F09, RN008) leciona todas, para que nenhuma fique sem professor
 * (RN011).
 */
public final class MateriasIniciais {
	/** Código e nome de uma matéria inicial. */
	public record MateriaInicial(String codigo, String nome) {
	}

	public static final List<MateriaInicial> TODAS = List.of(
			new MateriaInicial("00001", "Introdução à computação"),
			new MateriaInicial("00002", "Matemática para computação"),
			new MateriaInicial("00003", "Sistemas digitais"),
			new MateriaInicial("00004", "Fundamentos de programação"),
			new MateriaInicial("00005", "Projeto 1"),
			new MateriaInicial("00008", "Algoritmos e estrutura de dados"),
			new MateriaInicial("00010", "Fundamentos de desenvolvimento de software"),
			new MateriaInicial("00011", "Projeto 2"),
			new MateriaInicial("00012", "Fundamentos de projetos 2: Gestão de projetos"),
			new MateriaInicial("00014", "Infraestrutura de hardware (AOC)"),
			new MateriaInicial("00016", "Infraestrutura de software (SO)"),
			new MateriaInicial("00017", "Projeto 3"),
			new MateriaInicial("00018", "Fundamentos de projetos 3: Metodologia científica"),
			new MateriaInicial("00019", "Modelagem e projeto de BD"),
			new MateriaInicial("00020", "Infraestrutura de comunicação (RSD)"),
			new MateriaInicial("00022", "Teoria da computação"),
			new MateriaInicial("00023", "Projeto 4"),
			new MateriaInicial("00024", "Fundamentos de projetos 4: Empreendedorismo"),
			new MateriaInicial("00025", "Teoria dos grafos"),
			new MateriaInicial("00026", "Aprendizado de máquina"),
			new MateriaInicial("00027", "Estatística e probabilidade"),
			new MateriaInicial("00028", "Fundamentos de computação concorrente, paralela e distribuída"),
			new MateriaInicial("00029", "Projeto 5"),
			new MateriaInicial("00030", "Fundamentos de projetos 5: Marketing"),
			new MateriaInicial("00031", "Análise e visualização de dados"),
			new MateriaInicial("00032", "Sistemas embarcados"),
			new MateriaInicial("00033", "Segurança da informação"),
			new MateriaInicial("00034", "Análise de algoritmo"),
			new MateriaInicial("00035", "Projeto 6"),
			new MateriaInicial("00036", "Fundamentos de projetos 6: Tópicos em direito"),
			new MateriaInicial("00039", "Tópicos contemporâneos em computação 1"),
			new MateriaInicial("00040", "Tópicos contemporâneos em computação 2"),
			new MateriaInicial("00041", "Pré-projeto TCC"),
			new MateriaInicial("00042", "Metodologia TCC"),
			new MateriaInicial("00045", "Tópicos contemporâneos em computação 3"),
			new MateriaInicial("00046", "Tópicos contemporâneos em computação 4"),
			new MateriaInicial("00048", "Acompanhamento TCC"),
			new MateriaInicial("00101", "Fundamentos de projetos 1: Gestão de pessoas"),
			new MateriaInicial("00107", "Programação imperativa e funcional"),
			new MateriaInicial("00109", "Lógica matemática para computação"),
			new MateriaInicial("00118", "Programação orientada a objetos"),
			new MateriaInicial("00131", "Interfaces humano computador"),
			new MateriaInicial("00186", "Trabalho de conclusão de curso"),
			new MateriaInicial("01170", "Estágio supervisionado"),
			new MateriaInicial("01965", "Requisitos, projeto de software e validação"));

	private MateriasIniciais() {
	}
}
