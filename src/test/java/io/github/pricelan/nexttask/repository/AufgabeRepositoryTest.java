package io.github.pricelan.nexttask.repository;

import io.github.pricelan.nexttask.TestcontainersConfiguration;
import io.github.pricelan.nexttask.domain.Aufgabe;
import io.github.pricelan.nexttask.domain.AufgabenStatus;
import io.github.pricelan.nexttask.domain.Mandant;
import io.github.pricelan.nexttask.domain.Projekt;
import jakarta.persistence.EntityManager;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest
@Import(TestcontainersConfiguration.class)
@Transactional
public class AufgabeRepositoryTest {

    @Autowired
    private MandantRepository mandantRepository;
    @Autowired
    private ProjektRepository projektRepository;
    @Autowired
    private EntityManager entityManager;
    @Autowired
    private AufgabeRepository aufgabeRepository;
    private Projekt projekt;
    private Mandant mandant;

    @BeforeEach
    void datenAnlegen() {
        mandant = mandantRepository.saveAndFlush(new Mandant("Priceland Digital"));
        projekt = projektRepository.saveAndFlush(new Projekt(mandant, "Projekt x", null, null));
    }

    @Test
    void neueAufgabeStartetMitStatusOffen() {

        // Arrange
        Aufgabe aufgabe = aufgabeRepository.saveAndFlush((new Aufgabe(projekt, "Name", "Beschreibung")));
        entityManager.clear();
        // Act
        Aufgabe geladen = aufgabeRepository.findById(aufgabe.getId()).orElseThrow();

        // Assert
        assertThat(geladen.getAufgabenStatus()).isEqualTo(AufgabenStatus.OFFEN);

    }

    @Test
    void wechseltStatus() {

        // Arrange
        Aufgabe aufgabe = aufgabeRepository.saveAndFlush((new Aufgabe(projekt, "Name", "Beschreibung")));

        // Act
        aufgabe.setAufgabenStatus(AufgabenStatus.IN_BEARBEITUNG);
        aufgabeRepository.saveAndFlush(aufgabe);
        entityManager.clear();
        Aufgabe geladen = aufgabeRepository.findById(aufgabe.getId()).orElseThrow();

        // Assert
        assertThat(geladen.getAufgabenStatus()).isEqualTo(AufgabenStatus.IN_BEARBEITUNG);

    }

    @Test
    void findetAlleAufgabenEinesProjekts(){
        // Arrange
        Projekt projektB = projektRepository.saveAndFlush(new Projekt(mandant,"Projekt Y",null,null));
        aufgabeRepository.saveAndFlush((new Aufgabe(projektB, "Name", "Beschreibung")));
        aufgabeRepository.saveAndFlush((new Aufgabe(projekt, "Name", "Beschreibung")));
        aufgabeRepository.saveAndFlush((new Aufgabe(projekt, "Name", "Beschreibung")));

        // Act
        List<Aufgabe> gefunden = aufgabeRepository.findByProjekt(projekt);

        // Assert
        assertThat(gefunden).hasSize(2);
        assertThat(gefunden).allMatch(a -> a.getProjekt().getId().equals(projekt.getId()));
    }

}
