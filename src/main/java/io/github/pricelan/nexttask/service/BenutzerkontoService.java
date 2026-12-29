package io.github.pricelan.nexttask.service;


import io.github.pricelan.nexttask.domain.Benutzerkonto;
import io.github.pricelan.nexttask.domain.Systemrolle;
import io.github.pricelan.nexttask.repository.BenutzerkontoRepository;
import io.github.pricelan.nexttask.security.BenutzerkontoDetailsService;
import io.github.pricelan.nexttask.service.dto.BenutzerInfoDto;
import io.github.pricelan.nexttask.service.dto.BenutzerUebersichtDto;
import io.github.pricelan.nexttask.service.dto.SystemrolleDto;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.UUID;

@Service
public class BenutzerkontoService {

    private static final String EMAIL_MUSTER = "[^@\\s]+@[^@\\s]+\\.[^@\\s]+";
    private final BenutzerkontoRepository benutzerkontoRepository;
    private final PasswordEncoder passwordEncoder;
    private final BenutzerkontoDetailsService benutzerkontoDetailsService;

    public BenutzerkontoService(BenutzerkontoRepository benutzerkontoRepository, PasswordEncoder passwordEncoder, BenutzerkontoDetailsService benutzerkontoDetailsService) {
        this.benutzerkontoRepository = benutzerkontoRepository;
        this.passwordEncoder = passwordEncoder;
        this.benutzerkontoDetailsService = benutzerkontoDetailsService;
    }

    private void pruefePasswort (String passwort) {
        if (passwort == null || passwort.length() < 8){
            throw new IllegalArgumentException("Passwort muss mindestens 8 Zeichen lang sein");
        }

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
    public UUID kontoAnlegen(String adminEmail, String email, String benutzername, String passwort, SystemrolleDto systemrolle) {
        String name = benutzername == null ? null : benutzername.trim();
        String mail = email == null ? null : email.trim();
        Benutzerkonto admin = benutzerkontoRepository.findByEmailIgnoreCase(adminEmail)
                .orElseThrow(() -> new IllegalArgumentException("Benutzer nicht gefunden"));
        if (admin.getSystemrolle() != Systemrolle.ADMIN) {
            throw new KeineBerechtigungException("Nur der Admin darf Benutzer anlegen");
        }

        if (systemrolle == null) { throw new IllegalArgumentException("Bitte eine Systemrolle wählen"); }
        if (name == null || name.isEmpty()) {
            throw new IllegalArgumentException("Bitte einen Benutzernamen eingeben");
        }
        if (mail == null || !mail.matches(EMAIL_MUSTER)) {
            throw new IllegalArgumentException("Bitte eine gültige E-Mail-Adresse eingeben");
        }
        pruefePasswort(passwort);
        if (benutzerkontoRepository.existsByEmailIgnoreCase(mail)) {
            throw new IllegalStateException("Die Email ist schon vergeben");
        }
        Systemrolle rolle = Systemrolle.valueOf(systemrolle.name());
        String passwortHash = passwordEncoder.encode(passwort);
        Benutzerkonto benutzer = benutzerkontoRepository.save(new Benutzerkonto(admin.getMandant(), rolle, mail, passwortHash, name));
        return benutzer.getId();

    }

    @Transactional
    public void systemrolleAendern(String adminEmail, String zielEmail, SystemrolleDto neueRolle) {
        Systemrolle rolle = Systemrolle.valueOf(neueRolle.name());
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
                && rolle != Systemrolle.ADMIN
                && benutzerkontoRepository.countByMandantAndSystemrolle(admin.getMandant(), Systemrolle.ADMIN) <= 1) {
            throw new IllegalStateException("Es muss ein Admin vorhanden sein");
        }
        zielKonto.systemrolleAendern(rolle);
    }

    @Transactional
    public void passwortAendern(String email, String altesPasswort, String neuesPasswort) {
        Benutzerkonto konto = benutzerkontoRepository.findByEmailIgnoreCase(email)
                .orElseThrow(() -> new IllegalArgumentException("Benutzer nicht gefunden"));
        if (!passwordEncoder.matches(altesPasswort, konto.getPasswortHash())) {
            throw new KeineBerechtigungException("Passwort nicht korrekt");
        }
        pruefePasswort(neuesPasswort);
        konto.passwortHashAendern(passwordEncoder.encode(neuesPasswort));
    }

    @Transactional(readOnly = true)
    public List<BenutzerUebersichtDto> findeBenutzerImMandanten(String adminEmail) {
        Benutzerkonto admin = benutzerkontoRepository.findByEmailIgnoreCase(adminEmail)
                .orElseThrow(() -> new IllegalArgumentException("Benutzer nicht gefunden"));
        if (admin.getSystemrolle() != Systemrolle.ADMIN) {
            throw new KeineBerechtigungException("Nur der Admin darf Benutzer im Mandanten finden");
        }
        List<BenutzerUebersichtDto> ergebnis = new ArrayList<>();

        for (Benutzerkonto benutzerkonto : benutzerkontoRepository.findByMandantOrderByBenutzernameAsc(admin.getMandant())) {
            ergebnis.add(new BenutzerUebersichtDto(benutzerkonto.getId(), benutzerkonto.getBenutzername(), benutzerkonto.getEmail(), benutzerkonto.getSystemrolle().name()));
        }
        return ergebnis;
    }


}

