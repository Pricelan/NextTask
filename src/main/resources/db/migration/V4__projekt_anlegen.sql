CREATE TABLE projekt
(
    id UUID PRIMARY KEY DEFAULT uuidv7(),
    mandant_id UUID NOT NULL REFERENCES mandant (id) ON DELETE RESTRICT,
    name VARCHAR(200) NOT NULL,
    kunde VARCHAR(100),
    beschreibung TEXT,
    archiviert_am TIMESTAMPTZ
);