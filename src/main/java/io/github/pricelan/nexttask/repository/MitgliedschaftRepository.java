package io.github.pricelan.nexttask.repository;

import io.github.pricelan.nexttask.domain.Benutzerkonto;
import io.github.pricelan.nexttask.domain.Mitgliedschaft;
import io.github.pricelan.nexttask.domain.Projekt;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

public interface MitgliedschaftRepository extends JpaRepository<Mitgliedschaft, UUID> {

    List<Mitgliedschaft> findByBenutzerkonto(Benutzerkonto konto);

    List<Mitgliedschaft> findByProjekt(Projekt projekt);

    boolean existsByProjektAndBenutzerkonto(Projekt projekt, Benutzerkonto konto);

    boolean existsByProjektAndBenutzerkontoAndProjektrolle_Name(Projekt projekt, Benutzerkonto konto, String rollenname);

    List<Mitgliedschaft> projekt(Projekt projekt);
}
