package io.github.pricelan.nexttask.service;

import io.github.pricelan.nexttask.domain.*;
import io.github.pricelan.nexttask.repository.*;
import io.github.pricelan.nexttask.service.dto.AufgabeDto;
import io.github.pricelan.nexttask.service.dto.AufgabenStatusDto;
import io.github.pricelan.nexttask.service.dto.BenutzerAuswahlDto;
import io.github.pricelan.nexttask.service.dto.MeineAufgabenDto;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;

@Service
public class AufgabeService {

    private final AufgabeRepository aufgabeRepository;
    private final BenutzerkontoRepository benutzerkontoRepository;
    private final ProjektRepository projektRepository;
    private final MitgliedschaftRepository mitgliedschaftRepository;
    private final ZuweisungRepository zuweisungRepository;

    public AufgabeService(AufgabeRepository aufgabeRepository, BenutzerkontoRepository benutzerkontoRepository, ProjektRepository projektRepository, MitgliedschaftRepository mitgliedschaftRepository, ZuweisungRepository zuweisungRepository) {
        this.aufgabeRepository = aufgabeRepository;
        this.benutzerkontoRepository = benutzerkontoRepository;
        this.projektRepository = projektRepository;
        this.mitgliedschaftRepository = mitgliedschaftRepository;
        this.zuweisungRepository = zuweisungRepository;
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
            List<BenutzerAuswahlDto> zugewiesen = zuweisungRepository.findByAufgabe(aufgabe).stream()
                    .map(z -> new BenutzerAuswahlDto(
                            z.getBenutzerkonto().getBenutzername(),
                            z.getBenutzerkonto().getEmail()))
                    .toList();

            ergebnis.add(new AufgabeDto(aufgabe.getId(), aufgabe.getName(), aufgabe.getBeschreibung(), AufgabenStatusDto.valueOf(aufgabe.getAufgabenStatus().name()), zugewiesen));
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

    @Transactional
    public void zuweisungSetzen(String email, UUID aufgabeId, Set<String> zielEmails) {
        benutzerkontoRepository.findByEmailIgnoreCase(email).orElseThrow(() -> new IllegalArgumentException("Benutzer nicht gefunden"));
        Aufgabe aufgabe = aufgabeRepository.findById(aufgabeId).orElseThrow(() -> new IllegalArgumentException("Aufgabe nicht gefunden"));
        Projekt projekt = aufgabe.getProjekt();

        pruefeMitglied(projekt, email);
        pruefeNichtArchiviert(projekt);

        Map<UUID, Benutzerkonto> ziele = new HashMap<>();
        for (String zielEmail : zielEmails) {
            Benutzerkonto ziel = benutzerkontoRepository.findByEmailIgnoreCase(zielEmail).orElseThrow(() -> new IllegalArgumentException("Benutzer nicht gefunden"));

            if (!mitgliedschaftRepository.existsByProjektAndBenutzerkonto(projekt, ziel)) {
                throw new IllegalArgumentException("Benutzer ist kein Mitglied des Projekts");
            }
            ziele.put(ziel.getId(), ziel);
        }

        Set<UUID> bleiben = new HashSet<>();
        for (Zuweisung z : zuweisungRepository.findByAufgabe(aufgabe)) {
            UUID kontoId = z.getBenutzerkonto().getId();
            if (!ziele.containsKey(kontoId)) {
                zuweisungRepository.delete(z);
            } else {
                bleiben.add(kontoId);
            }
        }

        for (Benutzerkonto ziel : ziele.values()) {
            if (!bleiben.contains(ziel.getId())) {
                zuweisungRepository.save(new Zuweisung(ziel, aufgabe));
            }
        }
    }

}
