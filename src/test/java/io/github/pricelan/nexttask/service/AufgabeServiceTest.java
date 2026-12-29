package io.github.pricelan.nexttask.service;


import io.github.pricelan.nexttask.TestcontainersConfiguration;
import io.github.pricelan.nexttask.domain.*;
import io.github.pricelan.nexttask.repository.*;
import io.github.pricelan.nexttask.service.dto.AufgabeDto;
import io.github.pricelan.nexttask.service.dto.AufgabenStatusDto;
import io.github.pricelan.nexttask.service.dto.MeineAufgabenDto;
import jakarta.persistence.EntityManager;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

@SpringBootTest
@Import(TestcontainersConfiguration.class)
@Transactional
class AufgabeServiceTest {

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
    @Autowired
    private ZuweisungRepository zuweisungRepository;

    private static final String LEA = "Lea.leitung@priceland.example";
    private static final String TOM = "Tom.team@priceland.example";
    private UUID projektId;
    @Autowired
    private ProjektRepository projektRepository;
    @Autowired
    private AufgabeRepository aufgabeRepository;
    @Autowired
    private MitgliedschaftService mitgliedschaftService;

    @BeforeEach
    void vorbereiten() {
        Mandant mandant = mandantRepository.saveAndFlush(new Mandant("Testmandant"));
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
    void mitgliedLegtAufgabeAnUndSiehtSie() {
        // Act
        aufgabeService.aufgabeAnlegen(LEA, projektId, "Aufgabe", "Beschreibung");
        entityManager.flush();
        entityManager.clear();

        // Assert
        List<AufgabeDto> ergebnis = aufgabeService.findeAufgabenImProjekt(LEA, projektId);
        assertThat(ergebnis).hasSize(1);
        AufgabeDto dto = ergebnis.get(0);
        assertThat(dto.name()).isEqualTo("Aufgabe");
        assertThat(dto.status()).isEqualTo(AufgabenStatusDto.OFFEN);

    }

    @Test
    void mitgliedAendertStatusAufErledigt() {
        // Arrange
        UUID aufgabeId = aufgabeService.aufgabeAnlegen(LEA, projektId, "Aufgabe", "Beschreibung");
        entityManager.flush();
        entityManager.clear();

        // Act
        aufgabeService.statusAendern(LEA, aufgabeId, AufgabenStatusDto.ERLEDIGT);
        entityManager.flush();
        entityManager.clear();

        // Assert
        List<AufgabeDto> ergebnis = aufgabeService.findeAufgabenImProjekt(LEA, projektId);
        assertThat(ergebnis).hasSize(1);
        AufgabeDto dto = ergebnis.get(0);
        assertThat(dto.status()).isEqualTo(AufgabenStatusDto.ERLEDIGT);
    }

    @Test
    void nichtMitgliedDarfKeineAufgabeAnlegen() {
        // Act & Assert
        assertThatThrownBy(() -> aufgabeService.aufgabeAnlegen(TOM, projektId, "name", "beschreibung"))
                .isInstanceOf(KeineBerechtigungException.class);

    }

    @Test
    void archiviertesProjektNimmtKeineAufgabenAn() {
        // Arrange
        projektService.projektArchivieren(LEA, projektId);
        entityManager.flush();
        entityManager.clear();

        // Act & Assert
        assertThatThrownBy(() -> aufgabeService.aufgabeAnlegen(LEA, projektId, "name", "beschreibung"))
                .isInstanceOf(IllegalStateException.class);

    }

    @Test
    void mitgliedBearbeitetAufgabe() {
        // Arrange
        UUID aufgabeId = aufgabeService.aufgabeAnlegen(LEA, projektId, "Aufgabe", "Beschreibung");
        entityManager.flush();
        entityManager.clear();

        // Act
        aufgabeService.aufgabeBearbeiten(LEA, aufgabeId, "Aufgabe geändert", "Beschreibung geändert", AufgabenStatusDto.OFFEN);
        entityManager.flush();
        entityManager.clear();

        // Assert
        List<AufgabeDto> ergebnis = aufgabeService.findeAufgabenImProjekt(LEA, projektId);
        assertThat(ergebnis).hasSize(1);
        AufgabeDto dto = ergebnis.get(0);
        assertThat(dto.name()).isEqualTo("Aufgabe geändert");
        assertThat(dto.beschreibung()).isEqualTo("Beschreibung geändert");

    }

    @Test
    void mitgliedBearbeitetNameUndStatusZusammen() {
        // Arrange
        UUID aufgabeId = aufgabeService.aufgabeAnlegen(LEA, projektId, "name", "beschreibung");
        entityManager.flush();
        entityManager.clear();

        // Act
        aufgabeService.aufgabeBearbeiten(LEA, aufgabeId, "name geändert", "geändert", AufgabenStatusDto.ERLEDIGT);
        entityManager.flush();
        entityManager.clear();

        // Assert
        List<AufgabeDto> ergebnis = aufgabeService.findeAufgabenImProjekt(LEA, projektId);
        assertThat(ergebnis).hasSize(1);
        AufgabeDto dto = ergebnis.get(0);
        assertThat(dto.name()).isEqualTo("name geändert");
        assertThat(dto.beschreibung()).isEqualTo("geändert");
        assertThat(dto.status()).isEqualTo(AufgabenStatusDto.ERLEDIGT);

    }

    @Test
    void mitgliedSiehtAufgabenAusSeinemProjekt() {
        // Arrange
        UUID aufgabeId = aufgabeService.aufgabeAnlegen(LEA, projektId, "name", "beschreibung");
        aufgabeService.zuweisungSetzen(LEA, aufgabeId, Set.of(LEA));
        entityManager.flush();
        entityManager.clear();

        // Act
        List<MeineAufgabenDto> ergebnis = aufgabeService.findeMeineAufgaben(LEA);

        // Assert
        assertThat(ergebnis).hasSize(1);
        assertThat(ergebnis.get(0).projektName()).isEqualTo("projekt");
    }

    @Test
    void nichtmitgliedSiehtKeineFremdenAufgaben() {
        //Arrange
        aufgabeService.aufgabeAnlegen(LEA, projektId, "name", "beschreibung");
        entityManager.flush();
        entityManager.clear();

        // Act + Assert
        assertThat(aufgabeService.findeMeineAufgaben(TOM)).isEmpty();

    }

    @Test
    void aufgabenArchivierterProjekteWerdenAusgeblendet() {
        // Arrange
        UUID aufgabeId = aufgabeService.aufgabeAnlegen(LEA, projektId, "name", "beschreibung");
        aufgabeService.zuweisungSetzen(LEA, aufgabeId, Set.of(LEA));
        projektService.projektArchivieren(LEA, projektId);
        entityManager.flush();
        entityManager.clear();

        // Act + Assert
        assertThat(aufgabeService.findeMeineAufgaben(LEA)).isEmpty();


    }

    @Test
    void zweiPersonenZuweisen() {
        // Arrange
        mitgliedschaftService.mitgliedHinzufuegen(LEA, projektId, TOM);
        UUID aufgabeId = aufgabeService.aufgabeAnlegen(LEA, projektId, "Testaufgabe", "beschreibung");

        // Act
        aufgabeService.zuweisungSetzen(LEA, aufgabeId, Set.of(TOM, LEA));
        entityManager.flush();
        entityManager.clear();

        // Assert
        Aufgabe aufgabe = aufgabeRepository.findById(aufgabeId).orElseThrow();
        assertThat(zuweisungRepository.findByAufgabe(aufgabe)).hasSize(2);

    }

    @Test
    void personEntfernen() {
        // Arrange
        mitgliedschaftService.mitgliedHinzufuegen(LEA, projektId, TOM);
        UUID aufgabeId = aufgabeService.aufgabeAnlegen(LEA, projektId, "Testaufgabe", "beschreibung");
        aufgabeService.zuweisungSetzen(LEA, aufgabeId, Set.of(LEA, TOM));
        entityManager.flush();
        entityManager.clear();

        // Act
        aufgabeService.zuweisungSetzen(LEA, aufgabeId, Set.of(TOM));
        entityManager.flush();
        entityManager.clear();

        // Assert
        Aufgabe aufgabe = aufgabeRepository.findById(aufgabeId).orElseThrow();
        List<Zuweisung> zuweisungen = zuweisungRepository.findByAufgabe(aufgabe);
        assertThat(zuweisungen).hasSize(1);
        assertThat(zuweisungen.get(0).getBenutzerkonto().getEmail()).isEqualTo(TOM);

    }

    @Test
    void bleibendeBehaltenZeitpunkt() {
        // Arrange
        mitgliedschaftService.mitgliedHinzufuegen(LEA, projektId, TOM);
        UUID aufgabeId = aufgabeService.aufgabeAnlegen(LEA, projektId, "Testaufgabe", "beschreibung");
        aufgabeService.zuweisungSetzen(LEA, aufgabeId, Set.of(TOM));
        entityManager.flush();
        entityManager.clear();

        Aufgabe aufgabe = aufgabeRepository.findById(aufgabeId).orElseThrow();
        Instant vorher = zuweisungRepository.findByAufgabe(aufgabe).get(0).getZugewiesenAm();

        // Act
        aufgabeService.zuweisungSetzen(LEA, aufgabeId, Set.of(LEA, TOM));
        entityManager.flush();
        entityManager.clear();

        // Assert
        aufgabe = aufgabeRepository.findById(aufgabeId).orElseThrow();
        Zuweisung tom = zuweisungRepository.findByAufgabe(aufgabe).stream()
                .filter(z -> z.getBenutzerkonto().getEmail().equals(TOM))
                .findFirst()
                .orElseThrow();
        assertThat(tom.getZugewiesenAm()).isEqualTo(vorher);

    }

    @Test
    void nichtmitgliedAlsZielAbgelehnt() {
        // Arrange
        UUID aufgabeId = aufgabeService.aufgabeAnlegen(LEA, projektId, "Testaufgabe", "beschreibung");

        // Act + Assert
        assertThatThrownBy(() -> aufgabeService.zuweisungSetzen(LEA, aufgabeId, Set.of(TOM)))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("kein Mitglied");

    }

    @Test
    void archiviertesProjektAbgelehnt() {
        // Arrange
        UUID aufgabeId = aufgabeService.aufgabeAnlegen(LEA, projektId, "Testaufgabe", "beschreibung");
        projektService.projektArchivieren(LEA, projektId);

        // Act + Assert
        assertThatThrownBy(() -> aufgabeService.zuweisungSetzen(LEA, aufgabeId, Set.of(LEA)))
                .isInstanceOf(IllegalStateException.class)
                .hasMessageContaining("Archiviert");

    }

    @Test
    void ohneZuweisungSiehtNichts() {
        // Arrange
        aufgabeService.aufgabeAnlegen(LEA, projektId, "name", "beschreibung");
        entityManager.flush();
        entityManager.clear();

        // Act + Assert
        assertThat(aufgabeService.findeMeineAufgaben(LEA)).isEmpty();
    }

}



