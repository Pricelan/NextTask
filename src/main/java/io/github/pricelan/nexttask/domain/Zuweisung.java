package io.github.pricelan.nexttask.domain;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotNull;
import org.hibernate.annotations.UuidGenerator;

import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "zuweisung")
public class Zuweisung {

    @Id
    @UuidGenerator(style = UuidGenerator.Style.VERSION_7)
    private UUID id;

    @NotNull
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "benutzerkonto_id", nullable = false)
    private Benutzerkonto benutzerkonto;

    @NotNull
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "aufgabe_id", nullable = false)
    private Aufgabe aufgabe;

    @NotNull
    @Column(name = "zugewiesen_am", nullable = false)
    private Instant zugewiesenAm;

    protected Zuweisung() {
    }

    public Zuweisung(Benutzerkonto benutzerkonto, Aufgabe aufgabe) {
        this.benutzerkonto = benutzerkonto;
        this.aufgabe = aufgabe;
        this.zugewiesenAm = Instant.now();
    }

    public UUID getId() {
        return id;
    }

    public Benutzerkonto getBenutzerkonto() {
        return benutzerkonto;
    }

    public Aufgabe getAufgabe() {
        return aufgabe;
    }

    public Instant getZugewiesenAm() {
        return zugewiesenAm;
    }


}
