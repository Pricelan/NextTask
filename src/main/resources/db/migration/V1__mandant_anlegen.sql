CREATE TABLE mandant (
                         id   UUID         PRIMARY KEY DEFAULT uuidv7(),
                         name VARCHAR(200) NOT NULL
);

CREATE UNIQUE INDEX ux_mandant_name ON mandant (lower(name));