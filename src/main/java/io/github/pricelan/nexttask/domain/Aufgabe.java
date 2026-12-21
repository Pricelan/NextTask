package io.github.pricelan.nexttask.domain;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import org.hibernate.annotations.UuidGenerator;

import java.util.UUID;

@Entity
@Table(name = "aufgabe")
public class Aufgabe {

    @Id
    @UuidGenerator(style = UuidGenerator.Style.VERSION_7)
    private UUID id;

    @NotNull
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "projekt_id", nullable = false)
    private Projekt projekt;

    @NotNull
    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false, length = 20)
    private AufgabenStatus aufgabenStatus;

    @NotBlank
    @Size(max = 200)
    @Column(name = "name", length = 200, nullable = false)
    private String name;

    @Column(name = "beschreibung", columnDefinition = "text")
    private String beschreibung;

    protected Aufgabe() {
    }

    public Aufgabe(Projekt projekt, String name, String beschreibung) {
        this.projekt = projekt;
        this.aufgabenStatus = AufgabenStatus.OFFEN;
        this.name = name;
        this.beschreibung = beschreibung;
    }


    public UUID getId() {
        return id;
    }

    public Projekt getProjekt() {
        return projekt;
    }

    public String getName() {
        return name;
    }

    public String getBeschreibung() {
        return beschreibung;
    }

    public AufgabenStatus getAufgabenStatus() {
        return aufgabenStatus;
    }

    public void setAufgabenStatus(AufgabenStatus aufgabenStatus) {
        this.aufgabenStatus = aufgabenStatus;
    }

    public void setName(String name) {
        this.name = name;
    }

    public void setBeschreibung(String beschreibung) {
        this.beschreibung = beschreibung;
    }

    public void bearbeiten(String name, String beschreibung) {
        this.name = name;
        this.beschreibung = beschreibung;
    }
}
