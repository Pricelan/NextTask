# ADR-0005: Mandantenmodell: gemeinsames Schema mit Mandanten-Kennung

- **Status:** akzeptiert, ergänzt am 09.12.2026 
- **Datum:** 28.11.2026

## Kontext


Das Projekt soll mandantenfähig vorbereitet sein (siehe Q4). Ein Mandant ist eine Organisation, kein Kunde.
Um ein Mandantenmodell zu finden, musste zwischen den drei folgenden Optionen eine Wahl getroffen werden.


## Betrachtete Optionen

Auswahl zwischen drei Mandantenmodellen: eigene Datenbank pro Mandant, eigenes Schema pro Mandant, gemeinsames Schema mit Mandanten-Kennung.


## Entscheidung

Meine Wahl fiel auf das gemeinsame Schema mit Mandanten-Kennung. Dies erzeugt bei jeder Tabelle eine Referenz auf die Entität Mandant.


## Begründung

Jede Abfrage lässt sich nach Mandant filtern und die Row-Level-Security wird vorbereitet (siehe ADR-0002).
Zudem hat jeder Mandant eigene Rollen.
Es ist nur ein Mandant in dem Projekt vorhanden und die Anforderung soll nur vorbereitet sein.
Das bedeutet geringerer Aufwand für diese Anforderung und die Sichtbarkeit im UML-Diagramm ist gegeben.



## Konsequenzen

Eine Aufgabe muss denselben Mandanten haben wie ihr Projekt, dies stellt der Service-Layer sicher.
Durch die Referenz in jeder Tabelle, die auf den Mandanten zeigt, entsteht Redundanz und eine Abweichung gegenüber der Normalisierung. Dieses Modell hat die schwächste Trennung der drei Modelle.
In diesem Projekt gibt es nur einen Mandanten "Priceland Digital", es gibt keine Mandantenoberfläche.
Bei höheren Anforderungen an die Isolation ist die eigene Datenbank vorzuziehen. Beim Bootstrapping muss der Mandant vor der Anmeldung in der Datenbank stehen. 


## Quellen
- Chong et al., Multi‑Tenant Data Architecture, 2006.
- Kleuker, Grundkurs Datenbankentwicklung, 2024.
- The PostgreSQL Global Development Group, 5.9. Row Security Policies, 2026.

## Nachtrag (09.12.2026)
Beim Bauen des Datenbank-Schemas haben sich Änderungen ergeben.
Es wird nicht bei jeder Tabelle eine Referenz auf die Entität Mandant erzeugt. 
Nur in den Entitäten: Projektrolle, Benutzerkonto und Projekt gibt es den Fremdschlüssel mandant_id.
Die Tabellen Aufgabe, Zuweisung, Mitgliedschaft haben über die anderen Tabellen eine Verbindung zur Entität Mandant.
Dadurch wird Redundanz vermieden, was eines der Ziele bei der Normalisierung ist (Kleuker, 2024, S. 54).

### Geänderte Konsequenzen
- Die Prüfung, dass eine Aufgabe denselben Mandanten wie ihr Projekt hat,
  entfällt, da die Aufgabe ihren Mandanten über das Projekt erhält.
- Die beschriebene Redundanz entfällt, da mandant_id nur noch in
  drei Tabellen geführt wird (Kleuker, 2024, S. 54).
- Neu: Der Service-Layer stellt sicher, dass Benutzerkonto und Projekt
  einer Mitgliedschaft demselben Mandanten angehören.
- Neu: Eine Filterung nach Mandant (z. B. Row-Level-Security) ist für
  Aufgabe, Zuweisung und Mitgliedschaft nur über einen Join auf eine
  Tabelle mit mandant_id möglich.
