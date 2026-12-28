package io.github.pricelan.nexttask.service.dto;

import java.util.List;
import java.util.UUID;

public record AufgabeDto(UUID id, String name, String beschreibung, AufgabenStatusDto status, List<BenutzerAuswahlDto> zugewiesen) {
}





