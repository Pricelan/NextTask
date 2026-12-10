package io.github.pricelan.nexttask.repository;


import io.github.pricelan.nexttask.TestcontainersConfiguration;
import io.github.pricelan.nexttask.domain.Benutzerkonto;
import io.github.pricelan.nexttask.domain.Mandant;
import io.github.pricelan.nexttask.domain.Systemrolle;
import jakarta.persistence.EntityManager;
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
class BenutzerkontoRepositoryTest {


    @Autowired
    private MandantRepository mandantRepository;
    @Autowired
    private BenutzerkontoRepository benutzerkontoRepository;
    @Autowired
    private EntityManager entityManager;

    @Test
    void findetKontoPerEmailOhneGrossKleinschreibung() {
        // Arrange
        Mandant mandantA = mandantRepository.saveAndFlush(new Mandant("Testmandant"));
        benutzerkontoRepository.saveAndFlush(new Benutzerkonto(mandantA, Systemrolle.PROJEKTLEITUNG, "Max.Muster@firma.de", "hash", "Max Muster"));

        // Act + Assert
        assertThat(benutzerkontoRepository.findByEmailIgnoreCase("MAX.MUSTER@FIRMA.DE"))
                .isPresent()
                .get()
                .extracting(Benutzerkonto::getBenutzername)
                .isEqualTo("Max Muster");
    }

    @Test
    void speichertBenutzerkontoUndLaedtEsWieder() {
        // Arrange
        Mandant mandantA = mandantRepository.saveAndFlush(new Mandant("Testmandant"));
        Benutzerkonto gespeichert = benutzerkontoRepository.saveAndFlush(new Benutzerkonto(mandantA, Systemrolle.PROJEKTLEITUNG, "Max.Muster@firma.de", "hash", "Max Muster"));
        entityManager.clear();

        // Act
        Benutzerkonto geladen = benutzerkontoRepository.findById(gespeichert.getId()).orElseThrow();

        // Assert
        assertThat(geladen.getBenutzername()).isEqualTo("Max Muster");
        assertThat(geladen.getSystemrolle()).isEqualTo(Systemrolle.PROJEKTLEITUNG);


    }

    @Test
    void verhindertGleicheEmailUnabhaengigVonMandantUndSchreibweise() {
        // Arrange
        Mandant mandantA = mandantRepository.saveAndFlush(new Mandant("Testmandant"));
        Mandant mandantB = mandantRepository.saveAndFlush(new Mandant("TestmandantB"));
        benutzerkontoRepository.saveAndFlush(new Benutzerkonto(mandantA, Systemrolle.PROJEKTLEITUNG, "MAX.MUSTER@FIRMA.DE", "hash", "Max Muster"));


        // Act + Assert
        assertThatThrownBy(() -> benutzerkontoRepository.saveAndFlush(
                new Benutzerkonto(mandantB, Systemrolle.PROJEKTLEITUNG, "Max.Muster@firma.de", "hash", "Max Muster")))
                .isInstanceOf(DataIntegrityViolationException.class);

    }

    @Test
    void erlaubtGleichenBenutzername() {
        // Arrange
        Mandant mandantA = mandantRepository.saveAndFlush(new Mandant("Testmandant"));

        // Act
        Benutzerkonto kontoA = benutzerkontoRepository.saveAndFlush(
                new Benutzerkonto(mandantA, Systemrolle.PROJEKTLEITUNG, "MAX.MUSTER@FIRMA.DE", "hash", "Max Muster"));
        Benutzerkonto kontoB = benutzerkontoRepository.saveAndFlush(
                new Benutzerkonto(mandantA, Systemrolle.PROJEKTLEITUNG, "max@firma.de", "hash", "Max Muster"));

        // Assert
        assertThat(benutzerkontoRepository.findAll())
                .extracting(Benutzerkonto::getId)
                .contains(kontoA.getId(), kontoB.getId());
    }

}
