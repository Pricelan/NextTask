package io.github.pricelan.nexttask.service.dto;

import java.util.UUID;

public record MeineAufgabenDto(UUID id, String name, String beschreibung, AufgabenStatusDto status, UUID projektId, String projektName){}
