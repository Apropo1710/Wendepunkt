# Regeln für die Arbeit an diesem Repository

Diese Datei gilt für jeden, der hier Änderungen macht – Menschen und KI-Werkzeuge. Sie wird bei jeder Sitzung zuerst gelesen.

## Projekt in einem Satz

Wendepunkt ist eine Android-App (Kotlin, Jetpack Compose) zum Braten, Grillen und Garen: Dicke mit dem Handy messen, Garzeit berechnen, Wende-Timer, Airfryer-Empfehlungen (Ninja), Abgleich zwischen Handys über ioBroker.

## Vor jeder Änderung lesen

1. [`PROJECT_STATUS.md`](PROJECT_STATUS.md) – einzige Statusquelle.
2. Die betroffenen Quelldateien.

## Regeln

- **Updater und Installationsablauf nicht ändern** (`GithubUpdates.kt`, `GithubUpdateCard.kt`, Release-Schritte im Workflow), außer auf ausdrückliche Anweisung des Eigentümers. Rein optische Änderungen an der Update-Oberfläche sind erlaubt.
- **`PROJECT_STATUS.md` ist die einzige Statusdatei.** Keine weiteren Status-, Plan-, Übergabe- oder TODO-Dateien. Der Workflow „Docs guard“ prüft das.
- **Den automatisch gepflegten Block** am Anfang von `PROJECT_STATUS.md` nie von Hand ändern.
- **Jede neue Version** braucht `versionCode`/`versionName` in `app/build.gradle.kts` und einen Eintrag in `app/src/main/assets/changelog.md`, sonst bricht der Build ab.
- Reine Dokumentationscommits auf `main` mit `[skip ci]` kennzeichnen.
- **Nichts als getestet darstellen, was nicht getestet ist.** CI-Ergebnis und Gerätetest klar trennen.

## Sicherheit

Keystore, Signaturschlüssel, Passwörter, Tokens und persönliche Daten gehören nie in Git, Logs oder Issues. Signiert wird in CI über die Secrets `WENDEPUNKT_KEYSTORE_BASE64`, `WENDEPUNKT_STORE_PASSWORD`, `WENDEPUNKT_KEY_ALIAS`, `WENDEPUNKT_KEY_PASSWORD`.
