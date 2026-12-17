package io.github.pricelan.nexttask.service;

import io.github.pricelan.nexttask.domain.AufgabenStatus;
import io.github.pricelan.nexttask.domain.Benutzerkonto;
import io.github.pricelan.nexttask.domain.Mitgliedschaft;
import io.github.pricelan.nexttask.domain.Projekt;
import io.github.pricelan.nexttask.repository.AufgabeRepository;
import io.github.pricelan.nexttask.repository.BenutzerkontoRepository;
import io.github.pricelan.nexttask.repository.MitgliedschaftRepository;
import io.github.pricelan.nexttask.service.dto.ProjektUebersichtDto;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;

import static org.springframework.data.jpa.domain.AbstractPersistable_.id;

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
        Benutzerkonto konto = benutzerkontoRepository.findByEmailIgnoreCase(email).orElseThrow(() -> new IllegalArgumentException("Benutzerkonto nicht gefunden"));

        List<ProjektUebersichtDto> ergebnis = new ArrayList<>();

        for (Mitgliedschaft mitgliedschaft : mitgliedschaftRepository.findByBenutzerkonto(konto)) {
            Projekt projekt = mitgliedschaft.getProjekt();
            if (projekt.isArchiviert()) {
                continue;
            }

            long gesamt = aufgabeRepository.countByProjekt(projekt);
            long erledigt = aufgabeRepository.countByProjektAndAufgabenStatus(projekt, AufgabenStatus.ERLEDIGT);
            int fortschritt = gesamt == 0 ? 0 : (int) (erledigt * 100 / gesamt);

            String projektleitung = "";

            ergebnis.add(new ProjektUebersichtDto(
                    projekt.getId(), projekt.getName(), projektleitung, fortschritt, gesamt-erledigt
            ));

        }
        return ergebnis;

    }


}
