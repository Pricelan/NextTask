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
        Projekt gespeichert = projektRepository.saveAndFlush(new Projekt(mandantA, "Digitalisierung", "Priceland Digital", "Textbeschreibung"));
        entityManager.clear();
        Projekt geladen = projektRepository.findById(gespeichert.getId()).orElseThrow();

        // Assert
        assertThat(geladen.getName()).isEqualTo("Digitalisierung");
        assertThat(geladen.getKunde()).isEqualTo("Priceland Digital");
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
        Mandant mandantA = mandantRepository.saveAndFlush(new Mandant("Priceland Digital"));

        // Act
        projektRepository.saveAndFlush(new Projekt(mandantA, "Digitalisierung", "Priceland Digital", "Textbeschreibung"));
        projektRepository.saveAndFlush(new Projekt(mandantA, "Digitalisierung", "Priceland Digital", "Textbeschreibung"));

        // Assert
        assertThat(projektRepository.findAll()).hasSize(2);
    }

    @Test
    void archiviertProjekt() {
        // Arrange
        Mandant mandantA = mandantRepository.saveAndFlush(new Mandant("Priceland Digital"));
        Projekt projekt = projektRepository.saveAndFlush(new Projekt(mandantA, "Digitalisierung", "Priceland Digital", "Textbeschreibung"));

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


