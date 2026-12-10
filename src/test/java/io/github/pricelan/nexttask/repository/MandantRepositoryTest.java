package io.github.pricelan.nexttask.repository;
import io.github.pricelan.nexttask.TestcontainersConfiguration;
import io.github.pricelan.nexttask.domain.Mandant;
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
 class MandantRepositoryTest {

    @Autowired
    private MandantRepository mandantRepository;

    @Test
    void speichertMandantUndLaedtIhnWieder() {
        // Arrange + Act
        Mandant gespeichert = mandantRepository.saveAndFlush(new Mandant("Testmandant"));

        // Assert
        assertThat(gespeichert.getId()).isNotNull();
        assertThat(mandantRepository.findById(gespeichert.getId()))
                .get()
                .extracting(Mandant::getName)
                .isEqualTo("Testmandant");
    }

    @Test
    void verhindertGleichenNamenUnabhaengigVonGrossKleinschreibung(){
        // Arrange
        mandantRepository.saveAndFlush(new Mandant("Testmandant"));

        // Act + Assert
        assertThatThrownBy(() -> mandantRepository.saveAndFlush(new Mandant("testmandant")))
        .isInstanceOf(DataIntegrityViolationException.class);
    }

}

