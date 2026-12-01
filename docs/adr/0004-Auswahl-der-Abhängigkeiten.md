# ADR-0004: Auswahl der Abhängigkeiten

- **Status:** akzeptiert
- **Datum:** 30.11.2026

## Kontext

Das Projekt wurde mit dem Technologie-Stack Vaadin und Spring Boot erzeugt.
Jede Auswahl bringt weiter transitive Abhängigkeiten mit und auch Schwachstellen.

## Betrachtete Optionen

Bewusste Auswahl der Abhängigkeiten.
Standard-Abhängigkeiten übernehmen, die der Generator vorgeschlagen hat und viele Komfort-Bibliotheken hinzunehmen.

## Entscheidung

| Abhängigkeit                        | Version | Art         | Zweck                                                                                               | Bezug             |
|-------------------------------------|---------|-------------|-----------------------------------------------------------------------------------------------------|-------------------|
| spring-boot-starter-data-jpa        | 4.1.3   | Laufzeit    | JPA/Hibernate stellt eine Verbindung ohne SQL-Code mit den Entitäten und den Datenbanktabellen her. | R2                |
| spring-boot-starter-flyway          | 4.1.3   | Laufzeit    | Dient zur Versionierung der Datenbank und baut beim Start das Schema auf.                           | R2, Q1            |
| flyway-database-postgresql          | 12.4.0  | Laufzeit    | Unterstützung für PostgreSQL                                                                        | R2                |
| spring-boot-starter-security        | 4.1.3   | Laufzeit    | Anmeldung und Zugriffsschutz                                                                        | F11, F12, F13, Q5 |
| spring-boot-starter-validation      | 4.1.3   | Laufzeit    | Prüft Eingaben anhand von Regeln                                                                    | Q5                |
| vaadin-spring-boot-starter          | 25.3.5  | Laufzeit    | Vaadin-Oberfläche mit eingebauten Webserver                                                         | R1, ADR-0001      |
| postgresql                          | 42.7.15 | Laufzeit    | Treiber für Kommunikation zwischen Java und PostgreSQL                                              | R2, ADR-0002      |
| vaadin-dev                          | 25.3.5  | Entwicklung | Entwicklungsmodus von Vaadin                                                                        | R1                |
| spring-boot-devtools                | 4.1.3   | Entwicklung | Startet bei Codeänderungen die App automatisch neu                                                  | Q1                |
| spring-boot-docker-compose          | 4.1.3   | Entwicklung | Startet beim App-Start automatisch den PostgreSQL-Container                                         | ADR-0003          |
| spring-boot-starter-data-jpa-test   | 4.1.3   | Test        | Test-Werkzeuge für jpa                                                                              | Q1                |
| spring-boot-starter-flyway-test     | 4.1.3   | Test        | Test-Werkzeuge für flyway                                                                           | Q1                |
| spring-boot-starter-security-test   | 4.1.3   | Test        | Test-Werkzeuge für Security                                                                         | Q1                |
| spring-boot-starter-validation-test | 4.1.3   | Test        | Test-Werkzeuge für validation                                                                       | Q1                |
| spring-boot-testcontainers          | 4.1.3   | Test        | Testet eine echte PostgreSQL-Datenbank in Docker                                                    | Q1                |
| testcontainers-junit-jupiter        | 2.0.5   | Test        | Testet eine echte PostgreSQL-Datenbank in Docker                                                    | Q1                |
| testcontainers-postgresql           | 2.0.5   | Test        | Testet eine echte PostgreSQL-Datenbank in Docker                                                    | Q1                |

## Begründung

Der Verzicht auf eine Vielzahl von Bibliotheken war bewusst, da jede Bibliothek weitere transitive Abhängigkeiten mitbringt und damit potenzielle Schwachstellen.
Die Versionen vom Spring-Boot-Parent haben den Vorteil, dass nur kompatible Versionen ausgewählt werden.
Eine Trennung zwischen Laufzeit, Entwicklung und Test bringt den Vorteil, dass am Ende nur die Abhängigkeiten 
der Laufzeit in die fertige Anwendung kommen.

## Konsequenzen

- Spring-Boot-Update von Version 4.1.2 auf 4.1.3, um die 19 Sicherheitslücken auf nur noch 7 zu verringern.
- Tomcat Version von 11.0.27 auf 11.0.29 überschreiben aufgrund von 8 Tomcat-Lücken, wovon die schwerste einen CVSS von 9.1 kritisch hatte. Nach einem Fehler bei der Authentifizierung wurde "200 OK" statt "500 Fehler" gesendet.
- PostgreSQL-Treiber überschrieben von Version 42.7.14 auf 42.7.15, CVSS 8.1, dies betraf die SQL-Injection, wenn preferQueryMode=simple gesetzt ist.
- Bei einer korrigierten Version von Spring Boot müssen die Überschreibungen entfernt werden. Ansonsten würden die Versionen einfrieren.
- Logback WS-2026-0188, CVSS 7.5. Diese Sicherheitslücke betrifft nur ServerSocketReceiver, die in diesem Projekt nicht genutzt wird. Da 1.6.6 ein Minor-Update ist, war das Risiko einer Inkompatibilität zu hoch.
- Ergebnis: Mit dem Spring-Boot-Update und Überschreibungen von Versionen wurden die Schwachstellen von 19 auf 4 reduziert, davon:
  1 in der Laufzeit (Logback) wurde bewusst akzeptiert und 3 in Test-Abhängigkeiten, die nicht in die fertige Anwendung gelangen.
- Flyway-Entscheidung siehe ADR-0008.



## Quellen
