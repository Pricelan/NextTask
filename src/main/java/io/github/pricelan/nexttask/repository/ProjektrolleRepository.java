package io.github.pricelan.nexttask.repository;

import io.github.pricelan.nexttask.domain.Projektrolle;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.UUID;

public interface ProjektrolleRepository extends JpaRepository<Projektrolle, UUID> {}
