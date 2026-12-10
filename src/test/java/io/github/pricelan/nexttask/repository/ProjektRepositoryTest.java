package io.github.pricelan.nexttask.repository;

import io.github.pricelan.nexttask.TestcontainersConfiguration;
import io.github.pricelan.nexttask.domain.Mandant;
import io.github.pricelan.nexttask.domain.Projekt;
import jakarta.persistence.EntityManager;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest
@Import(TestcontainersConfiguration.class)
@Transactional
class ProjektRepositoryTest {


    @Autowired
    private MandantRepository mandantRepository;
    @Autowired
    private ProjektRepository projektRepository;
    @Autowired
    private EntityManager entityManager;

    @Test
    void speichertProjektUndLaedtEsWieder() {

        // Arrange
        Mandant mandantA = mandantRepository.saveAndFlush(new Mandant("MandantA"));
        // Act
        Projekt gespeichert = projektRepository.saveAndFlush(new Projekt(mandantA, "Digitalisierung", "Testmandant", "Textbeschreibung"));
        entityManager.clear();
        Projekt geladen = projektRepository.findById(gespeichert.getId()).orElseThrow();

        // Assert
        assertThat(geladen.getName()).isEqualTo("Digitalisierung");
        assertThat(geladen.getKunde()).isEqualTo("Testmandant");
        assertThat(geladen.getBeschreibung()).isEqualTo("Textbeschreibung");

    }

    @Test
    void speichertProjektOhneKundeUndBeschreibung() {
        // Arrange
        Mandant mandantA = mandantRepository.saveAndFlush(new Mandant("MandantA"));
        // Act
        Projekt gespeichert = projektRepository.saveAndFlush(new Projekt(mandantA, "Digitalisierung", null, null));
        entityManager.clear();
        Projekt geladen = projektRepository.findById(gespeichert.getId()).orElseThrow();

        // Assert
        assertThat(geladen.getName()).isEqualTo("Digitalisierung");
        assertThat(geladen.getKunde()).isNull();
        assertThat(geladen.getBeschreibung()).isNull();

    }

    @Test
    void erlaubtGleichenProjektnamenBeimSelbenMandanten() {
        // Arrange
        Mandant mandantA = mandantRepository.saveAndFlush(new Mandant("Testmandant"));

        // Act
        Projekt projektA = projektRepository.saveAndFlush(new Projekt(mandantA, "Digitalisierung", "Testmandant", "Textbeschreibung"));
        Projekt projektB = projektRepository.saveAndFlush(new Projekt(mandantA, "Digitalisierung", "Testmandant", "Textbeschreibung"));

        // Assert
        assertThat(projektRepository.findAll())
                .extracting(Projekt::getId)
                .contains(projektA.getId(), projektB.getId());
    }

    @Test
    void archiviertProjekt() {
        // Arrange
        Mandant mandantA = mandantRepository.saveAndFlush(new Mandant("Testmandant"));
        Projekt projekt = projektRepository.saveAndFlush(new Projekt(mandantA, "Digitalisierung", "Testmandant", "Textbeschreibung"));

        assertThat(projekt.isArchiviert()).isFalse();

        // Act
        projekt.archivieren();
        projektRepository.saveAndFlush(projekt);
        entityManager.clear();
        Projekt geladen = projektRepository.findById(projekt.getId()).orElseThrow();

        // Assert
        assertThat(geladen.isArchiviert()).isTrue();
        assertThat(geladen.getArchiviertAm()).isBeforeOrEqualTo(Instant.now());

    }
}


