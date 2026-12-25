package io.github.pricelan.nexttask.service;

import io.github.pricelan.nexttask.domain.*;
import io.github.pricelan.nexttask.repository.*;
import io.github.pricelan.nexttask.service.dto.ProjektDetailDto;
import io.github.pricelan.nexttask.service.dto.ProjektUebersichtDto;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Service
public class ProjektService {

    private static final String PROJEKTLEITUNG = "Projektleitung";

    private final MitgliedschaftRepository mitgliedschaftRepository;
    private final BenutzerkontoRepository benutzerkontoRepository;
    private final AufgabeRepository aufgabeRepository;
    private final ProjektRepository projektRepository;
    private final ProjektrolleRepository projektrolleRepository;


    public ProjektService(MitgliedschaftRepository mitgliedschaftRepository, BenutzerkontoRepository benutzerkontoRepository, AufgabeRepository aufgabeRepository, ProjektRepository projektRepository, ProjektrolleRepository projektrolleRepository) {
        this.aufgabeRepository = aufgabeRepository;
        this.benutzerkontoRepository = benutzerkontoRepository;
        this.mitgliedschaftRepository = mitgliedschaftRepository;
        this.projektRepository = projektRepository;
        this.projektrolleRepository = projektrolleRepository;
    }

    private String ermittleProjektleitung(Projekt projekt) {
        List<String> namen = new ArrayList<>();
        for (Mitgliedschaft mitgliedschaft : mitgliedschaftRepository.findByProjekt(projekt)) {
            if (mitgliedschaft.getProjektrolle().getName().equals(PROJEKTLEITUNG)) {
                namen.add(mitgliedschaft.getBenutzerkonto().getBenutzername());
            }
        }
        return String.join(", ", namen);
    }


    @Transactional(readOnly = true)
    public List<ProjektUebersichtDto> findeMeineAktivenProjekte(String email) {
        return findeMeineProjekte(email, false);
    }

    @Transactional(readOnly = true)
    public List<ProjektUebersichtDto> findeMeineProjekte(String email, boolean archiviert) {
        Benutzerkonto konto = benutzerkontoRepository.findByEmailIgnoreCase(email).orElseThrow(() -> new IllegalArgumentException("Benutzerkonto nicht gefunden"));

        List<ProjektUebersichtDto> ergebnis = new ArrayList<>();

        for (Mitgliedschaft mitgliedschaft : mitgliedschaftRepository.findByBenutzerkonto(konto)) {
            Projekt projekt = mitgliedschaft.getProjekt();
            if (projekt.isArchiviert() != archiviert) {
                continue;
            }

            long gesamt = aufgabeRepository.countByProjekt(projekt);
            long erledigt = aufgabeRepository.countByProjektAndAufgabenStatus(projekt, AufgabenStatus.ERLEDIGT);
            int fortschritt = gesamt == 0 ? 0 : (int) Math.round(erledigt * 100.0 / gesamt);

            String projektleitung = ermittleProjektleitung(projekt);

            ergebnis.add(new ProjektUebersichtDto(
                    projekt.getId(), projekt.getName(), projektleitung, fortschritt, gesamt - erledigt,projekt.isArchiviert()
            ));

        }
        return ergebnis;

    }

    @Transactional
    public UUID projektAnlegen(String email, String name, String kunde, String beschreibung) {
        Benutzerkonto konto = benutzerkontoRepository.findByEmailIgnoreCase(email).orElseThrow(() -> new IllegalArgumentException("Benutzerkonto nicht gefunden"));
        if (konto.getSystemrolle() != Systemrolle.PROJEKTLEITUNG) {
            throw new KeineBerechtigungException("Nur die Projektleitung darf Projekte anlegen.");
        }

        Mandant mandant = konto.getMandant();
        Projekt projekt = projektRepository.save(new Projekt(mandant, name, kunde, beschreibung));

        Projektrolle leitung = projektrolleRepository.findByMandantAndName(mandant, PROJEKTLEITUNG)
                .orElseThrow(() -> new IllegalStateException("Rolle Projektleitung fehlt für Mandant"));

        mitgliedschaftRepository.save(new Mitgliedschaft(projekt, konto, leitung));

        return projekt.getId();
    }

    private boolean istProjektleitung(Projekt projekt, Benutzerkonto konto) {
        for (Mitgliedschaft mitgliedschaft : mitgliedschaftRepository.findByProjekt(projekt)) {
            if (mitgliedschaft.getBenutzerkonto().getId().equals(konto.getId())
                    && mitgliedschaft.getProjektrolle().getName().equals(PROJEKTLEITUNG)) {
                return true;
            }
        }
        return false;
    }

    private Projekt ladeProjektAlsLeitung(String email, UUID projektId, String aktion) {
        Benutzerkonto konto = benutzerkontoRepository.findByEmailIgnoreCase(email).orElseThrow(() -> new IllegalArgumentException("Benutzerkonto nicht gefunden"));

        Projekt projekt = projektRepository.findById(projektId)
                .orElseThrow(() -> new IllegalArgumentException("Projekt nicht gefunden"));

        if (!istProjektleitung(projekt, konto)) {
            throw new KeineBerechtigungException("Nur die Projektleitung dieses Projekts darf es " + aktion + ".");
        }
        return projekt;
    }

    @Transactional
    public void projektArchivieren(String email, UUID projektId) {
        Projekt projekt = ladeProjektAlsLeitung(email, projektId, "archivieren");

        projekt.archivieren();
    }

    @Transactional
    public void projektReaktivieren(String email, UUID projektId) {
        Projekt projekt = ladeProjektAlsLeitung(email, projektId, "reaktivieren");

        projekt.reaktivieren();
    }

    @Transactional
    public void projektBearbeiten(String email, UUID projektId, String name, String kunde, String beschreibung) {
        Projekt projekt = ladeProjektAlsLeitung(email, projektId, "bearbeiten");
        if (projekt.isArchiviert()) {
            throw new IllegalStateException("Archivierte Projekte dürfen nicht bearbeitet werden");
        }
        projekt.bearbeiten(name, kunde, beschreibung);
    }

    @Transactional(readOnly = true)
    public ProjektDetailDto findeProjekt(String email, UUID projektId) {
        Benutzerkonto konto = benutzerkontoRepository.findByEmailIgnoreCase(email).orElseThrow(() -> new IllegalArgumentException("Benutzerkonto nicht gefunden"));
        Projekt projekt = projektRepository.findById(projektId)
                .orElseThrow(() -> new IllegalArgumentException("Projekt nicht gefunden"));
        if (!mitgliedschaftRepository.existsByProjektAndBenutzerkonto(projekt, konto)) {
            throw new KeineBerechtigungException("Benutzer ist nicht Mitglied des Projektes");
        }
        long gesamt = aufgabeRepository.countByProjekt(projekt);
        long erledigt = aufgabeRepository.countByProjektAndAufgabenStatus(projekt, AufgabenStatus.ERLEDIGT);
        return new ProjektDetailDto(projekt.getId(), projekt.getName(), projekt.getKunde(), projekt.getBeschreibung(), projekt.isArchiviert(), ermittleProjektleitung(projekt), istProjektleitung(projekt, konto), erledigt, gesamt);
    }


}



