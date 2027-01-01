<!-- AUTO-PRODUCTION-STATUS:START -->
## Automatisch gepflegter Produktionsstatus

- Quellcommit des APK-Builds: a0490d0d3dd9e18d62c9769b90516a20c67f59c1
- App-Version / versionCode: **1.0.5 / 6**
- Build-Zeit: 2027-01-01 17:57:50 UTC
- APK-Dateiname: **Wendepunkt.apk**
- APK-Signaturprüfung: erfolgreich (apksigner verify --print-certs)
- Build-Artefakt: kein Actions-Artefakt; APK wird im GitHub-Release latest veröffentlicht
- APK-SHA-256: 3691a3c6bfd9ff9932f7c37183d2aa59d0e4ecb6f94c197457036fbfefac83f1
- GitHub-Release: **erfolgreich veröffentlicht**; Asset Wendepunkt.apk wurde aktualisiert.
- Smartphone-Test: **nicht durch CI geprüft**; nur separat bestätigte Nutzerberichte gelten als Gerätetest.
- Updater: aus KlimaPilot übernommen; Installer-Code wird durch diese Dokumentationspflege nicht verändert.

<!-- AUTO-PRODUCTION-STATUS:END -->

# Projektstatus Wendepunkt

## Aktueller Produktionsstand

Die verbindlichen aktuellen Build-, Signatur-, Artefakt- und Release-Daten stehen im automatisch gepflegten Produktionsstatus am Dokumentanfang. Ältere Einzelstände werden nicht als aktueller Produktionsstand fortgeführt.

## Verbindliche Regeln

- Siehe `AGENTS.md`. Updater (`GithubUpdates.kt`, `GithubUpdateCard.kt`) ist aus KlimaPilot übernommen.

## CI und Workflows

- `android.yml`: Push auf `main` → signierte Release-APK → Release `latest` (Asset `Wendepunkt.apk`, Release-Text mit `Wendepunkt-Version: x.y.z`). Braucht die vier `WENDEPUNKT_*`-Secrets.
- `build-check.yml`: jeder Push → Debug-Build ohne Secrets; bei Fehler Protokoll im Branch `ci-log`.
- `docs-guard.yml`: nur `PROJECT_STATUS.md` als Statusdatei.

## Architektur

- `Model.kt`: Datenmodell, Garzeit-Berechnung (`Cook.calc`), JSON.
- `Defaults.kt`: mitgelieferte Lebensmittel (Werkseinstellungen).
- `Timer.kt`: Timer-Zustand, Alarme (AlarmManager + Benachrichtigung).
- `Sync.kt` + `IoBrokerSocket.kt` (aus HomePilot): Abgleich über ioBroker `ws.0`; neuerer `updatedAt` gewinnt.
- `IoBrokerLogin.kt` (seit 1.0.4): optionale Anmeldung an `ws.0` mit Benutzer/Passwort, verschlüsselt per Android-Keystore. Nach einer Ablehnung nächster Versuch erst nach 10, dann alle 65 Minuten oder bei „Speichern & verbinden“ (ioBroker sperrt den Benutzer nach 5 Fehlversuchen für alle Geräte).
- UI: `Home.kt`, `Screens.kt` (Timer, Messen, Kalibrieren), `Settings.kt`, `Editor.kt`, `Ui.kt`.

## Build und Veröffentlichung

Die verbindlichen aktuellen Build-, Signatur-, Artefakt- und Release-Daten stehen im automatisch gepflegten Produktionsstatus am Dokumentanfang. Ältere Einzelstände werden nicht als aktueller Produktionsstand fortgeführt.

## Nächste Schritte

- ioBroker-Anmeldung auf dem Handy des Nutzers bestätigt (01.01.2027); auf dem zweiten Handy ist Wendepunkt noch nicht installiert.
- Erster Gerätetest (Messung, Timer-Alarme im Hintergrund, Sync mit zweitem Handy).

## Sammelliste fürs nächste Update (wird gebündelt umgesetzt)

- ioBroker-Anmeldung, Rückmeldung nach „Speichern & verbinden“ (Nutzer 01.01.2027): Das Passwortfeld wird geleert, der Cursor blinkt weiter, und „Verbunden“ steht nur klein daneben – das wirkt wie ein Fehlschlag. Künftig Tastatur schließen und Fokus entfernen, im Feld sichtbar machen, dass ein Passwort gespeichert ist, und Erfolg oder Fehler deutlich anzeigen.
- ioBroker-Passwort: Auge zum Anzeigen des eingegebenen Passworts (Nutzer 01.01.2027).
- Hinweis auf der Startseite, wenn ioBroker eine Anmeldung verlangt oder Benutzer/Passwort ablehnt: kurz sagen, dass nicht abgeglichen wird, und per Antippen zur Eingabe führen (Nutzer 01.01.2027; HomePilot und KlimaPilot fragen bereits per Fenster nach). Nur bei abgelehnter Anmeldung, nicht bei fehlendem Heimnetz oder ausgeschaltetem Abgleich.
