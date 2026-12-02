# Datenmodell

## Liste der Modellentscheidungen
- Benutzerkonto mit Enum Systemrolle (Admin, Projektleitung, Mitarbeitende)
- Projekt
- Mitgliedschaft: genau ein Konto und ein Projekt, genau eine Projektrolle
- Projektrolle als Entität, anstatt Enum (Begründung: Erweiterbarkeit Q2)
- Status als Enum/Aufzählung
- Aufgabe gehört zu einem Projekt 1 -0..* Aufgabe Kardinalität entschieden steht im UML
- Zuweisung Konto <-> Aufgabe n:m, optional (0..*), nur Mitglieder des Projekts
- Mandant ist eine eigene Entität mit einer Referenz in jeder Tabelle
- Bootstrapping: Mandant, Projektrollen und erster Admin als Startdaten, Passwort nicht im Repo
- E-Mail Anmeldung eindeutig, Benutzername = Anzeige (nicht eindeutig)
- Fortschritt wird berechnet, nicht gespeichert
- Kunde ist nur Attribut von Projekt