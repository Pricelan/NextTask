CREATE TABLE mitgliedschaft (
    id                  UUID PRIMARY KEY DEFAULT uuidv7(),
    benutzerkonto_id    UUID NOT NULL REFERENCES benutzerkonto (id) ON DELETE RESTRICT,
    projekt_id          UUID NOT NULL REFERENCES projekt (id) ON DELETE RESTRICT,
    projektrolle_id     UUID NOT NULL REFERENCES projektrolle (id) ON DELETE RESTRICT
);

CREATE UNIQUE INDEX ux_mitgliedschaft_benutzer_projekt
ON mitgliedschaft (benutzerkonto_id, projekt_id);