package io.github.pricelan.nexttask.service;

import io.github.pricelan.nexttask.TestcontainersConfiguration;
import io.github.pricelan.nexttask.domain.*;
import io.github.pricelan.nexttask.repository.*;
import io.github.pricelan.nexttask.service.dto.ProjektDetailDto;
import io.github.pricelan.nexttask.service.dto.ProjektUebersichtDto;
import jakarta.persistence.EntityManager;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

@SpringBootTest
@Import(TestcontainersConfiguration.class)
@Transactional
class ProjektServiceTest {


    private static final String LEA = "lea.leitung@priceland.example";
    private static final String TOM = "tom.team@priceland.example";

    @Autowired
    private ProjektRepository projektRepository;
    @Autowired
    private BenutzerkontoRepository benutzerkontoRepository;
    @Autowired
    private EntityManager entityManager;
    @Autowired
    private ProjektService projektService;
    @Autowired
    private MandantRepository mandantRepository;
    @Autowired
    private MitgliedschaftRepository mitgliedschaftRepository;
    @Autowired
    private AufgabeRepository aufgabeRepository;
    @Autowired
    private ProjektrolleRepository projektrolleRepository;

    @Test
    void zeigtAktivesProjektMitFortschrittUndProjektleitung() {
        // Arrange
        Mandant mandant = mandantRepository.saveAndFlush(new Mandant("Testmandant"));
        Benutzerkonto benutzer1 = benutzerkontoRepository.saveAndFlush(new Benutzerkonto(mandant, Systemrolle.PROJEKTLEITUNG, LEA, "hash", "Lea Leitung"));
        Benutzerkonto benutzer2 = benutzerkontoRepository.saveAndFlush(new Benutzerkonto(mandant, Systemrolle.MITARBEITENDE, TOM, "hash", "TOM Team"));

        Projekt projekt = projektRepository.saveAndFlush(new Projekt(mandant, "Projekt", null, null));
        Projektrolle leitung = projektrolleRepository.saveAndFlush(new Projektrolle(mandant, "Projektleitung"));
        Projektrolle mitarbeiter = projektrolleRepository.saveAndFlush(new Projektrolle(mandant, "Mitarbeitende"));
        Mitgliedschaft mitgliedschaft1 = mitgliedschaftRepository.saveAndFlush(new Mitgliedschaft(projekt, benutzer1, leitung));
        Mitgliedschaft mitgliedschaft2 = mitgliedschaftRepository.saveAndFlush(new Mitgliedschaft(projekt, benutzer2, mitarbeiter));

        Aufgabe aufgabe1 = aufgabeRepository.saveAndFlush(new Aufgabe(projekt, "Aufgabe1", "Beschreibung1"));
        Aufgabe aufgabe2 = aufgabeRepository.saveAndFlush(new Aufgabe(projekt, "Aufgabe2", "Beschreibung2"));
        Aufgabe aufgabe3 = aufgabeRepository.saveAndFlush(new Aufgabe(projekt, "Aufgabe3", "Beschreibung3"));
        Aufgabe aufgabe4 = aufgabeRepository.saveAndFlush(new Aufgabe(projekt, "Aufgabe4", "Beschreibung4"));
        aufgabe4.setAufgabenStatus(AufgabenStatus.ERLEDIGT);
        entityManager.flush();
        entityManager.clear();

        // Act
        List<ProjektUebersichtDto> ergebnis = projektService.findeMeineAktivenProjekte(TOM);

        // Assert

        assertThat(ergebnis).hasSize(1);
        ProjektUebersichtDto dto = ergebnis.get(0);
        assertThat(dto.name()).isEqualTo("Projekt");
        assertThat(dto.projektleitung()).isEqualTo("Lea Leitung");
        assertThat(dto.fortschritt()).isEqualTo(25);
        assertThat(dto.offeneAufgaben()).isEqualTo(3L);

    }

    @Test
    void fortschrittWirdKaufmaenischGerundet() {
        // Arrange
        Mandant mandant = mandantRepository.saveAndFlush(new Mandant("Testmandant"));
        Benutzerkonto benutzer1 = benutzerkontoRepository.saveAndFlush(new Benutzerkonto(mandant, Systemrolle.PROJEKTLEITUNG, LEA, "hash", "Lea Leitung"));
        Benutzerkonto benutzer2 = benutzerkontoRepository.saveAndFlush(new Benutzerkonto(mandant, Systemrolle.MITARBEITENDE, TOM, "hash", "TOM Team"));

        Projekt projekt = projektRepository.saveAndFlush(new Projekt(mandant, "Projekt", null, null));
        Projektrolle leitung = projektrolleRepository.saveAndFlush(new Projektrolle(mandant, "Projektleitung"));
        Projektrolle mitarbeiter = projektrolleRepository.saveAndFlush(new Projektrolle(mandant, "Mitarbeitende"));
        Mitgliedschaft mitgliedschaft1 = mitgliedschaftRepository.saveAndFlush(new Mitgliedschaft(projekt, benutzer1, leitung));
        Mitgliedschaft mitgliedschaft2 = mitgliedschaftRepository.saveAndFlush(new Mitgliedschaft(projekt, benutzer2, mitarbeiter));

        Aufgabe aufgabe1 = aufgabeRepository.saveAndFlush(new Aufgabe(projekt, "Aufgabe1", "Beschreibung1"));
        Aufgabe aufgabe2 = aufgabeRepository.saveAndFlush(new Aufgabe(projekt, "Aufgabe2", "Beschreibung2"));
        Aufgabe aufgabe3 = aufgabeRepository.saveAndFlush(new Aufgabe(projekt, "Aufgabe3", "Beschreibung3"));
        aufgabe2.setAufgabenStatus(AufgabenStatus.ERLEDIGT);
        aufgabe3.setAufgabenStatus(AufgabenStatus.ERLEDIGT);
        entityManager.flush();
        entityManager.clear();

        // Act
        List<ProjektUebersichtDto> ergebnis = projektService.findeMeineAktivenProjekte(TOM);

        // Assert

        assertThat(ergebnis).hasSize(1);
        ProjektUebersichtDto dto = ergebnis.get(0);
        assertThat(dto.fortschritt()).isEqualTo(67);
        assertThat(dto.offeneAufgaben()).isEqualTo(1L);

    }

    @Test
    void archiviertesProjektErscheintNicht() {
        // Arrange
        Mandant mandant = mandantRepository.saveAndFlush(new Mandant("Testmandant"));
        Benutzerkonto benutzer = benutzerkontoRepository.saveAndFlush(new Benutzerkonto(mandant, Systemrolle.PROJEKTLEITUNG, LEA, "hash", "Lea Leitung"));
        Projekt projekt = projektRepository.saveAndFlush(new Projekt(mandant, "Projekt", null, null));
        Projektrolle leitung = projektrolleRepository.saveAndFlush(new Projektrolle(mandant, "Projektleitung"));
        Mitgliedschaft mitgliedschaft1 = mitgliedschaftRepository.saveAndFlush(new Mitgliedschaft(projekt, benutzer, leitung));
        projekt.archivieren();
        entityManager.flush();
        entityManager.clear();

        // Act
        List<ProjektUebersichtDto> ergebnis = projektService.findeMeineAktivenProjekte(LEA);

        // Assert
        assertThat(ergebnis).isEmpty();

    }

    @Test
    void projektOhneAufgabenHatNullProzentFortschritt() {
        // Arrange
        Mandant mandant = mandantRepository.saveAndFlush(new Mandant("Testmandant"));
        Benutzerkonto benutzer = benutzerkontoRepository.saveAndFlush(new Benutzerkonto(mandant, Systemrolle.PROJEKTLEITUNG, LEA, "hash", "Lea Leitung"));
        Projekt projekt = projektRepository.saveAndFlush(new Projekt(mandant, "Projekt", null, null));
        Projektrolle leitung = projektrolleRepository.saveAndFlush(new Projektrolle(mandant, "Projektleitung"));
        Mitgliedschaft mitgliedschaft1 = mitgliedschaftRepository.saveAndFlush(new Mitgliedschaft(projekt, benutzer, leitung));
        entityManager.flush();
        entityManager.clear();

        // Act
        List<ProjektUebersichtDto> ergebnis = projektService.findeMeineAktivenProjekte(LEA);


        // Assert
        assertThat(ergebnis).hasSize(1);
        ProjektUebersichtDto dto = ergebnis.get(0);
        assertThat(dto.fortschritt()).isEqualTo(0);
        assertThat(dto.offeneAufgaben()).isEqualTo(0);

    }

    @Test
    void zeigtNurProjekteMitMitgliedschaft() {
        // Arrange
        Mandant mandant = mandantRepository.saveAndFlush(new Mandant("Testmandant"));
        Benutzerkonto benutzer = benutzerkontoRepository.saveAndFlush(new Benutzerkonto(mandant, Systemrolle.MITARBEITENDE, TOM, "hash", "TOM Team"));
        Projektrolle mitarbeiter = projektrolleRepository.saveAndFlush(new Projektrolle(mandant, "Mitarbeitende"));
        Projekt projektA = projektRepository.saveAndFlush(new Projekt(mandant, "ProjektA", null, null));
        Projekt projektB = projektRepository.saveAndFlush(new Projekt(mandant, "ProjektB", null, null));
        Mitgliedschaft mitgliedschaft = mitgliedschaftRepository.saveAndFlush(new Mitgliedschaft(projektA, benutzer, mitarbeiter));
        entityManager.flush();
        entityManager.clear();

        // Act
        List<ProjektUebersichtDto> ergebnis = projektService.findeMeineAktivenProjekte(TOM);

        // Assert
        assertThat(ergebnis).hasSize(1);
        ProjektUebersichtDto dto = ergebnis.get(0);
        assertThat(dto.name()).isEqualTo("ProjektA");
    }

    @Test
    void projektleitungLegtProjektAnUndWirdMitglied() {
        // Arrange
        Mandant mandant = mandantRepository.saveAndFlush(new Mandant("Testmandant"));
        Benutzerkonto benutzer = benutzerkontoRepository.saveAndFlush(new Benutzerkonto(mandant, Systemrolle.PROJEKTLEITUNG, LEA, "hash", "Lea Leitung"));
        Projektrolle leitung = projektrolleRepository.saveAndFlush(new Projektrolle(mandant, "Projektleitung"));
        entityManager.flush();
        entityManager.clear();

        // Act
        projektService.projektAnlegen(LEA, "Projekt", "Testkunde", "Beschreibung");
        entityManager.flush();
        entityManager.clear();
        List<ProjektUebersichtDto> ergebnis = projektService.findeMeineAktivenProjekte(LEA);

        // Assert
        assertThat(ergebnis).hasSize(1);
        ProjektUebersichtDto dto = ergebnis.get(0);
        assertThat(dto.name()).isEqualTo("Projekt");
        assertThat(dto.projektleitung()).isEqualTo("Lea Leitung");

    }

    @Test
    void mitarbeitenderDarfKeinProjektAnlegen() {
        // Arrange
        Mandant mandant = mandantRepository.saveAndFlush(new Mandant("Testmandant"));
        Benutzerkonto benutzer = benutzerkontoRepository.saveAndFlush(new Benutzerkonto(mandant, Systemrolle.MITARBEITENDE, TOM, "hash", "TOM Team"));
        entityManager.flush();
        entityManager.clear();

        // Act & Assert
        assertThatThrownBy(() -> projektService.projektAnlegen(TOM, "Projekt", "Testkunde", "Beschreibung")).isInstanceOf(KeineBerechtigungException.class);

    }

    @Test
    void fremdeProjektleitungDarfNichtArchivieren() {
        // Arrange
        Mandant mandant = mandantRepository.saveAndFlush(new Mandant("Testmandant"));
        Projektrolle leitung = projektrolleRepository.saveAndFlush(new Projektrolle(mandant, "Projektleitung"));
        Benutzerkonto benutzerA = benutzerkontoRepository.saveAndFlush(new Benutzerkonto(mandant, Systemrolle.PROJEKTLEITUNG, LEA, "hash", "Lea Leitung"));
        Benutzerkonto benutzerB = benutzerkontoRepository.saveAndFlush(new Benutzerkonto(mandant, Systemrolle.PROJEKTLEITUNG, "PAUL.LEITUNG@PRICELAND.EXAMPLE", "hash", "Paul Leitung"));
        entityManager.flush();
        entityManager.clear();
        UUID projektId = projektService.projektAnlegen(LEA, "Projekt", "Testkunde", "Beschreibung");
        entityManager.flush();
        entityManager.clear();

        // Act & Assert
        assertThatThrownBy(() -> projektService.projektArchivieren("Paul.Leitung@priceland.example", projektId))
                .isInstanceOf(KeineBerechtigungException.class);

    }

    @Test
    void archiviertesProjektErscheintNurImArchivFilter() {
        // Arrange
        Mandant mandant = mandantRepository.saveAndFlush(new Mandant("Testmandant"));
        projektrolleRepository.saveAndFlush(new Projektrolle(mandant, "Projektleitung"));
        benutzerkontoRepository.saveAndFlush(new Benutzerkonto(mandant, Systemrolle.PROJEKTLEITUNG, LEA, "hash", "Lea Leitung"));
        UUID projektId = projektService.projektAnlegen(LEA, "Projekt", "Testkunde", "Beschreibung");
        projektService.projektArchivieren(LEA, projektId);
        entityManager.flush();
        entityManager.clear();

        // Act
        List<ProjektUebersichtDto> archiv = projektService.findeMeineProjekte(LEA, true);
        List<ProjektUebersichtDto> aktiv = projektService.findeMeineAktivenProjekte(LEA);

        // Assert
        assertThat(archiv).extracting(ProjektUebersichtDto::id).contains(projektId);
        assertThat(aktiv).extracting(ProjektUebersichtDto::id).doesNotContain(projektId);

    }

    @Test
    void leitungBearbeitetProjekt() {
        // Arrange
        Mandant mandant = mandantRepository.saveAndFlush(new Mandant("Testmandant"));
        projektrolleRepository.saveAndFlush(new Projektrolle(mandant, "Projektleitung"));
        benutzerkontoRepository.saveAndFlush(new Benutzerkonto(mandant, Systemrolle.PROJEKTLEITUNG, LEA, "hash", "Lea Leitung"));
        UUID projektId = projektService.projektAnlegen(LEA, "Projekt", "Testkunde", "Beschreibung");
        entityManager.flush();
        entityManager.clear();

        // Act
        projektService.projektBearbeiten(LEA, projektId, "ÄnderungProjektname", "ÄnderungTestkunde", "ÄnderungBeschreibung");
        entityManager.flush();
        entityManager.clear();

        // Assert
        Projekt projekt = projektRepository.findById(projektId).orElseThrow();
        assertThat(projekt.getName()).isEqualTo("ÄnderungProjektname");
        assertThat(projekt.getBeschreibung()).isEqualTo("ÄnderungBeschreibung");
        assertThat(projekt.getKunde()).isEqualTo("ÄnderungTestkunde");

    }

    @Test
    void archiviertesProjektKannNichtBearbeitetWerden() {
        // Arrange
        Mandant mandant = mandantRepository.saveAndFlush(new Mandant("Testmandant"));
        projektrolleRepository.saveAndFlush(new Projektrolle(mandant, "Projektleitung"));
        benutzerkontoRepository.saveAndFlush(new Benutzerkonto(mandant, Systemrolle.PROJEKTLEITUNG, LEA, "hash", "Lea Leitung"));
        UUID projektId = projektService.projektAnlegen(LEA, "Projekt", "Testkunde", "Beschreibung");
        projektService.projektArchivieren(LEA, projektId);
        entityManager.flush();
        entityManager.clear();

        // Act & Assert
        assertThatThrownBy(() -> projektService.projektBearbeiten(LEA, projektId, "ÄnderungProjekt", "ÄnderungKunde", "ÄnderungBeschreibung"))
                .isInstanceOf(IllegalStateException.class);


    }

    @Test
    void mitgliedSiehtProjektdetails() {
        // Arrange
        Mandant mandant = mandantRepository.saveAndFlush(new Mandant("Testmandant"));
        projektrolleRepository.saveAndFlush(new Projektrolle(mandant, "Projektleitung"));
        benutzerkontoRepository.saveAndFlush(new Benutzerkonto(mandant, Systemrolle.PROJEKTLEITUNG, LEA, "hash", "Lea Leitung"));
        UUID projektId = projektService.projektAnlegen(LEA, "Projekt", "Testkunde", "Beschreibung");
        entityManager.flush();
        entityManager.clear();

        // Act
        ProjektDetailDto dto = projektService.findeProjekt(LEA, projektId);

        // Assert
        assertThat(dto.name()).isEqualTo("Projekt");
        assertThat(dto.kunde()).isEqualTo("Testkunde");
        assertThat(dto.beschreibung()).isEqualTo("Beschreibung");
        assertThat(dto.archiviert()).isFalse();
        assertThat(dto.istLeitung()).isTrue();
        assertThat(dto.projektleitung()).isEqualTo("Lea Leitung");
    }

    @Test
    void nichtMitgliedSiehtProjektNicht() {
        // Arrange
        Mandant mandant = mandantRepository.saveAndFlush(new Mandant("Testmandant"));
        projektrolleRepository.saveAndFlush(new Projektrolle(mandant, "Projektleitung"));
        benutzerkontoRepository.saveAndFlush(new Benutzerkonto(mandant, Systemrolle.PROJEKTLEITUNG, LEA, "hash", "Lea Leitung"));
        benutzerkontoRepository.saveAndFlush(new Benutzerkonto(mandant, Systemrolle.MITARBEITENDE, TOM, "hash", "Tom Team"));
        UUID projektId = projektService.projektAnlegen(LEA, "Projekt", "Testkunde", "Beschreibung");
        entityManager.flush();
        entityManager.clear();

        // Act + Assert
        assertThatThrownBy(() -> projektService.findeProjekt(TOM, projektId))
                .isInstanceOf(KeineBerechtigungException.class);


    }

}
