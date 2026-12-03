package io.github.pricelan.nexttask.repository;

import io.github.pricelan.nexttask.domain.Benutzerkonto;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;
import java.util.UUID;

public interface BenutzerkontoRepository extends JpaRepository<Benutzerkonto, UUID> {

    Optional<Benutzerkonto> findByEmailIgnoreCase(String email);
}
