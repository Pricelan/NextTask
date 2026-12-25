package io.github.pricelan.nexttask.service.dto;

import java.util.UUID;

public record ProjektUebersichtDto(UUID id, String name, String projektleitung, int fortschritt, long offeneAufgaben,boolean archiviert) {}
