package br.com.ajudanois.ajudanois.aplicacao.sala.chamada;

import java.util.List;
import java.util.Optional;

import br.com.ajudanois.ajudanois.dominio.administrativo.sala.SalaIdentificador;

/**
 * Presença do aluno numa sala, no painel "Minha presença" (RN009): o percentual e as chamadas que
 * contam para ele (RN010), inclusive de salas que ele já deixou (RN012).
 */
public record PresencaNaSala(SalaIdentificador sala, String nomeSala, boolean naSala, int presencas, int chamadas,
		Optional<Integer> percentual, List<ChamadaDoAluno> chamadasDoAluno) {
}
