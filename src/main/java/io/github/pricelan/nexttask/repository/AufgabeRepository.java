package io.github.pricelan.nexttask.repository;

import io.github.pricelan.nexttask.domain.Aufgabe;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.UUID;

public interface AufgabeRepository extends JpaRepository<Aufgabe, UUID> {
}
