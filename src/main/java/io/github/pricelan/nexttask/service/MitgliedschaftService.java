package io.github.pricelan.nexttask.service;


import io.github.pricelan.nexttask.domain.*;
import io.github.pricelan.nexttask.repository.BenutzerkontoRepository;
import io.github.pricelan.nexttask.repository.MitgliedschaftRepository;
import io.github.pricelan.nexttask.repository.ProjektRepository;
import io.github.pricelan.nexttask.repository.ProjektrolleRepository;
import io.github.pricelan.nexttask.service.dto.BenutzerAuswahlDto;
import io.github.pricelan.nexttask.service.dto.MitgliedDto;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Set;
import java.util.UUID;
import java.util.stream.Collectors;

import static com.vaadin.frontendtools.internal.commons.io.file.PathUtils.filter;

@Service
public class MitgliedschaftService {

    private static final String PROJEKTLEITUNG = "Projektleitung";
    private static final String MITARBEITENDE = "Mitarbeitende";

    private final MitgliedschaftRepository mitgliedschaftRepository;
    private final BenutzerkontoRepository benutzerkontoRepository;
    private final ProjektRepository projektRepository;
    private final ProjektrolleRepository projektrolleRepository;

    public MitgliedschaftService(MitgliedschaftRepository mitgliedschaftRepository, BenutzerkontoRepository benutzerkontoRepository, ProjektRepository projektRepository, ProjektrolleRepository projektrolleRepository) {
        this.mitgliedschaftRepository = mitgliedschaftRepository;
        this.benutzerkontoRepository = benutzerkontoRepository;
        this.projektRepository = projektRepository;
        this.projektrolleRepository = projektrolleRepository;

    }

    @Transactional
    public void mitgliedHinzufuegen(String leitungEmail, UUID projektId, String mitarbeiterEmail) {
        Projekt projekt = projektRepository.findById(projektId).orElseThrow(() -> new IllegalArgumentException("Projekt nicht gefunden"));
        Benutzerkonto leitung = benutzerkontoRepository.findByEmailIgnoreCase(leitungEmail).orElseThrow(() -> new IllegalArgumentException("Benutzerkonto nicht gefunden"));
        if (!mitgliedschaftRepository.existsByProjektAndBenutzerkontoAndProjektrolle_Name(projekt, leitung, PROJEKTLEITUNG)) {
            throw new KeineBerechtigungException("Nur die Projektleitung darf Mitglieder hinzufügen");
        }
        if (projekt.isArchiviert()) {
            throw new IllegalStateException("Projekt ist archiviert");
        }
        Benutzerkonto mitarbeiter = benutzerkontoRepository.findByEmailIgnoreCase(mitarbeiterEmail).orElseThrow(() -> new IllegalArgumentException("Benutzer nicht gefunden"));
        if (!projekt.getMandant().getId().equals(mitarbeiter.getMandant().getId())) {
            throw new IllegalArgumentException("Mitarbeiter gehört nicht zum Unternehmen");
        }
        if (mitarbeiter.getSystemrolle() == Systemrolle.ADMIN){
            throw new IllegalArgumentException("Administratoren können keinem Projekt hinzugefügt werden");
        }
        if (mitgliedschaftRepository.existsByProjektAndBenutzerkonto(projekt, mitarbeiter)) {
            throw new IllegalStateException("Der Mitarbeiter ist bereits Mitglied");
        }
        Projektrolle rolle = projektrolleRepository.findByMandantAndName(projekt.getMandant(), MITARBEITENDE)
                .orElseThrow(() -> new IllegalStateException("Rolle Mitarbeiter fehlt für Mandant"));
        mitgliedschaftRepository.save(new Mitgliedschaft(projekt, mitarbeiter, rolle));
    }

    @Transactional(readOnly = true)
    public List<MitgliedDto> findeMitglieder(String email, UUID projektId) {
        Projekt projekt = projektRepository.findById(projektId).orElseThrow(() -> new IllegalArgumentException("Projekt nicht gefunden"));
        Benutzerkonto konto = benutzerkontoRepository.findByEmailIgnoreCase(email).orElseThrow(() -> new IllegalArgumentException("Benutzerkonto nicht gefunden"));
        if (!mitgliedschaftRepository.existsByProjektAndBenutzerkonto(projekt, konto)) {
            throw new KeineBerechtigungException("Benutzer ist nicht Mitglied des Projektes");
        }
        return mitgliedschaftRepository.findByProjekt(projekt).stream()
                .map(m -> new MitgliedDto(
                        m.getBenutzerkonto().getBenutzername(),
                        m.getBenutzerkonto().getEmail(),
                        m.getProjektrolle().getName()))
                .toList();
    }

    @Transactional(readOnly = true)
    public List<BenutzerAuswahlDto> findeMoeglicheMitglieder(String leitungEmail, UUID projektId) {
        Projekt projekt = projektRepository.findById(projektId).orElseThrow(() -> new IllegalArgumentException("Projekt nicht gefunden"));
        Benutzerkonto leitung = benutzerkontoRepository.findByEmailIgnoreCase(leitungEmail).orElseThrow(() -> new IllegalArgumentException("Benutzerkonto nicht gefunden"));
        if (!mitgliedschaftRepository.existsByProjektAndBenutzerkontoAndProjektrolle_Name(projekt, leitung, PROJEKTLEITUNG)) {
            throw new KeineBerechtigungException("Nur die Projektleitung darf Mitglieder hinzufügen");
        }
        Set<UUID> mitgliedIds = mitgliedschaftRepository.findByProjekt(projekt).stream()
                .map(m -> m.getBenutzerkonto().getId())
                .collect(Collectors.toSet());
        return benutzerkontoRepository.findByMandantOrderByBenutzernameAsc(projekt.getMandant()).stream()
                .filter(k -> !mitgliedIds.contains(k.getId()))
                .filter(k -> k.getSystemrolle() != Systemrolle.ADMIN)
                .map(k -> new BenutzerAuswahlDto(k.getBenutzername(), k.getEmail()))
                .toList();

    }


}
