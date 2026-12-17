package io.github.pricelan.nexttask.service;

import io.github.pricelan.nexttask.repository.AufgabeRepository;
import io.github.pricelan.nexttask.repository.BenutzerkontoRepository;
import io.github.pricelan.nexttask.repository.MitgliedschaftRepository;
import io.github.pricelan.nexttask.service.dto.ProjektUebersichtDto;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class ProjektService {

    private final MitgliedschaftRepository mitgliedschaftRepository;
    private final BenutzerkontoRepository benutzerkontoRepository;
    private final AufgabeRepository aufgabeRepository;


    public ProjektService(MitgliedschaftRepository mitgliedschaftRepository, BenutzerkontoRepository benutzerkontoRepository, AufgabeRepository aufgabeRepository) {
        this.aufgabeRepository = aufgabeRepository;
        this.benutzerkontoRepository = benutzerkontoRepository;
        this.mitgliedschaftRepository = mitgliedschaftRepository;
    }

    @Transactional(readOnly = true)
    public List<ProjektUebersichtDto> findeMeineAktivenProjekte(String email) {
        return List.of();
    }


}
