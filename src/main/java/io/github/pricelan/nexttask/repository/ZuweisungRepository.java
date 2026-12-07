package io.github.pricelan.nexttask.repository;

import io.github.pricelan.nexttask.domain.Aufgabe;
import io.github.pricelan.nexttask.domain.Benutzerkonto;
import io.github.pricelan.nexttask.domain.Zuweisung;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

public interface ZuweisungRepository extends JpaRepository<Zuweisung, UUID> {
    List<Zuweisung> findByAufgabe(Aufgabe aufgabe);
    List<Zuweisung> findByBenutzerkonto(Benutzerkonto benutzerkonto);

    List<Zuweisung> aufgabe(Aufgabe aufgabe);
}
