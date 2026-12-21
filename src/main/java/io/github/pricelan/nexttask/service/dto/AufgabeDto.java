package io.github.pricelan.nexttask.service.dto;

import io.github.pricelan.nexttask.domain.AufgabenStatus;

import java.util.UUID;

public record AufgabeDto(UUID id, String name, String beschreibung, AufgabenStatus status){}





