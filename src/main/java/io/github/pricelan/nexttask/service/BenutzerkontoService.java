package io.github.pricelan.nexttask.service;


import io.github.pricelan.nexttask.domain.Benutzerkonto;
import io.github.pricelan.nexttask.domain.Systemrolle;
import io.github.pricelan.nexttask.repository.BenutzerkontoRepository;
import io.github.pricelan.nexttask.service.dto.BenutzerInfoDto;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Service
public class BenutzerkontoService {

    private final BenutzerkontoRepository benutzerkontoRepository;
    private final PasswordEncoder passwordEncoder;

    public BenutzerkontoService(BenutzerkontoRepository benutzerkontoRepository, PasswordEncoder passwordEncoder) {
        this.benutzerkontoRepository = benutzerkontoRepository;
        this.passwordEncoder = passwordEncoder;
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

    @Transactional
    public UUID kontoAnlegen(String adminEmail, String email, String benutzername, String passwort, Systemrolle systemrolle) {
        Benutzerkonto admin = benutzerkontoRepository.findByEmailIgnoreCase(adminEmail)
                .orElseThrow(() -> new IllegalArgumentException("Benutzer nicht gefunden"));
        if (admin.getSystemrolle() != Systemrolle.ADMIN) {
            throw new KeineBerechtigungException("Nur der Admin darf Benutzer anlegen");
        }
        if (benutzerkontoRepository.existsByEmailIgnoreCase(email)) {
            throw new IllegalStateException("Die Email ist schon vergeben");
        }

        String passwortHash = passwordEncoder.encode(passwort);
        Benutzerkonto benutzer = benutzerkontoRepository.save(new Benutzerkonto(admin.getMandant(), systemrolle, email, passwortHash, benutzername));
        return benutzer.getId();

    }

    @Transactional
    public void systemrolleAendern(String adminEmail, String zielEmail, Systemrolle neueRolle) {
        Benutzerkonto admin = benutzerkontoRepository.findByEmailIgnoreCase(adminEmail)
                .orElseThrow(() -> new IllegalArgumentException("Benutzer nicht gefunden"));
        if (admin.getSystemrolle() != Systemrolle.ADMIN) {
            throw new KeineBerechtigungException("Nur der Admin darf Systemrollen ändern");
        }
        Benutzerkonto zielKonto = benutzerkontoRepository.findByEmailIgnoreCase(zielEmail)
                .orElseThrow(() -> new IllegalArgumentException("Benutzer nicht gefunden"));
        if (!admin.getMandant().getId().equals(zielKonto.getMandant().getId())) {
            throw new IllegalArgumentException("Mitarbeiter gehört nicht zum Unternehmen");
        }
        if (zielKonto.getSystemrolle() == Systemrolle.ADMIN
                && neueRolle != Systemrolle.ADMIN
                && benutzerkontoRepository.countByMandantAndSystemrolle(admin.getMandant(), Systemrolle.ADMIN) <= 1) {
            throw new IllegalStateException("Es muss ein Admin vorhanden sein");
        }
        zielKonto.systemrolleAendern(neueRolle);
    }

    @Transactional
    public void passwortAendern(String email, String altesPasswort, String neuesPasswort) {
        Benutzerkonto konto = benutzerkontoRepository.findByEmailIgnoreCase(email)
                .orElseThrow(() -> new IllegalArgumentException("Benutzer nicht gefunden"));
        if (!passwordEncoder.matches(altesPasswort, konto.getPasswortHash())) {
            throw new KeineBerechtigungException("Passwort nicht korrekt");
        }
        konto.passwortHashAendern(passwordEncoder.encode(neuesPasswort));
    }


}

