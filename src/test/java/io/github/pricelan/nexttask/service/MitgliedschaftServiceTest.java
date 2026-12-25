package io.github.pricelan.nexttask.service;


import io.github.pricelan.nexttask.TestcontainersConfiguration;
import io.github.pricelan.nexttask.domain.Benutzerkonto;
import io.github.pricelan.nexttask.domain.Mandant;
import io.github.pricelan.nexttask.domain.Projektrolle;
import io.github.pricelan.nexttask.domain.Systemrolle;
import io.github.pricelan.nexttask.repository.BenutzerkontoRepository;
import io.github.pricelan.nexttask.repository.MandantRepository;
import io.github.pricelan.nexttask.repository.ProjektrolleRepository;
import io.github.pricelan.nexttask.service.dto.BenutzerAuswahlDto;
import io.github.pricelan.nexttask.service.dto.MitgliedDto;
import jakarta.persistence.EntityManager;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

@SpringBootTest
@Import(TestcontainersConfiguration.class)
@Transactional
class MitgliedschaftServiceTest {

    @Autowired
    private MitgliedschaftService mitgliedschaftService;
    @Autowired
    private AufgabeService aufgabeService;
    @Autowired
    private ProjektService projektService;
    @Autowired
    private MandantRepository mandantRepository;
    @Autowired
    private ProjektrolleRepository projektrolleRepository;
    @Autowired
    private BenutzerkontoRepository benutzerkontoRepository;
    @Autowired
    private EntityManager entityManager;

    private Mandant mandant;
    private static final String LEA = "lea.leitung@priceland.example";
    private static final String TOM = "tom.team@priceland.example";
    private UUID projektId;


    @BeforeEach
    void vorbereiten() {
        mandant = mandantRepository.saveAndFlush(new Mandant("Testmandant"));
        Projektrolle leitung = projektrolleRepository.saveAndFlush(new Projektrolle(mandant, "Projektleitung"));
        Projektrolle mitarbeitende = projektrolleRepository.saveAndFlush(new Projektrolle(mandant, "Mitarbeitende"));
        Benutzerkonto benutzer1 = benutzerkontoRepository.saveAndFlush(new Benutzerkonto(mandant, Systemrolle.PROJEKTLEITUNG, LEA, "hash", "Lea Leitung"));
        Benutzerkonto benutzer2 = benutzerkontoRepository.saveAndFlush(new Benutzerkonto(mandant, Systemrolle.MITARBEITENDE, TOM, "hash", "Tom Team"));
        entityManager.flush();
        entityManager.clear();
        projektId = projektService.projektAnlegen(LEA, "projekt", "kunde", "beschreibung");
        entityManager.flush();
        entityManager.clear();
    }

    @Test
    void mitarbeiterWirdZugeordnetUndDarfAufgabeAnlegen() {
        // Act
        mitgliedschaftService.mitgliedHinzufuegen(LEA, projektId, TOM);
        entityManager.flush();
        entityManager.clear();

        // Assert
        UUID aufgabeId = aufgabeService.aufgabeAnlegen(TOM, projektId, "name", "beschreibung");
        entityManager.flush();
        assertThat(aufgabeId).isNotNull();
    }

    @Test
    void mitarbeiterDarfNiemandenHinzufuegen() {
        // Act + Assert
        assertThatThrownBy(() -> mitgliedschaftService.mitgliedHinzufuegen(TOM, projektId, TOM))
                .isInstanceOf(KeineBerechtigungException.class);
    }

    @Test
    void mitgliedSiehtMitgliederMitRolle() {
        // Arrange
        mitgliedschaftService.mitgliedHinzufuegen(LEA, projektId, TOM);
        entityManager.flush();
        entityManager.clear();

        // Act
        List<MitgliedDto> ergebnis = mitgliedschaftService.findeMitglieder(TOM, projektId);

        // Assert
        assertThat(ergebnis).hasSize(2);
        assertThat(ergebnis).extracting(MitgliedDto::projektrolle)
                .containsExactlyInAnyOrder("Projektleitung", "Mitarbeitende");
    }

    @Test
    void nichtmitgliedDarfMitgliederNichtSehen() {
        // Act + Assert
        assertThatThrownBy(() -> mitgliedschaftService.findeMitglieder(TOM, projektId))
                .isInstanceOf(KeineBerechtigungException.class);

    }

    @Test
    void leitungSiehtNurNichtmitgliederAlsKandidaten() {
        // Act
        List<BenutzerAuswahlDto> ergebnis = mitgliedschaftService.findeMoeglicheMitglieder(LEA, projektId);

        // Assert
        assertThat(ergebnis).extracting(BenutzerAuswahlDto::email).containsExactly(TOM);

    }

    @Test
    void mitarbeiterDarfKandidatenNichtSehen() {
        assertThatThrownBy(() -> mitgliedschaftService.findeMoeglicheMitglieder(TOM, projektId))
                .isInstanceOf(KeineBerechtigungException.class);
    }

    @Test
    void adminKannNichtMitgliedWerden() {
        // Arrange
        benutzerkontoRepository.saveAndFlush(new Benutzerkonto(mandant, Systemrolle.ADMIN, "admin@priceland.example", "hash", "Andy Admin"));
        entityManager.flush();
        entityManager.clear();

        // Act + Assert
        assertThatThrownBy(() -> mitgliedschaftService.mitgliedHinzufuegen(LEA, projektId, "admin@priceland.example"))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("Administratoren");

    }
}
