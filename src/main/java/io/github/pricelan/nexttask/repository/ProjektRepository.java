package io.github.pricelan.nexttask.repository;

import io.github.pricelan.nexttask.domain.Projekt;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.UUID;

public interface ProjektRepository extends JpaRepository<Projekt, UUID> {
}
