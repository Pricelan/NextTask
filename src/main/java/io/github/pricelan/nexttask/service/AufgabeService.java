package io.github.pricelan.nexttask.service;

import io.github.pricelan.nexttask.domain.*;
import io.github.pricelan.nexttask.repository.AufgabeRepository;
import io.github.pricelan.nexttask.repository.BenutzerkontoRepository;
import io.github.pricelan.nexttask.repository.MitgliedschaftRepository;
import io.github.pricelan.nexttask.repository.ProjektRepository;
import io.github.pricelan.nexttask.service.dto.AufgabeDto;
import io.github.pricelan.nexttask.service.dto.AufgabenStatusDto;
import io.github.pricelan.nexttask.service.dto.MeineAufgabenDto;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Service
public class AufgabeService {

    private final AufgabeRepository aufgabeRepository;
    private final BenutzerkontoRepository benutzerkontoRepository;
    private final ProjektRepository projektRepository;
    private final MitgliedschaftRepository mitgliedschaftRepository;

    public AufgabeService(AufgabeRepository aufgabeRepository, BenutzerkontoRepository benutzerkontoRepository, ProjektRepository projektRepository, MitgliedschaftRepository mitgliedschaftRepository) {
        this.aufgabeRepository = aufgabeRepository;
        this.benutzerkontoRepository = benutzerkontoRepository;
        this.projektRepository = projektRepository;
        this.mitgliedschaftRepository = mitgliedschaftRepository;
    }

    private void pruefeMitglied(Projekt projekt, String email) {
        Benutzerkonto konto = benutzerkontoRepository.findByEmailIgnoreCase(email).orElseThrow(() -> new IllegalArgumentException("Benutzerkonto nicht gefunden"));
        if (!mitgliedschaftRepository.existsByProjektAndBenutzerkonto(projekt, konto)) {
            throw new KeineBerechtigungException("Nur Mitglieder dieses Projekts dürfen das");
        }
    }

    private void pruefeNichtArchiviert(Projekt projekt) {
        if (projekt.isArchiviert()) {
            throw new IllegalStateException("Archivierte Projekte können nicht geändert werden");
        }
    }

    @Transactional(readOnly = true)
    public List<MeineAufgabenDto> findeMeineAufgaben(String email) {
        Benutzerkonto konto = benutzerkontoRepository.findByEmailIgnoreCase(email).orElseThrow(() -> new IllegalArgumentException("Benutzerkonto nicht gefunden"));
        List<MeineAufgabenDto> ergebnis = new ArrayList<>();
        for (Mitgliedschaft m : mitgliedschaftRepository.findByBenutzerkonto(konto)) {
            Projekt projekt = m.getProjekt();
            if (projekt.isArchiviert()) {
                continue;
            }
            for (Aufgabe a : aufgabeRepository.findByProjekt(projekt)) {
                ergebnis.add(new MeineAufgabenDto(a.getId(), a.getName(), a.getBeschreibung(), AufgabenStatusDto.valueOf(a.getAufgabenStatus().name()), projekt.getId(), projekt.getName()));
            }
        }
        return ergebnis;
    }

    @Transactional(readOnly = true)
    public List<AufgabeDto> findeAufgabenImProjekt(String email, UUID projektId) {
        Projekt projekt = projektRepository.findById(projektId).orElseThrow(() -> new IllegalArgumentException("Projekt nicht gefunden"));
        pruefeMitglied(projekt, email);

        List<AufgabeDto> ergebnis = new ArrayList<>();
        for (Aufgabe aufgabe : aufgabeRepository.findByProjekt(projekt)) {
            ergebnis.add(new AufgabeDto(aufgabe.getId(), aufgabe.getName(), aufgabe.getBeschreibung(), AufgabenStatusDto.valueOf(aufgabe.getAufgabenStatus().name())));
        }
        return ergebnis;

    }

    @Transactional
    public UUID aufgabeAnlegen(String email, UUID projektId, String name, String beschreibung) {
        Projekt projekt = projektRepository.findById(projektId).orElseThrow(() -> new IllegalArgumentException("Projekt nicht gefunden"));
        pruefeMitglied(projekt, email);
        pruefeNichtArchiviert(projekt);
        Aufgabe aufgabe = aufgabeRepository.save(new Aufgabe(projekt, name, beschreibung));
        return aufgabe.getId();

    }

    @Transactional
    public void statusAendern(String email, UUID aufgabeId, AufgabenStatusDto neuerStatus) {
        AufgabenStatus status = AufgabenStatus.valueOf(neuerStatus.name());
        Aufgabe aufgabe = aufgabeRepository.findById(aufgabeId).orElseThrow(() -> new IllegalArgumentException("Aufgabe nicht gefunden"));
        Projekt projekt = aufgabe.getProjekt();
        pruefeMitglied(projekt, email);
        pruefeNichtArchiviert(projekt);
        aufgabe.setAufgabenStatus(status);
    }

    @Transactional
    public void aufgabeBearbeiten(String email, UUID aufgabeId, String name, String beschreibung, AufgabenStatusDto neuerStatus) {
        AufgabenStatus status = AufgabenStatus.valueOf(neuerStatus.name());
        Aufgabe aufgabe = aufgabeRepository.findById(aufgabeId).orElseThrow(() -> new IllegalArgumentException("Aufgabe nicht gefunden"));
        Projekt projekt = aufgabe.getProjekt();
        pruefeMitglied(projekt, email);
        pruefeNichtArchiviert(projekt);
        aufgabe.bearbeiten(name, beschreibung);
        aufgabe.setAufgabenStatus(status);
    }

}
