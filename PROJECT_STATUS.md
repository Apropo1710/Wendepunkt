<!-- AUTO-PRODUCTION-STATUS:START -->
## Automatisch gepflegter Produktionsstatus

- Quellcommit des APK-Builds: b64f419f0b2b30b37837cf82e5a05ff1d5b5497a
- App-Version / versionCode: **1.0.0 / 1**
- Build-Zeit: 2026-12-15 01:36:20 UTC
- APK-Dateiname: **Wendepunkt.apk**
- APK-Signaturprüfung: erfolgreich (apksigner verify --print-certs)
- Build-Artefakt: kein Actions-Artefakt; APK wird im GitHub-Release latest veröffentlicht
- APK-SHA-256: a792053a900d5755036533ecce33aa534811719c717a1dd4b35b33f174bad3c5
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
