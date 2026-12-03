package br.com.ajudanois.ajudanois.infraestrutura.certificacao.assinatura;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

public interface IAssinaturaRepositorioJpa extends JpaRepository<AssinaturaJpa, Long> {
	Optional<AssinaturaJpa> findFirstByOrderByIdentificadorAsc();
}
