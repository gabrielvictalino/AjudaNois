package br.com.ajudanois.ajudanois.infraestrutura.certificacao.configuracaohoras;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

public interface IConfiguracaoHorasRepositorioJpa extends JpaRepository<ConfiguracaoHorasJpa, Long> {
	Optional<ConfiguracaoHorasJpa> findFirstByOrderByIdentificadorAsc();
}
