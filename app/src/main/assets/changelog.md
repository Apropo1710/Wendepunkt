# Wendepunkt – Änderungen

## 1.0.5
- Behoben: Nach einem Verbindungsabriss (z. B. Wechsel zwischen WLAN und mobilen Daten) konnte sich die App doppelt mit ioBroker verbinden. Das kostete unnötig Akku und belastete ioBroker.

## 1.0.4
- ioBroker-Sync: Felder für Benutzer und Passwort, damit der WebSocket-Adapter (ws.0) mit einem Passwort geschützt werden kann. Die Zugangsdaten liegen verschlüsselt auf diesem Handy.
- Ein falsches Passwort wird nicht ständig wiederholt, damit ioBroker den Benutzer nicht sperrt.
- Ohne Zugangsdaten läuft der Abgleich wie bisher, solange in ioBroker kein Passwort eingeschaltet ist.

## 1.0.3
- Timer: Nach jeder Seite oder Stufe hält er an und meldet sich. Erst nach dem Wenden mit „Start“ läuft die nächste Seite. Nur das Ruhen beginnt von selbst.
- Herdstufen angepasst: Mittlere Hitze = Stufe 7 von 9 (vorher 6), mittlere bis hohe und hohe Hitze = 8, sehr hohe = 9.
- Putenschnitzel in der Pfanne: dünne Stücke (um 10 mm) bekommen mindestens 2:00 Min. pro Seite statt 1:30. Ab etwa 13 mm steigt die Zeit wie bisher, bei 20 mm bleibt es bei 3:45.

## 1.0.2
- Hitze-Angabe der Pfanne zeigt jetzt die Herdstufe (Herd mit 9 Stufen), z. B. „Mittlere Hitze (Stufe 6 von 9)“.
- Wenden: Die vier Knöpfe stehen in zwei Reihen, „Automatisch“ ist nicht mehr abgeschnitten.
- Tipps gibt es jetzt je Garart: Der Schüttel-Tipp für Pommes erscheint nur noch im Airfryer, nicht mehr im Ofen.
- Der Airfryer-Hinweis passt zu den tatsächlichen Signalen (eines zur Hälfte bzw. eines pro Stufe).
- Airfryer-Pommes als Programm mit drei Stufen: 2 × 6 Min. Air Fry bei 200 °C, dann 5 Min. Max Crisp, mit Schüttel-Signal dazwischen. Bestehende, unveränderte Pommes werden automatisch umgestellt.
- Editor: mehrstufige feste Programme (eine Zeile pro Stufe) und ein Tipp je Garart.
- Editor: Name, Hitze-Hinweis und Tipp brechen mehrzeilig um statt abgeschnitten zu werden.

## 1.0.1
- ioBroker-Sync: Felder Benutzer und Passwort entfernt (nicht benötigt).
- Frikadellen: Grill in der Grundliste ergänzt.

## 1.0.0 (15.12.2026)
- Erste Version als native Android-App.
- Dicke mit dem Handy messen, Kalibrierung per Bankkarte.
- 37 Lebensmittel in 9 Kategorien, darunter Würstchen, Frikadellen und Beilagen.
- Pfanne, Grill, Ofen, Topf und Ninja-Airfryer.
- Dicke Stücke: automatisch mehrmals wenden oder Anbraten plus Ofen.
- Timer mit Ton, Vibration und Benachrichtigung beim Wenden.
- Alle Lebensmittel, Garpunkte und Zeiten bearbeitbar, eigene anlegbar.
- Abgleich zwischen Handys über ioBroker, auch der laufende Timer.
- Updates direkt in der App.
