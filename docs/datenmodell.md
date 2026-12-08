# Datenmodell

## Liste der Modellentscheidungen

- Benutzerkonto mit Enum Systemrolle (Admin, Projektleitung, Mitarbeitende)
- Projekt
- Mitgliedschaft: genau ein Konto und ein Projekt, genau eine Projektrolle
- Projektrolle als Entität, anstatt Enum (Begründung: Erweiterbarkeit Q2)
- Status als Enum/Aufzählung
- Aufgabe gehört zu einem Projekt 1 -0..* Aufgabe Kardinalität entschieden steht im UML
- Zuweisung als eigene Entity um die Klasse Benutzerkonto und Aufgabe zu verbinden. Aufgrund der Nachverfolgbarkeit
  wurde auf @ManytoMany verzichtet um einen Zeitstempel zu setzen, wann die Aufgabe zugeteilt worden ist.
- Bootstrapping: Mandant, Projektrollen und erster Admin als Startdaten, Passwort nicht im Repo
- E-Mail Anmeldung eindeutig, Benutzername = Anzeige (nicht eindeutig)
- Fortschritt wird berechnet, nicht gespeichert
- Kunde ist nur Attribut von Projekt
- Mandant ist eine eigene Entität mit einer Assoziation auf Projektrolle, Benutzerkonto und Projekt. Zu den Entitäten
  Mitgliedschaft, Aufgabe und Zuweisung besteht keine Referenz, da es zu Redundanz und Widersprüchen führen kann.
- RESTRICT anstatt CASCADE, damit nicht der Mandant gelöscht werden kann,
  wenn noch Referenzen von anderen Tabellen bestehen.
  Bei CASCADE kann aus Versehen der ganze Mandant mit den dazugehörigen Datensätzen gelöscht werden.
- Beim Primärschlüssel wurde UUIDv7 ausgewählt, da diese ID eindeutig ist und einen Zeitstempel setzt. Dies dient das
  die UUIDs sortierbar sind und ist vorteilhaft zum Suchen mit Indizes.
- Startzustand von Status wurde als Default-Wert 'OFFEN' und bei der Zuweisung ist Default-Wert now() beim Attribut
  zugewiesenAm. Das Setzen der Startwerte erfolgt im Konstruktor, nicht in der DB.
- Die E-Mail-Adresse darf es nur eindeutig im System geben, da dies zur Anmeldung dient. Dadurch wird erkannt zu welchem
  Mandanten der Benutzer gehört und Groß-/Kleinschreibung wurde bewusst ignoriert.
- Projektrolle ist ein eindeutiger Name pro Mandant ohne Berücksichtigung der Groß, -Kleinschreibung.
- Aufgaben können nur von Projektmitgliedern bearbeitet werden, dies wird nicht in der DB umgesetzt, sondern in der
  Service-Schicht