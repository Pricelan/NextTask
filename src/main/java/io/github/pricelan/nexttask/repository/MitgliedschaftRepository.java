package io.github.pricelan.nexttask.repository;

import io.github.pricelan.nexttask.domain.Mitgliedschaft;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.UUID;

public interface MitgliedschaftRepository extends JpaRepository<Mitgliedschaft, UUID> {
}
