CREATE TABLE projektrolle (
    id              UUID               PRIMARY KEY DEFAULT uuidv7(),
    mandant_id      UUID               NOT NULL REFERENCES mandant (id) ON DELETE RESTRICT,
    name            VARCHAR(100)       NOT NULL
);

CREATE UNIQUE INDEX ux_projektrolle_mandant_name
ON projektrolle (mandant_id, lower(name));