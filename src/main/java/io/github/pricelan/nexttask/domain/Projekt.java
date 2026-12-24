package io.github.pricelan.nexttask.domain;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import org.hibernate.annotations.UuidGenerator;

import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "projekt")
public class Projekt {

    @Id
    @UuidGenerator(style = UuidGenerator.Style.VERSION_7)
    private UUID id;

    @NotNull
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "mandant_id", nullable = false)
    private Mandant mandant;

    @NotBlank
    @Size(max = 200)
    @Column(name = "name", nullable = false, length = 200)
    private String name;

    @Size(max = 100)
    @Column(name = "kunde", length = 100)
    private String kunde;

    @Column(name = "beschreibung", columnDefinition = "text")
    private String beschreibung;

    @Column(name = "archiviert_am")
    private Instant archiviertAm;


    protected Projekt() {
    }

    public Projekt(Mandant mandant, String name, String kunde, String beschreibung) {
        this.mandant = mandant;
        this.name = name;
        this.beschreibung = beschreibung;
        this.kunde = kunde;
    }


    public UUID getId() {
        return id;
    }

    public Mandant getMandant() {
        return mandant;
    }

    public String getName() {
        return name;
    }

    public String getKunde() {
        return kunde;
    }

    public String getBeschreibung() {
        return beschreibung;
    }

    public void setName(String name) {
        this.name = name;
    }

    public void setKunde(String kunde) {
        this.kunde = kunde;
    }

    public void setBeschreibung(String beschreibung) {
        this.beschreibung = beschreibung;
    }

    public Instant getArchiviertAm() {
        return archiviertAm;
    }

    public void archivieren() {
        this.archiviertAm = Instant.now();
    }

    public boolean isArchiviert() {
        return archiviertAm != null;
    }

    public void reaktivieren() {
        this.archiviertAm = null;
    }

    public void bearbeiten(String name, String kunde, String beschreibung) {
        this.name = name;
        this.kunde = kunde;
        this.beschreibung = beschreibung;
    }
}
