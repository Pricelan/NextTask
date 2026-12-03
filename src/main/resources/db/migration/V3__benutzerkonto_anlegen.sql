CREATE TABLE benutzerkonto
(
    id            UUID PRIMARY KEY DEFAULT uuidv7(),
    mandant_id    UUID         NOT NULL REFERENCES mandant (id) ON DELETE RESTRICT,
    email         VARCHAR(250) NOT NULL,
    benutzername  VARCHAR(100) NOT NULL,
    passwort_hash VARCHAR(100) NOT NULL,
    systemrolle   VARCHAR(30)  NOT NULL
        CHECK (systemrolle IN ('ADMIN', 'PROJEKTLEITUNG', 'MITARBEITENDE'))
);

CREATE UNIQUE INDEX ux_benutzerkonto_email ON benutzerkonto (lower(email));