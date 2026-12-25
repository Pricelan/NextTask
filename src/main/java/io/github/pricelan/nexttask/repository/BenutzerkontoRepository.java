package io.github.pricelan.nexttask.repository;

import io.github.pricelan.nexttask.domain.Benutzerkonto;
import io.github.pricelan.nexttask.domain.Mandant;
import io.github.pricelan.nexttask.domain.Systemrolle;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface BenutzerkontoRepository extends JpaRepository<Benutzerkonto, UUID> {

    Optional<Benutzerkonto> findByEmailIgnoreCase(String email);

    boolean existsByEmailIgnoreCase(String email);

    long countByMandantAndSystemrolle(Mandant mandant, Systemrolle systemrolle);

    List<Benutzerkonto> findByMandantOrderByBenutzernameAsc (Mandant mandant);

    List<Benutzerkonto> email(String email);
}
