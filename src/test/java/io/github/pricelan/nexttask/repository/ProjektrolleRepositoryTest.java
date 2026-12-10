package io.github.pricelan.nexttask.repository;

import io.github.pricelan.nexttask.TestcontainersConfiguration;
import io.github.pricelan.nexttask.domain.Mandant;
import io.github.pricelan.nexttask.domain.Projektrolle;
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
class ProjektrolleRepositoryTest {

    @Autowired
    private ProjektrolleRepository projektrolleRepository;
    @Autowired
    private MandantRepository mandantRepository;

    @Test
    void speichertProjektrolleUndLaedtSieWieder() {
        // Arrange
        Mandant mandant = mandantRepository.saveAndFlush(new Mandant("Testmandant"));

        // Act
        Projektrolle gespeichert = projektrolleRepository.saveAndFlush(new Projektrolle(mandant, "Projektleitung"));

        // Assert
        assertThat(gespeichert.getId()).isNotNull();
        assertThat(projektrolleRepository.findById(gespeichert.getId()))
                .get()
                .extracting(Projektrolle::getName)
                .isEqualTo("Projektleitung");
    }

    @Test
    void verhindertGleichenNamenBeimSelbenMandanten() {
        // Arrange
        Mandant mandant = mandantRepository.saveAndFlush(new Mandant("Testmandant"));
        projektrolleRepository.saveAndFlush(new Projektrolle(mandant, "Projektleitung"));

        // Act + Assert
        assertThatThrownBy(() -> projektrolleRepository.saveAndFlush(new Projektrolle(mandant, "projektleitung")))
                .isInstanceOf(DataIntegrityViolationException.class);
    }

    @Test
    void erlaubtGleicheProjektrolleBeiZweiMandanten() {
        // Arrange
        Mandant mandantA = mandantRepository.saveAndFlush(new Mandant("Testmandant"));
        Mandant mandantB = mandantRepository.saveAndFlush(new Mandant("TestmandantB"));

        // Act
        Projektrolle rolleA = projektrolleRepository.saveAndFlush(new Projektrolle(mandantA, "Projektleitung"));
        Projektrolle rolleB = projektrolleRepository.saveAndFlush(new Projektrolle(mandantB, "Projektleitung"));

        // Assert
        assertThat(projektrolleRepository.findAll())
                .extracting(Projektrolle::getId)
                .contains(rolleA.getId(), rolleB.getId());


    }

}

