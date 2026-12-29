package io.github.pricelan.nexttask.service;

import io.github.pricelan.nexttask.TestcontainersConfiguration;
import io.github.pricelan.nexttask.domain.Benutzerkonto;
import io.github.pricelan.nexttask.domain.Mandant;
import io.github.pricelan.nexttask.domain.Systemrolle;
import io.github.pricelan.nexttask.repository.BenutzerkontoRepository;
import io.github.pricelan.nexttask.repository.MandantRepository;
import io.github.pricelan.nexttask.service.dto.BenutzerInfoDto;
import io.github.pricelan.nexttask.service.dto.BenutzerUebersichtDto;
import io.github.pricelan.nexttask.service.dto.SystemrolleDto;
import jakarta.persistence.EntityManager;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestTemplate;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;


@SpringBootTest
@Import(TestcontainersConfiguration.class)
@Transactional
class BenutzerkontoServiceTest {

    private static final String ADMIN = "admin@priceland.example";
    private static final String LEA = "lea.leitung@priceland.example";
    private static final String TOM = "tom.team@priceland.example";
    private Mandant mandant;

    @Autowired
    private MandantRepository mandantRepository;
    @Autowired
    private BenutzerkontoRepository benutzerkontoRepository;
    @Autowired
    private EntityManager entityManager;
    @Autowired
    private BenutzerkontoService benutzerkontoService;
    @Autowired
    private PasswordEncoder passwordEncoder;

    @BeforeEach
    void vorbereiten() {
        mandant = mandantRepository.saveAndFlush(new Mandant("Testmandant"));
        benutzerkontoRepository.saveAndFlush(new Benutzerkonto(mandant, Systemrolle.ADMIN, ADMIN,
                "hash", "Administrator"));
        benutzerkontoRepository.saveAndFlush(new Benutzerkonto(mandant, Systemrolle.PROJEKTLEITUNG, LEA, "Hash", "Lea Leitung"));
        entityManager.flush();
        entityManager.clear();
    }

    @Test
    void liefertNameRolleUndMandant() {
        // Arrange
        benutzerkontoRepository.saveAndFlush(new Benutzerkonto(mandant, Systemrolle.PROJEKTLEITUNG, "MAX.MUSTER@PRICELAND.EXAMPLE", "hash", "Max Muster"));
        entityManager.clear();

        // Act
        BenutzerInfoDto info = benutzerkontoService.findeBenutzerInfo("MAX.MUSTER@PRICELAND.EXAMPLE");

        // Assert
        assertThat(info.benutzername()).isEqualTo("Max Muster");
        assertThat(info.rolle()).isEqualTo("PROJEKTLEITUNG");
        assertThat(info.mandant()).isEqualTo("Testmandant");
    }

    @Test
    void wirftFehlerBeiUnbekannterEmail() {
        // Act + Assert
        assertThatThrownBy(() -> benutzerkontoService.findeBenutzerInfo("gibtesnicht@priceland.example")).isInstanceOf(IllegalArgumentException.class);


    }

    @Test
    void adminLegtKontoAn() {
        // Act
        UUID id = benutzerkontoService.kontoAnlegen(ADMIN, "tom.team@priceland.example", "Tom Team", "geheim123", SystemrolleDto.MITARBEITENDE);
        entityManager.flush();
        entityManager.clear();

        // Assert
        Benutzerkonto konto = benutzerkontoRepository.findById(id).orElseThrow();
        assertThat(konto.getSystemrolle()).isEqualTo(Systemrolle.MITARBEITENDE);
        assertThat(konto.getMandant().getId()).isEqualTo(mandant.getId());
        assertThat(konto.getPasswortHash()).isNotEqualTo("geheim123");
        assertThat(passwordEncoder.matches("geheim123", konto.getPasswortHash())).isTrue();

    }

    @Test
    void nichtAdminDarfKeinKontoAnlegen() {
        // Act & Assert
        assertThatThrownBy(() -> benutzerkontoService.kontoAnlegen(LEA, "tom.team@priceland.example", "Tom Team", "geheim123", SystemrolleDto.MITARBEITENDE))
                .isInstanceOf(KeineBerechtigungException.class);
    }

    @Test
    void doppelteEmailWirdAbgelehnt() {
        // Act & Assert
        assertThatThrownBy(() -> benutzerkontoService.kontoAnlegen(ADMIN, LEA.toUpperCase(), "Lea Leitung", "geheim123", SystemrolleDto.PROJEKTLEITUNG))
                .isInstanceOf(IllegalStateException.class);
    }

    @Test
    void adminAendertSystemrolle() {
        // Act
        benutzerkontoService.systemrolleAendern(ADMIN, LEA, SystemrolleDto.MITARBEITENDE);
        entityManager.flush();
        entityManager.clear();

        // Assert
        Benutzerkonto lea = benutzerkontoRepository.findByEmailIgnoreCase(LEA).orElseThrow();
        assertThat(lea.getSystemrolle()).isEqualTo(Systemrolle.MITARBEITENDE);
    }

    @Test
    void nichtAdminDarfSystemrolleNichtAendern() {
        // Act &  Assert
        assertThatThrownBy(() -> benutzerkontoService.systemrolleAendern(LEA, ADMIN, SystemrolleDto.MITARBEITENDE))
                .isInstanceOf(KeineBerechtigungException.class);
    }

    @Test
    void letzterAdminDarfSichNichtDegradieren() {
        // Act & Assert
        assertThatThrownBy(() -> benutzerkontoService.systemrolleAendern(ADMIN, ADMIN, SystemrolleDto.MITARBEITENDE))
                .isInstanceOf(IllegalStateException.class);

    }

    @Test
    void benutzerAendertPasswort() {
        // Arrange
        benutzerkontoRepository.saveAndFlush(new Benutzerkonto(mandant, Systemrolle.MITARBEITENDE, TOM, passwordEncoder.encode("alt123"), "Tom Team"));
        entityManager.clear();

        // Act
        benutzerkontoService.passwortAendern(TOM, "alt123", "neu456789");
        entityManager.flush();
        entityManager.clear();

        // Assert
        Benutzerkonto tom = benutzerkontoRepository.findByEmailIgnoreCase(TOM).orElseThrow();
        assertThat(passwordEncoder.matches("neu456789", tom.getPasswortHash())).isTrue();
        assertThat(passwordEncoder.matches("alt123", tom.getPasswortHash())).isFalse();
    }

    @Test
    void falschesAltesPasswortWirdAbgelehnt() {
        // Arrange
        benutzerkontoRepository.saveAndFlush(new Benutzerkonto(mandant, Systemrolle.MITARBEITENDE, TOM, passwordEncoder.encode("alt123"), "Tom Team"));
        entityManager.clear();

        // Act & Assert
        assertThatThrownBy(() -> benutzerkontoService.passwortAendern(TOM, "falsch", "neu456"))
                .isInstanceOf(KeineBerechtigungException.class);


    }

    @Test
    void adminSiehtNurKontenSeinesMandanten() {
        // Arrange
        Mandant fremderMandant = mandantRepository.saveAndFlush(new Mandant("Testmandant2"));
        benutzerkontoRepository.saveAndFlush(new Benutzerkonto(fremderMandant, Systemrolle.MITARBEITENDE, "fremd@priceland.example", passwordEncoder.encode("alt123"), "Fremd Team"));
        entityManager.flush();
        entityManager.clear();

        // Act
        List<BenutzerUebersichtDto> ergebnis = benutzerkontoService.findeBenutzerImMandanten(ADMIN);

        // Assert
        assertThat(ergebnis).extracting(BenutzerUebersichtDto::email).contains(ADMIN, LEA);
        assertThat(ergebnis).extracting(BenutzerUebersichtDto::email).doesNotContain("fremd@priceland.example");

    }

    @Test
    void nichtAdminDarfBenutzerlisteNichtSehen() {
        // Act & Assert
        assertThatThrownBy(() -> benutzerkontoService.findeBenutzerImMandanten(LEA))
                .isInstanceOf(KeineBerechtigungException.class);

    }

    @Test
    void ungueltigeEmailAbgelehnt() {
        // Act & Assert
        assertThatThrownBy(() -> benutzerkontoService.kontoAnlegen(ADMIN, "team", "Leon Team", "hash12345", SystemrolleDto.MITARBEITENDE))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("gültige E-Mail");
    }

    @Test
    void keinLeeresFeldBenutzername() {
        // Act & Assert
        assertThatThrownBy(() -> benutzerkontoService.kontoAnlegen(ADMIN, "tom.team@priceland.example", "   ", "hash12345", SystemrolleDto.PROJEKTLEITUNG))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("Benutzernamen eingeben");
    }

    @Test
    void leeresPasswortBeimKontoAnlegen() {
        // Act & Assert
        assertThatThrownBy(() -> benutzerkontoService.kontoAnlegen(ADMIN, "leon.team@priceland.example", "Leon Team", "", SystemrolleDto.MITARBEITENDE))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("Passwort muss");
    }

    @Test
    void zuKurzesPasswortBeimAendern() {
        // Arrange
        benutzerkontoRepository.saveAndFlush(new Benutzerkonto(mandant, Systemrolle.MITARBEITENDE, TOM, passwordEncoder.encode("alt12345"), "Tom Team"));
        entityManager.clear();

        // Act & Assert
        assertThatThrownBy(() -> benutzerkontoService.passwortAendern(TOM, "alt12345", "neu456"))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("Passwort muss");

    }

}

