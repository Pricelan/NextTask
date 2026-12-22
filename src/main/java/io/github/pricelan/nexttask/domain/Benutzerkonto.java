package io.github.pricelan.nexttask.domain;

import jakarta.persistence.*;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import org.hibernate.annotations.UuidGenerator;

import java.util.UUID;

@Entity
@Table(name = "benutzerkonto")
public class Benutzerkonto {

    @Id
    @UuidGenerator(style = UuidGenerator.Style.VERSION_7)
    private UUID id;

    @NotNull
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "mandant_id", nullable = false)
    private Mandant mandant;

    @NotNull
    @Enumerated(EnumType.STRING)
    @Column(name = "systemrolle", nullable = false, length = 30)
    private Systemrolle systemrolle;

    @Email
    @Size(max = 250)
    @NotBlank
    @Column(name = "email", nullable = false, length = 250)
    private String email;

    @Size(max = 100)
    @NotBlank
    @Column(name = "passwort_hash", nullable = false, length = 100)
    private String passwortHash;

    @Size(max = 100)
    @NotBlank
    @Column(name = "benutzername", nullable = false, length = 100)
    private String benutzername;

    protected Benutzerkonto() {
    }

    public Benutzerkonto(Mandant mandant, Systemrolle systemrolle, String email, String passwortHash, String benutzername) {
        this.mandant = mandant;
        this.systemrolle = systemrolle;
        this.email = email;
        this.passwortHash = passwortHash;
        this.benutzername = benutzername;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getPasswortHash() {
        return passwortHash;
    }

    public Systemrolle getSystemrolle() {
        return systemrolle;
    }

    public void setSystemrolle(Systemrolle systemrolle) {
        this.systemrolle = systemrolle;
    }

    public String getBenutzername() {
        return benutzername;
    }

    public void setBenutzername(String benutzername) {
        this.benutzername = benutzername;
    }

    public UUID getId() {
        return id;
    }

    public Mandant getMandant() {
        return mandant;
    }

    public void systemrolleAendern(Systemrolle systemrolle) {
        this.systemrolle = systemrolle;
    }

    public void passwortHashAendern(String passwortHash) {
        this.passwortHash = passwortHash;
    }
}






