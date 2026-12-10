INSERT INTO mandant (name) VALUES ('Priceland Digital');
INSERT INTO projektrolle (mandant_id, name) VALUES ((SELECT id FROM mandant WHERE name='Priceland Digital' ),'Projektleitung');
INSERT INTO projektrolle (mandant_id, name) VALUES ((SELECT id FROM mandant WHERE name='Priceland Digital' ),'Mitarbeitende');