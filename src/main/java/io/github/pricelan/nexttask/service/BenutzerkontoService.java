package io.github.pricelan.nexttask.service;


import io.github.pricelan.nexttask.domain.Benutzerkonto;
import io.github.pricelan.nexttask.repository.BenutzerkontoRepository;
import io.github.pricelan.nexttask.service.dto.BenutzerInfoDto;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class BenutzerkontoService {

    private final BenutzerkontoRepository benutzerkontoRepository;

    public BenutzerkontoService(BenutzerkontoRepository benutzerkontoRepository) {
        this.benutzerkontoRepository = benutzerkontoRepository;

    }

    @Transactional(readOnly = true)
    public BenutzerInfoDto findeBenutzerInfo(String email) {
        Benutzerkonto konto = benutzerkontoRepository.findByEmailIgnoreCase(email).orElseThrow(() -> new IllegalArgumentException("Benutzerkonto nicht gefunden"));

        return new BenutzerInfoDto(
                konto.getBenutzername(),
                konto.getSystemrolle().name(),
                konto.getMandant().getName()
        );
    }
}
