# ADR-0006: Rollenmodell: Beziehung statt Vererbung

- **Status:** akzeptiert 
- **Datum:** 30.11.2026

## Kontext

Die Anforderungen Rollen vergeben (F02), Projekte anlegen (F03) und berechtigte Projekte sehen (F13) erfordern ein Rollenmodell. Eine Person kann mehrere Rollen einnehmen, z. B. Mitarbeitende und Projektleitung, was sich je nach Projekt unterscheiden kann.

Es gibt zwei Ebenen von Rollen: 

- Systemebene gilt für die Systemrolle, wird vergeben vom Admin, erlaubt z. B. Projekte anzulegen.
- Projektebene gilt für die Projektrolle, entsteht automatisch beim Anlegen eines Projektes oder durch Vergabe von der Projektleitung. 
Die Projektleitung kann Mitarbeitende hinzufügen.


## Betrachtete Optionen

- Vererbung: Die Oberklasse wäre Benutzerkonto, wovon Admin, Projektleitung und Mitarbeitende erben. Die Rolle ist durch die Klasse erkennbar.
- Beziehung: Die Systemrolle ist ein Attribut im Benutzerkonto, diese wird aus dem Enum festgelegt. Die Klasse Benutzerkonto ist über die Klasse Mitgliedschaft mit den Entitäten Projekt und Projektrolle verbunden. 



## Entscheidung

Meine Entscheidung fiel auf die Option Beziehung, die Systemrolle wurde als Enum festgelegt. Hingegen ist die Projektrolle eine eigene Entität.


## Begründung

Bei einem Wechsel der Systemrolle kann die Entität nicht in eine Geschwisterklasse wechseln. Deswegen müsste ein neues Objekt erstellt werden und die Referenzen auf die Mitgliedschaften und Aufgaben würden verloren gehen. Bei der Vererbung kann der Benutzer nicht gleichzeitig in einem Projekt die Projektleitung sein und im anderen nur Mitarbeitende.

Für die Systemrolle reicht ein Enum, welches als Attribut bei Benutzerkonto angesiedelt ist, weil die Systemrollen vorher festgelegt werden. Die Projektrolle wurde als Entität modelliert, weil jeder Mandant eigene Rollen hat und dies die Erweiterbarkeit steigert (siehe Q2). 


## Konsequenzen

- Beim Anlegen eines Projektes wird die Rolle Projektleitung automatisch vergeben.
- Es sind mehrere Projektleitungen gleichzeitig möglich, z. B. bei Urlaubsvertretung.
- Der Service-Layer überprüft, dass die letzte Projektleitung nicht entfernt werden kann, da es kein Projekt ohne Projektleitung geben darf.
Zudem überprüft er, dass Aufgaben nur Mitgliedern des Projektes zugewiesen werden können.
- Der Admin muss beim ersten Start vorab definiert sein. Das Admin-Passwort darf nicht im Repo stehen. Projektrollen werden als Startdaten festgelegt.
- Sollte doch eine Systemrolle hinzukommen, müsste der Code angepasst werden.



## Quellen
- Kleuker, Grundkurs Software-Engineering mit UML, 2025
- Vaadin, How to Protect the Services of a Vaadin Application, 2026
- Spring, Method Security Spring Security, 2026