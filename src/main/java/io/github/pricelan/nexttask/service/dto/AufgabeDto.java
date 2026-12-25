package io.github.pricelan.nexttask.service.dto;

import java.util.UUID;

public record AufgabeDto(UUID id, String name, String beschreibung, AufgabenStatusDto status) {
}





