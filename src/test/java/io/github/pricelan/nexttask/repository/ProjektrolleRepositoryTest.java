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
        Mandant mandant = mandantRepository.saveAndFlush(new Mandant("Priceland Digital"));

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
        Mandant mandant = mandantRepository.saveAndFlush(new Mandant("Priceland Digital"));
        projektrolleRepository.saveAndFlush(new Projektrolle(mandant, "Projektleitung"));

        // Act + Assert
        assertThatThrownBy(() -> projektrolleRepository.saveAndFlush(new Projektrolle(mandant, "projektleitung")))
                .isInstanceOf(DataIntegrityViolationException.class);
    }

    @Test
    void erlaubtGleicheProjektrolleBeiZweiMandanten() {
        // Arrange
        Mandant mandantA = mandantRepository.saveAndFlush(new Mandant("Priceland Digital"));
        Mandant mandantB = mandantRepository.saveAndFlush(new Mandant("REWE Digital"));

        // Act
        projektrolleRepository.saveAndFlush(new Projektrolle(mandantA, "Projektleitung"));
        projektrolleRepository.saveAndFlush(new Projektrolle(mandantB, "Projektleitung"));

        // Assert
        assertThat(projektrolleRepository.findAll()).hasSize(2);


    }

}

