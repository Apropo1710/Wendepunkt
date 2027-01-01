<!-- AUTO-PRODUCTION-STATUS:START -->
## Automatisch gepflegter Produktionsstatus

- Quellcommit des APK-Builds: 5fd0fe79e63e6af9d31dea536a7e4a02642281ea
- App-Version / versionCode: **1.0.4 / 5**
- Build-Zeit: 2027-01-01 17:16:38 UTC
- APK-Dateiname: **Wendepunkt.apk**
- APK-Signaturprüfung: erfolgreich (apksigner verify --print-certs)
- Build-Artefakt: kein Actions-Artefakt; APK wird im GitHub-Release latest veröffentlicht
- APK-SHA-256: e9590508539d13a105d7249252deb91aec525e16aa056dd319b5c66a3d755d16
- GitHub-Release: Veröffentlichung wird in diesem Workflow nach dem Statuscommit abgeschlossen.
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

- Gerätetest der ioBroker-Anmeldung mit eingeschalteter Authentifizierung in `ws.0` (1.0.4).
- Erster Gerätetest (Messung, Timer-Alarme im Hintergrund, Sync mit zweitem Handy).
