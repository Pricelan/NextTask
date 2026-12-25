package io.github.pricelan.nexttask.repository;

import io.github.pricelan.nexttask.TestcontainersConfiguration;
import io.github.pricelan.nexttask.domain.*;
import io.github.pricelan.nexttask.service.MitgliedschaftService;
import jakarta.persistence.EntityManager;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.transaction.annotation.Transactional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;


@SpringBootTest
@Import(TestcontainersConfiguration.class)
@Transactional
class MitgliedschaftRepositoryTest {

    private Benutzerkonto benutzer;
    private Projekt projekt;
    private Projektrolle projektleitung;
    private Projektrolle mitarbeitende;
    private Mandant mandant;
    @Autowired
    private MandantRepository mandantRepository;
    @Autowired
    private BenutzerkontoRepository benutzerkontoRepository;
    @Autowired
    private ProjektRepository projektRepository;
    @Autowired
    private ProjektrolleRepository projektrolleRepository;
    @Autowired
    private MitgliedschaftRepository mitgliedschaftRepository;
    @Autowired
    private EntityManager entityManager;
    @Autowired
    private MitgliedschaftService mitgliedschaftService;

    @BeforeEach
    void datenAnlegen() {
        mandant = mandantRepository.saveAndFlush(new Mandant("Testmandant"));
        benutzer = benutzerkontoRepository.saveAndFlush(new Benutzerkonto(mandant, Systemrolle.MITARBEITENDE, "max.muster@firma.de", "hash", "Max Muster"));
        projekt = projektRepository.saveAndFlush(new Projekt(mandant, "Projekt x", null, null));
        projektleitung = projektrolleRepository.saveAndFlush(new Projektrolle(mandant, "Projektleitung"));
        mitarbeitende = projektrolleRepository.saveAndFlush(new Projektrolle(mandant, "Mitarbeitende"));
    }

    @Test
    void speichertMitgliedschaftUndLaedtSieWieder() {
        // Act
        Mitgliedschaft gespeichert = mitgliedschaftRepository.saveAndFlush(new Mitgliedschaft(projekt, benutzer, mitarbeitende));
        entityManager.clear();
        Mitgliedschaft geladen = mitgliedschaftRepository.findById(gespeichert.getId()).orElseThrow();
        // Assert
        assertThat(geladen.getProjektrolle().getName()).isEqualTo("Mitarbeitende");
        assertThat(geladen.getBenutzerkonto().getId()).isEqualTo(benutzer.getId());
        assertThat(geladen.getProjekt().getId()).isEqualTo(projekt.getId());

    }

    @Test
    void verhindertDoppelteMitgliedschaftImSelbenProjekt() {
        // Arrange
        mitgliedschaftRepository.saveAndFlush(new Mitgliedschaft(projekt, benutzer, mitarbeitende));

        //Act + Assert
        assertThatThrownBy(() -> mitgliedschaftRepository.saveAndFlush(new Mitgliedschaft(projekt, benutzer, mitarbeitende)))
                .isInstanceOf(DataIntegrityViolationException.class);

    }

    @Test
    void erlaubtMitgliedschaftInMehrerenProjekten() {
        // Arrange
        Projekt projektB = projektRepository.saveAndFlush(new Projekt(projekt.getMandant(), "Project Y", null, null));

        // Act
        Mitgliedschaft mitgliedschaftA = mitgliedschaftRepository.saveAndFlush(new Mitgliedschaft(projekt, benutzer, mitarbeitende));
        Mitgliedschaft mitgliedschaftB = mitgliedschaftRepository.saveAndFlush(new Mitgliedschaft(projektB, benutzer, mitarbeitende));

        // Assert
        assertThat(mitgliedschaftRepository.findAll())
                .extracting(Mitgliedschaft::getId)
                .contains(mitgliedschaftA.getId(), mitgliedschaftB.getId());
    }

    @Test
    void wechseltProjektrolle() {
        // Arrange
        Mitgliedschaft gewechselt = mitgliedschaftRepository.saveAndFlush(new Mitgliedschaft(projekt, benutzer, mitarbeitende));

        // Act
        gewechselt.setProjektrolle(projektleitung);
        mitgliedschaftRepository.saveAndFlush(gewechselt);
        entityManager.clear();
        Mitgliedschaft geladen = mitgliedschaftRepository.findById(gewechselt.getId()).orElseThrow();

        // Assert
        assertThat(geladen.getProjektrolle().getName()).isEqualTo("Projektleitung");

    }



}
