package io.github.pricelan.nexttask.service.dto;

import java.util.UUID;

public record BenutzerUebersichtDto(UUID id, String benutzername, String email, String systemrolle) {}
