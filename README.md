# Wendepunkt

Android-App für Pfanne, Grill, Ofen, Topf und Airfryer.

- **Dicke messen:** Handy hochkant neben das Stück stellen, Linie auf die Oberkante ziehen. Nutzt die Pixeldichte des Displays, optional kalibriert mit einer Bankkarte.
- **Garzeit:** berechnet aus Dicke, Lebensmittel, Garart und gewünschtem Garpunkt (Kerntemperatur). Dicke Stücke werden mehrmals gewendet oder angebraten und im Ofen fertig gegart.
- **Timer:** meldet jedes Wenden und das Ende mit Ton, Vibration und Benachrichtigung.
- **Airfryer:** Empfehlungen für das Ninja-Programm „Air Fry“.
- **Bearbeitbar:** alle Lebensmittel, Garpunkte, Temperaturen und Zeiten; eigene Lebensmittel und Kategorien.
- **Sync:** über ioBroker (WebSocket-Adapter `ws.0`, Port 8084), Datenpunkte `0_userdata.0.Wendepunkt.catalog` und `0_userdata.0.Wendepunkt.timer`.
- **Updates:** in den Einstellungen, aus dem GitHub-Release `latest`.

## Wie die Garzeit berechnet wird

Vereinfachtes Wärmeleitungsmodell: Zeit ∝ Dicke^1,5 · ln(1,27 · (T_Oberfläche − T_Start) / (T_Oberfläche − T_Kern)), mit einem Faktor je Garart, abgeglichen an gängigen Richtwerten (Ninja-Garzeiten, Kerntemperatur-Tabellen). Pro Lebensmittel und Garart lässt sich die Zeit in Prozent korrigieren oder durch eine feste Zeit ersetzen.

## Build

GitHub Actions baut bei jedem Push auf `main` eine signierte `Wendepunkt.apk` und legt sie im Release `latest` ab. Stand und Regeln: [`PROJECT_STATUS.md`](PROJECT_STATUS.md).
