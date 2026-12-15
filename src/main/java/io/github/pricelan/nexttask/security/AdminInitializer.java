package io.github.pricelan.nexttask.security;


import io.github.pricelan.nexttask.domain.Benutzerkonto;
import io.github.pricelan.nexttask.domain.Mandant;
import io.github.pricelan.nexttask.domain.Systemrolle;
import io.github.pricelan.nexttask.repository.BenutzerkontoRepository;
import io.github.pricelan.nexttask.repository.MandantRepository;
import org.slf4j.Logger;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import static org.slf4j.LoggerFactory.getLogger;

// Initialisiert einen Standard-Administrator bei Anwendungsstart
@Component
public class AdminInitializer implements ApplicationRunner {

    private static final Logger log = getLogger(AdminInitializer.class);
    private static final String ADMIN_EMAIL = "admin@priceland.example";

    private final BenutzerkontoRepository benutzerkontoRepository;
    private final MandantRepository mandantRepository;
    private final PasswordEncoder passwordEncoder;
    private final String adminPasswort;

    public AdminInitializer(BenutzerkontoRepository benutzerkontoRepository,
                            MandantRepository mandantRepository,
                            PasswordEncoder passwordEncoder,
                            @Value("${nexttask.admin.passwort:}") String adminPasswort) {
        this.benutzerkontoRepository = benutzerkontoRepository;
        this.mandantRepository = mandantRepository;
        this.passwordEncoder = passwordEncoder;
        this.adminPasswort = adminPasswort;
    }

    @Override
    public void run(ApplicationArguments args) {
        if (benutzerkontoRepository.findByEmailIgnoreCase(ADMIN_EMAIL).isPresent()) {
            return;
        }
        if (adminPasswort.isBlank()) {
            log.warn("NEXTTASK_ADMIN_PASSWORT ist nicht gesetzt – kein Admin-Konto angelegt.");
            return;
        }
        Mandant mandant = mandantRepository.findByNameIgnoreCase("Priceland Digital")
                .orElseThrow(() -> new IllegalStateException("Mandant 'Priceland Digital' fehlt."));

        Benutzerkonto admin = new Benutzerkonto(mandant, Systemrolle.ADMIN, ADMIN_EMAIL,
                passwordEncoder.encode(adminPasswort), "Administrator");
        benutzerkontoRepository.save(admin);

        log.info("Admin-Konto {} wurde angelegt.", ADMIN_EMAIL);
    }
}

