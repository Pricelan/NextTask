CREATE TABLE aufgabe
(
    id         UUID PRIMARY KEY DEFAULT uuidv7(),
    projekt_id UUID         NOT NULL REFERENCES projekt (id) ON DELETE RESTRICT,
    name       VARCHAR(200) NOT NULL,
    beschreibung TEXT,
    status     VARCHAR(20)  NOT NULL DEFAULT 'OFFEN'
        CHECK (status IN('OFFEN', 'IN_BEARBEITUNG', 'ERLEDIGT'))
);

CREATE INDEX ix_aufgabe_projekt ON aufgabe (projekt_id);