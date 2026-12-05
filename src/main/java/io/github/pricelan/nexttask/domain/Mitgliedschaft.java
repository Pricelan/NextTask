package io.github.pricelan.nexttask.domain;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotNull;
import org.hibernate.annotations.UuidGenerator;

import java.util.UUID;

@Entity
@Table(name = "mitgliedschaft")
public class Mitgliedschaft {

    @Id
    @UuidGenerator(style = UuidGenerator.Style.VERSION_7)
    private UUID id;


    @NotNull
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "projekt_id", nullable = false)
    private Projekt projekt;


    @NotNull
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "benutzerkonto_id", nullable = false)
    private Benutzerkonto benutzerkonto;

    @NotNull
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "projektrolle_id", nullable = false)
    private Projektrolle projektrolle;

    protected Mitgliedschaft() {
    }

    public Mitgliedschaft(Projekt projekt, Benutzerkonto benutzerkonto, Projektrolle projektrolle) {
        this.benutzerkonto = benutzerkonto;
        this.projekt = projekt;
        this.projektrolle = projektrolle;
    }

    public UUID getId() {
        return id;
    }

    public Benutzerkonto getBenutzerkonto() {
        return benutzerkonto;
    }

    public Projektrolle getProjektrolle() {
        return projektrolle;
    }

    public void setProjektrolle(Projektrolle projektrolle) {
        this.projektrolle = projektrolle;
    }

    public Projekt getProjekt() {
        return projekt;
    }
}
