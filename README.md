# NextTask

NextTask ist eine Webanwendung zur Verwaltung von Projekten, Aufgaben und Mitarbeitenden. Sie entstand im Rahmen einer Fallstudie im Kurs *Programmierung von Web-Anwendungen* (B.Sc. Informatik, IU Internationale Hochschule) und ersetzt im fiktiven IT-Dienstleistungsunternehmen „Priceland Digital“ die bisherige Verwaltung über Excel-Tabellen.

## Funktionen

- An- und Abmelden; ohne Anmeldung sind keine Inhalte erreichbar
- Benutzerverwaltung durch den Admin: Konten anlegen, Systemrollen ändern
- Projekte anlegen, bearbeiten, archivieren und reaktivieren (Projektleitung)
- Mitarbeitende einem Projekt zuordnen (Projektleitung)
- Aufgaben innerhalb eines Projekts erstellen, bearbeiten und Projektmitgliedern zuweisen
- Status einer Aufgabe ändern: offen, in Bearbeitung, erledigt
- Projektfortschritt anhand erledigter Aufgaben auf Startseite, Projektübersicht und Projektdetailseite
- Rollen- und projektabhängige Sicht: Jede Person sieht nur die Projekte, in denen sie Mitglied ist; die Prüfung erfolgt serverseitig im Service

## Technologie-Stack

| Bereich | Technologie |
|---|---|
| Sprache / Build | Java 21, Maven (Maven Wrapper enthalten) |
| Frontend | Vaadin Flow (Aura-Theme) |
| Backend | Spring Boot, Spring Security, Spring Data JPA / Hibernate |
| Datenbank | PostgreSQL 18 (Docker), Schemaverwaltung mit Flyway (V1–V8) |
| Tests | JUnit, AssertJ, Testcontainers |

## Voraussetzungen

- JDK 21
- Docker (z. B. Docker Desktop), muss vor dem Start laufen
- Freier Port `8080` (Anwendung) und `15432` (Datenbank)

## Anwendung starten

1. Repository klonen:
   ```bash
   git clone https://github.com/Pricelan/NextTask.git
   cd NextTask
   ```
2. Passwort für das Admin-Konto als Umgebungsvariable setzen. Das Passwort wird nicht im Repository gespeichert; ohne diese Variable wird kein Admin-Konto angelegt.

   PowerShell (Windows):
   ```powershell
   $env:NEXTTASK_ADMIN_PASSWORT = "<eigenes-Passwort>"
   ```
   Bash (Linux/macOS):
   ```bash
   export NEXTTASK_ADMIN_PASSWORT="<eigenes-Passwort>"
   ```
3. Anwendung starten:
   ```bash
   ./mvnw spring-boot:run
   ```
   Unter Windows: `mvnw.cmd spring-boot:run`. Spring Boot startet den PostgreSQL-Container aus `compose.yaml` automatisch; Flyway legt das Schema und die Startdaten (Mandant „Priceland Digital“, Projektrollen) an.
4. Im Browser `http://localhost:8080` öffnen und mit `admin@priceland.example` und dem in Schritt 2 gesetzten Passwort anmelden. Weitere Konten legt der Admin in der Benutzerverwaltung an.

## Tests ausführen

```bash
./mvnw test
```

Die Integrationstests starten über Testcontainers eine eigene PostgreSQL-Instanz; Docker muss dafür laufen. Die Tests prüfen schwerpunktmäßig die Berechtigungen (Mitgliedschaft, Projektrolle, Systemrolle, archivierte Projekte) sowie die Geschäftsregeln der Services.

## Projektstruktur

```
src/main/java/io/github/pricelan/nexttask/
├── ui/           Views (Vaadin)
├── service/      Geschäftslogik und Berechtigungsprüfung
│   └── dto/      Data Transfer Objects für die Oberfläche
├── repository/   Spring-Data-Repositories
├── domain/       Entitäten
└── security/     Spring-Security-Konfiguration
src/main/resources/db/migration/   Flyway-Migrationen V1–V8
docs/                              Dokumentation (siehe unten)
```

Die Oberfläche greift nur über Services und DTOs auf Daten zu, nie direkt auf Entitäten oder Repositories.

## Dokumentation

| Pfad | Inhalt |
|---|---|
| `docs/adr/` | Architekturentscheidungen (ADR-0001 bis ADR-0007) |
| `docs/ki-logbuch.md` | Protokoll aller KI-Einsätze mit Bewertung |
| `docs/anforderungen.md` | Anforderungen F01–F14 mit Klassifikation |
| `docs/datenmodell.md` | Datenmodell |
| `docs/navigations.md` | Übergangsliste der Navigation |
| `docs/abbildungen/` | Paket-, Klassen-, Zustands- und ER-Diagramm |
| `docs/diagramme/` | StarUML-Modell (`NextTask.mdj`) |
| `docs/screenshots anwendung/` | Screenshots der umgesetzten Seiten |

## Hinweise

- Alle Daten sind fiktiv; E-Mail-Adressen verwenden die reservierte Domain `priceland.example`.
- Die Anwendung ist für den lokalen Betrieb gedacht. Für einen Betrieb außerhalb einer lokalen Umgebung wären u. a. HTTPS und eigene Datenbank-Zugangsdaten erforderlich.
