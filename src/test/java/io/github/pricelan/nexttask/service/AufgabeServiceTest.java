package io.github.pricelan.nexttask.service;


import io.github.pricelan.nexttask.TestcontainersConfiguration;
import io.github.pricelan.nexttask.domain.Benutzerkonto;
import io.github.pricelan.nexttask.domain.Mandant;
import io.github.pricelan.nexttask.domain.Projektrolle;
import io.github.pricelan.nexttask.domain.Systemrolle;
import io.github.pricelan.nexttask.repository.BenutzerkontoRepository;
import io.github.pricelan.nexttask.repository.MandantRepository;
import io.github.pricelan.nexttask.repository.ProjektRepository;
import io.github.pricelan.nexttask.repository.ProjektrolleRepository;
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

import java.util.List;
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

    private static final String LEA = "Lea.leitung@priceland.example";
    private static final String TOM = "Tom.team@priceland.example";
    private UUID projektId;
    @Autowired
    private ProjektRepository projektRepository;

    @BeforeEach
    void vorbereiten() {
        Mandant mandant = mandantRepository.saveAndFlush(new Mandant("Testmandant"));
        Projektrolle leitung = projektrolleRepository.saveAndFlush(new Projektrolle(mandant, "Projektleitung"));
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
        aufgabeService.aufgabeAnlegen(LEA, projektId, "name", "beschreibung");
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
        aufgabeService.aufgabeAnlegen(LEA, projektId, "name", "beschreibung");
        projektService.projektArchivieren(LEA, projektId);
        entityManager.flush();
        entityManager.clear();

        // Act + Assert
        assertThat(aufgabeService.findeMeineAufgaben(LEA)).isEmpty();


    }


}
