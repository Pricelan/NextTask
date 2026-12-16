package io.github.pricelan.nexttask.service;

import io.github.pricelan.nexttask.TestcontainersConfiguration;
import io.github.pricelan.nexttask.domain.Benutzerkonto;
import io.github.pricelan.nexttask.domain.Mandant;
import io.github.pricelan.nexttask.domain.Systemrolle;
import io.github.pricelan.nexttask.repository.BenutzerkontoRepository;
import io.github.pricelan.nexttask.repository.MandantRepository;
import io.github.pricelan.nexttask.service.dto.BenutzerInfoDto;
import jakarta.persistence.EntityManager;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;
import org.springframework.transaction.annotation.Transactional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;


@SpringBootTest
@Import(TestcontainersConfiguration.class)
@Transactional
class BenutzerkontoServiceTest {

    @Autowired
    private MandantRepository mandantRepository;
    @Autowired
    private BenutzerkontoRepository benutzerkontoRepository;
    @Autowired
    private EntityManager entityManager;
    @Autowired
    private BenutzerkontoService benutzerkontoService;

    @Test
    void liefertNameRolleUndMandant() {
        // Arrange
        Mandant mandant = mandantRepository.saveAndFlush(new Mandant("Testmandant"));
        benutzerkontoRepository.saveAndFlush(new Benutzerkonto(mandant, Systemrolle.PROJEKTLEITUNG, "MAX.MUSTER@PRICELAND.EXAMPLE", "hash", "Max Muster"));
        entityManager.clear();

        // Act
        BenutzerInfoDto info = benutzerkontoService.findeBenutzerInfo("MAX.MUSTER@PRICELAND.EXAMPLE");

        // Assert
        assertThat(info.benutzername()).isEqualTo("Max Muster");
        assertThat(info.rolle()).isEqualTo("PROJEKTLEITUNG");
        assertThat(info.mandant()).isEqualTo("Testmandant");
    }

    @Test
    void wirftFehlerBeiUnbekannterEmail() {
        // Act + Assert
        assertThatThrownBy(() -> benutzerkontoService.findeBenutzerInfo("gibtesnicht@priceland.example")).isInstanceOf(IllegalArgumentException.class);


    }
}
