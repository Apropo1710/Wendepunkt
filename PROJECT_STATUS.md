<!-- AUTO-PRODUCTION-STATUS:START -->
## Automatisch gepflegter Produktionsstatus

- Quellcommit des APK-Builds: ac3241d6d25a51e77d36f1542504a8848725556b
- App-Version / versionCode: **1.0.2 / 3**
- Build-Zeit: 2026-12-23 15:55:21 UTC
- APK-Dateiname: **Wendepunkt.apk**
- APK-Signaturprüfung: erfolgreich (apksigner verify --print-certs)
- Build-Artefakt: kein Actions-Artefakt; APK wird im GitHub-Release latest veröffentlicht
- APK-SHA-256: 056607f96a4b1b2b43f69f653beb485a40cb75767c3ea0094c670fd8346b1438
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
- UI: `Home.kt`, `Screens.kt` (Timer, Messen, Kalibrieren), `Settings.kt`, `Editor.kt`, `Ui.kt`.

## Build und Veröffentlichung

Die verbindlichen aktuellen Build-, Signatur-, Artefakt- und Release-Daten stehen im automatisch gepflegten Produktionsstatus am Dokumentanfang. Ältere Einzelstände werden nicht als aktueller Produktionsstand fortgeführt.

## Nächste Schritte

- Erster Gerätetest (Messung, Timer-Alarme im Hintergrund, Sync mit zweitem Handy).
