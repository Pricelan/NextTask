# Navigation NextTask (Zustandsdiagramm)

Format: Von → Nach : Ereignis [Guard]
"Angemeldet" = zusammengesetzter Zustand mit allen Seiten nach dem Login.
Transitionen vom Rand von "Angemeldet" gelten für jede Seite darin.

## Start und Anmeldung
- Initial → Login
- Login → Startseite : Anmelden

## Startseite
- Startseite → Projektdetail : Projekt anklicken
- Startseite → Projekt anlegen : "+ Neues Projekt" [Projektleitung]

## Projekte (Liste)
- Projekte → Projektdetail : Projekt anklicken
- Projekte → Projekt anlegen : "+ Neues Projekt" [Projektleitung]
- Projekte → Projekt bearbeiten : Bearbeiten [Projektleitung]

## Projektdetail
- Projektdetail → Projekt bearbeiten : "Projekt bearbeiten" [Projektleitung]
- Projektdetail → Aufgabe erstellen : "+ Neue Aufgabe" [Projektmitglied]

## Formulare und Dialoge
- Projekt anlegen → Projektdetail : Speichern
- Projekt anlegen → Projekte : Abbrechen
- Projekt bearbeiten → Projektdetail : Speichern / Abbrechen
- Aufgabe erstellen → Projektdetail : Speichern / Abbrechen
- Aufgaben → Aufgabe bearbeiten : Bearbeiten
- Aufgabe bearbeiten → Aufgaben : Speichern / Abbrechen

## Überall (vom Rand von "Angemeldet")
- Angemeldet → Startseite : Menü "Startseite"
- Angemeldet → Projekte : Menü "Projekte"
- Angemeldet → Aufgaben : Menü "Aufgaben"
- Angemeldet → Benutzerverwaltung : Menü "Benutzerverwaltung" [Admin]
- Angemeldet → Kontoübersicht : Avatar anklicken
- Angemeldet → Login : Abmelden

## Ohne Seitenwechsel (keine Transition)
- Status ändern (Aufgaben), Archivieren/Reaktivieren (Projekte),
  Mitglied hinzufügen/entfernen (Projektdetail),
  Rolle vergeben (Benutzerverwaltung), Passwort ändern (Kontoübersicht)