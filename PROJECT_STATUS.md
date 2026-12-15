<!-- AUTO-PRODUCTION-STATUS:START -->
## Automatisch gepflegter Produktionsstatus

- Noch kein Release-Build.

<!-- AUTO-PRODUCTION-STATUS:END -->

# Projektstatus Wendepunkt

## Aktueller Produktionsstand

Version 1.0.0: Debug-Build in CI grün, Release-Secrets eingerichtet (15.12.2026). Gerätetest: noch keiner.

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

Siehe automatisch gepflegter Block oben.

## Nächste Schritte

- Erster Gerätetest (Messung, Timer-Alarme im Hintergrund, Sync mit zweitem Handy).
