package io.github.pricelan.nexttask.service.dto;

import java.util.UUID;

public record ProjektDetailDto(UUID id, String name, String kunde, String beschreibung, boolean archiviert,
                               String projektleitung, boolean istLeitung, long erledigteAufgaben, long aufgabenGesamt) {}
