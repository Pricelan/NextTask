CREATE TABLE zuweisung
(
    id               UUID PRIMARY KEY DEFAULT uuidv7(),
    benutzerkonto_id UUID NOT NULL REFERENCES benutzerkonto (id) ON DELETE RESTRICT,
    aufgabe_id       UUID NOT NULL REFERENCES aufgabe (id) ON DELETE RESTRICT,
    zugewiesen_am    TIMESTAMPTZ NOT NULL DEFAULT now()
);
CREATE UNIQUE INDEX ux_zuweisung_benutzerkonto_aufgabe
ON zuweisung (benutzerkonto_id,aufgabe_id);
CREATE INDEX ix_zuweisung_aufgabe ON zuweisung (aufgabe_id);