# ADR-0007: Authentifizierung und Admin-Konto

- **Status:** akzeptiert 
- **Datum:** 15.12.2026

## Kontext

Aufgrund der funktionalen Anforderungen Anmeldung, Abmeldung (F11, F12) und rollenabhängige Rechte (F02, F13) braucht die Anwendung eine Login-Seite. Es gibt keine öffentlich einsehbaren Inhalte, alle setzen eine Anmeldung voraus, die durch Authentifizierung erfolgt. Das Admin-Passwort darf nicht im Repository stehen und ist nur lokal einsehbar. Es wird Vaadin 25 für die Security-Integration für Spring Security verwendet.


## Betrachtete Optionen

- Admin per Flyway-Migration (SQL) 
- Fester Default Admin im Code
- Admin-Seed beim Start
- BenutzerkontoDetailsService im Paket service
- BenutzerkontoDetailsService im Paket security

## Entscheidung

Die Entscheidung fiel auf Admin-Seed beim Start, da dort nur ein Konto angelegt wird, wenn es fehlt. Das Passwort kommt aus der Umgebungsvariable NEXTTASK_ADMIN_PASSWORT, ohne Variable wird kein Konto angelegt. 
Der BenutzerkontoDetailsService wird im Paket security angelegt, diese dient als technische Querschnittsfunktion, außerhalb der fachlichen Schichten. Es ist keine Selbstregistrierung möglich, das Konto legt nur der Admin an, deswegen gibt es auch keinen Button "Passwort vergessen". Dies übernimmt ebenfalls der Admin. Die Anmeldung erfolgt über E-Mail-Adresse und jedes Passwort wird mit BCrypt gehasht.


## Begründung

Die Optionen Admin per Flyway-Migration und fester Default Admin im Code wurden verworfen, da die Passwörter ansonsten im Repository stehen würden. Der BenutzerkontoDetailsService liegt im Paket security, da die Fachschicht service nicht vom Security-Framework abhängen sollte. Da es sich um ein Firmensystem handelt, ist keine Selbstregistrierung (F01) möglich.

## Konsequenzen

Als Konsequenz ist es notwendig, dass jede View eine Zugriffs-Annotation braucht (@PermitAll, @RolesAllowed, @AnonymousAllowed), sonst ist sie gesperrt ("deny by default"). Die Umgebungsvariable muss lokal und bei jeder Installation gesetzt werden. Es entstehen neue Abhängigkeiten im Paketdiagramm: security → repository und security → domain. Die Fehlermeldung beim Login verrät nicht, ob die E-Mail oder das Passwort falsch ist. 



## Quellen
