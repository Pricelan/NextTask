package io.github.pricelan.nexttask.repository;

import io.github.pricelan.nexttask.domain.Mandant;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;
import java.util.UUID;


public interface MandantRepository extends JpaRepository<Mandant, UUID> {

    Optional<Mandant> findByNameIgnoreCase(String name);
}
