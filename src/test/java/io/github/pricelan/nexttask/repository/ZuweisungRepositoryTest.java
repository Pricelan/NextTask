package io.github.pricelan.nexttask.repository;

import io.github.pricelan.nexttask.TestcontainersConfiguration;
import io.github.pricelan.nexttask.domain.*;
import jakarta.persistence.EntityManager;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.transaction.annotation.Transactional;

import static org.assertj.core.api.AssertionsForClassTypes.assertThat;
import static org.assertj.core.api.AssertionsForClassTypes.assertThatThrownBy;

@SpringBootTest
@Import(TestcontainersConfiguration.class)
@Transactional
public class ZuweisungRepositoryTest {

    @Autowired
    private AufgabeRepository aufgabeRepository;
    @Autowired
    private ProjektRepository projektRepository;
    @Autowired
    private MandantRepository mandantRepository;
    @Autowired
    private BenutzerkontoRepository benutzerkontoRepository;
    @Autowired
    private ZuweisungRepository zuweisungRepository;
    @Autowired
    private EntityManager entityManager;

    private Mandant mandant;
    private Projekt projekt;
    private Benutzerkonto marc;
    private Benutzerkonto annika;
    private Aufgabe aufgabe;


    @BeforeEach
    void datenAnlegen() {
        mandant = mandantRepository.saveAndFlush(new Mandant("Priceland Digital"));
        projekt = projektRepository.saveAndFlush(new Projekt(mandant, "Projekt x", null, null));
        marc = benutzerkontoRepository.saveAndFlush(new Benutzerkonto(mandant, Systemrolle.MITARBEITENDE, "test@test.de", "hash", "Marc Test"));
        annika = benutzerkontoRepository.saveAndFlush(new Benutzerkonto(mandant, Systemrolle.MITARBEITENDE, "test2@test.de", "hash", "Annika Test"));
        aufgabe = aufgabeRepository.saveAndFlush(new Aufgabe(projekt, "aufgabe", null));

    }


    @Test
    void speichertZuweisungUndLaedtSieWieder() {
        // Arrange
        Zuweisung zuweisung = zuweisungRepository.saveAndFlush((new Zuweisung(marc, aufgabe)));

        // Act
        entityManager.clear();
        Zuweisung geladen = zuweisungRepository.findById(zuweisung.getId()).orElseThrow();

        // Assert
        assertThat(geladen.getBenutzerkonto().getId()).isEqualTo(marc.getId());
        assertThat(geladen.getAufgabe().getId()).isEqualTo(aufgabe.getId());
        assertThat(geladen.getZugewiesenAm()).isNotNull();

    }

    @Test
    void verhindertDoppelteZuweisungBeimGleichenBenutzer() {
        // Arrange
        zuweisungRepository.saveAndFlush((new Zuweisung(marc, aufgabe)));

        // Act + Assert
        assertThatThrownBy(() -> zuweisungRepository.saveAndFlush(new Zuweisung(marc, aufgabe)))
                .isInstanceOf(DataIntegrityViolationException.class);

    }

}
