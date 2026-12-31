# Änderungsprotokoll

Alle wichtigen Änderungen an der App werden hier festgehalten.
Die neueste Version steht oben. Versionsschema: Major.Minor.Patch.

## [0.79.0] – 2026-12-31 (versionCode 137)

Eine große Runde durch die ganze App: Kochen, Kochbuch, Startseite, Übernehmen und Bearbeiten.

### Neu
- **Timer beim Kochen.** Nennt ein Schritt eine Zeit („20 Minuten köcheln“), steht darunter „Timer 20 Min.“. Ein Tipp startet ihn, die Restzeit läuft in der Kochleiste mit, auch mehrere Timer gleichzeitig. Ist er abgelaufen, klingelt das Gerät und die App meldet sich auf jedem Bildschirm, mit „+1 Min.“ zum Verlängern. Die App muss dafür geöffnet bleiben, der Bildschirm bleibt so lange an.
- **Zutaten beim Schritt.** Unter dem aktuellen Schritt stehen die Zutaten, die er nennt, mit der umgerechneten Menge. Das Zurückblättern zur Zutatenliste entfällt.
- **Zutaten teilen.** Unter den Zutaten lässt sich die Liste an eine andere App geben, z. B. als Einkaufszettel. Abgehakte Zutaten bleiben weg.
- **Vorbereitung und Gesamtzeit eintragen.** Beides lässt sich jetzt im Rezept bearbeiten; bisher kam es nur aus übernommenen Rezepten.
- **„Schnellste zuerst“** als Reihenfolge im Kochbuch.

### Kochbuch und Startseite
- Die Suche findet mehr: Wörter mitten im Wort („Kuchen“ findet „Apfelkuchen“), Schlagwörter und Quellen, unabhängig von Umlauten und „ß“. Treffer im Titel stehen oben. Ohne Treffer führt „Suche zurücksetzen“ zurück.
- Foto-Karten zeigen Zeit und Portionen. „Rezept 2“ steht jetzt vor „Rezept 10“.
- Ein laufender Teig steht auf der Startseite ganz oben über die volle Breite. „Zuletzt geöffnet“ zeigt Fotos und Titel zum Durchwischen.
- „Hinzufügen“ wird beim Blättern zum Plus und verdeckt weniger.

### Übernehmen
- **Texte aus WhatsApp und sozialen Netzwerken:** Fettschrift mit Sternchen, Emojis, Kästchen („▢ 200 g Mehl“), nummerierte Emojis und Zeilen nur mit Schlagwörtern stören nicht mehr. Mehr Überschriften werden erkannt („Das braucht ihr“, „Und so geht’s“).
- **Internetseiten:** Fehlen in den Daten der Seite Zutaten oder Zubereitung, ergänzt die App sie aus dem sichtbaren Text. Mehr Fotos werden gefunden; lässt sich eines nicht laden, folgt das nächste. Eine Zubereitung in einer einzigen Zeile wird in Schritte aufgeteilt.
- Links gehen auch ohne „https://“. Geteilte Textdateien (.txt) werden gelesen.

### Geändert
- **Kochleiste:** Sie zeigt immer, wie viele Schritte es gibt. „Zurück“ und „Weiter“ sind ausgegraut, wenn es keinen weiteren Schritt gibt. Bei großer Schrift passt alles in eine Reihe.
- **Rezept bearbeiten:** Titel und Foto stehen oben, die Wege zum Übernehmen hinter einem Knopf, „Speichern“ ist deutlicher.
- Symbole über dem Foto haben eine eigene Fläche und sind auf jedem Bild lesbar.
- **Große Schrift:** Im Kochbuch blättern Suche und Filter mit, so bleibt mehr Platz für die Rezepte. Der Schriftzug oben wird kleiner, statt zu verschwinden. Lange Wörter in Rezepttiteln werden richtig getrennt, und im Teigrechner stehen die Namen der Felder vollständig darüber.

### Behoben
- Umrechnen: „2 Dosen (à 400 g)“ ergibt beim Verdoppeln 4 Dosen à 400 g, nicht 4 Dosen à 800 g. Amerikanische Mengen wie „1-1/2 cups“ und Angaben wie „ca. 4 Portionen“ werden richtig gelesen.
- Meldungen wie „Rezept gespeichert“ erscheinen über der Kochleiste und verdecken ihre Knöpfe nicht mehr.
- Lange Links bei Quelle und Video sind am Rand nicht mehr angeschnitten.
- Zeitplan: Eine korrigierte Uhrzeit rund um Mitternacht landet am richtigen Tag.
- Sehr große Kochbücher lassen sich nach dem Sichern sicher wiederherstellen.
- Ist der Speicher voll, sagt die App das, statt eine Änderung stillschweigend zu verlieren.
- Suchen, Sortieren und Filtern laufen im Hintergrund, damit das Tippen auch mit sehr vielen Rezepten flüssig bleibt.

## [0.78.1] – 2026-11-21 (versionCode 136)

### Geändert
- **Teigrechner: Prozente im gespeicherten Rezept.** Bei Pizza und Brot stehen die Anteile jetzt einmal oben in den Zutaten, für das ganze Rezept zusammengezählt, z. B. „609 g Mehl · Wasser 60 % · Salz 3,1 % · Frischhefe 1,2 % (vom Mehl)“. Die Zeilen darunter zeigen nur noch die Mengen. Bisher stand bei jeder Zeile ein Anteil vom gesamten Mehl, das war im Vorteig schwer nachzuvollziehen. Gilt für neu gespeicherte Teige.

### Behoben
- **Zeitplan im Dunkelmodus:** „Zurück“ und „Abbrechen“ haben einen kräftigeren Rahmen und sind auf dem hervorgehobenen Schritt jetzt gut als Knöpfe zu erkennen.

## [0.78.0] – 2026-11-20 (versionCode 135)

### Neu
- **Zeitplan als Zeitleiste.** Der Zeitplan im Rezept ist kompakter: Jeder Tag steht als Überschrift mit einer Linie über die ganze Breite, darunter jeder Schritt in einer Zeile mit Uhrzeit, Name und Dauer. Ein Punkt links zeigt, ob ein Schritt erledigt, aktuell oder noch offen ist. Das gilt für die Planung, den geplanten und den laufenden Teig.
- **Aktueller Schritt aufgeklappt.** Er zeigt den Ort, wann es weitergeht, und darunter in einer Reihe „Fertig“, „Zurück“ und „Abbrechen“ (bisher „Phase abschließen“, „Zurücknehmen“ und „Aus laufenden Teigen entfernen“).
- **Dauer anpassen.** Im laufenden Teig lässt sich die Dauer des aktuellen und jedes folgenden Schritts ändern: Zahl eintippen oder mit Minus und Plus (lange Schritte in Stunden, kurze in Minuten). Die folgenden Uhrzeiten rechnen sich sofort neu. Das Rezept selbst bleibt unverändert.
- **Uhrzeit korrigieren.** Ein Tipp auf einen erledigten Schritt ändert, wann er fertig war, etwa wenn „Fertig“ erst später angetippt wurde.

## [0.77.0] – 2026-11-19 (versionCode 134)

### Neu
- **Zeitplan mit Uhrzeiten.** Im Rezept steht unter „Zeitplan“ jetzt ein Backtermin. Ohne Auswahl ist es der früheste mögliche, auf die halbe Stunde aufgerundet. Antippen öffnet die Auswahl von Tag und Uhrzeit. Die App rechnet rückwärts, wann der Teig starten muss und wann jeder Schritt beginnt. Schritte in der Nacht (22 bis 7 Uhr) und schon vergangene Zeiten sind mit „nachts“ bzw. „schon vorbei“ gekennzeichnet. Dazu stehen Start und Gesamtdauer.
- **Teig planen.** Mit gewähltem Backtermin legt „Planen“ den Teig als geplanten Teig an. Er steht im Rezept und auf der Startseite in der Kachel „Geplanter Teig“, mit Start und Backtermin. „Jetzt starten“ beginnt ihn.
- **Der Backtermin bleibt.** Wer früher oder später startet als geplant, behält den Backtermin. Die längste Ruhezeit wird dafür länger oder kürzer (Biga oder Poolish, sonst meist die Teigkugeln im Kühlschrank), höchstens auf die Hälfte bzw. das Dreifache. Reicht das nicht, nennt die App den neuen Backtermin.
- Laufende Teige zeigen ihren Backtermin.

### Geändert
- **Teigrechner:** Mit Vorteig trennt oben eine Linie die Zeile des Vorteigs (z. B. Biga) vom Hauptteig.
- **Teigrechner:** Zutaten mit 0 % (z. B. Öl) stehen nicht mehr in der Zusammenfassung des Teigs.
- **Teigrechner: Voreinstellung wechseln.** Weichen die eigenen Werte von allen Voreinstellungen ab, fragt die App jetzt „Eigene Werte verwerfen?“ mit drei Möglichkeiten: „Speichern“ merkt die Werte als eigene Voreinstellung und wechselt danach, „Verwerfen“ wechselt ohne sie, „Abbrechen“ bleibt. Bisher hieß es „Ersetzen“.
- „New York“ heißt jetzt „New York Style“.

## [0.76.0] – 2026-11-18 (versionCode 133)

### Neu
- **Teigrechner: Mengen antippen und ändern.** Die Kacheln oben (Gesamtteig, Mehl, Wasser, Salz, Hefe) lassen sich antippen. Im Fenster steht die Menge, sie lässt sich mit Minus und Plus oder per Eingabe ändern. „Umrechnen“ rechnet den ganzen Teig im gleichen Verhältnis um: Die Prozente bleiben, das Gewicht je Teigkugel bzw. Laib ändert sich. Beispiel: Gesamtteig 1500 g statt 1000 g ergibt 4 × 375 g; wer nur 500 g Mehl hat, tippt auf „Mehl“ und gibt 500 ein. Bei großer Schrift lassen sich die Zeilen unter „Gesamtmengen“ ebenso antippen.

## [0.75.2] – 2026-11-18 (versionCode 132)

### Behoben
- **Teigrechner: Hefe im Hauptteig und Automatik.** Mit Biga oder Poolish kam die Hefe „Zusätzlich im Hauptteig“ bisher ungerechnet zur automatischen Hefe dazu; so konnte viel zu viel Hefe im Teig landen, obwohl „Automatisch“ an war. Jetzt steckt bei eingeschalteter Automatik die ganze Hefe im Vorteig, im Hauptteig steht 0 %. Wird die Hefe im Hauptteig von Hand geändert, geht die Automatik aus, wie beim Feld „Im Vorteig“.

## [0.75.1] – 2026-11-15 (versionCode 131)

### Geändert
- **Teigrechner: Hefe und Vorteig in einem Bereich.** Die Bereiche „Hefe“ und „Vorteig“ sind zu „Hefe und Vorteig“ zusammengefasst, oben die Hefe, darunter der Vorteig. So stehen die Hefe im Vorteig, die zusätzliche Hefe im Hauptteig und der Vorteig beieinander. Die Zusammenfassung lautet z. B. „1,8 g Frischhefe · 277 g Biga · automatisch“.

### Behoben
- Die gesamte Hefemenge passt jetzt genau zu den Zeilen im Rezept: Hefe im Vorteig und zusätzlich im Hauptteig ergeben zusammen die angezeigte Summe (vorher konnte sie durch Runden um 0,1 g abweichen).

## [0.75.0] – 2026-11-15 (versionCode 130)

### Neu
- **Teigrechner: Hefe automatisch** (Pizza und Brot). Die Hefe rechnet sich aus den Gehzeiten und Temperaturen im Bereich „Gehzeiten und Temperaturen“: Längere oder kühlere Gehzeiten brauchen weniger Hefe, kürzere oder wärmere mehr. Mit den Standardwerten kommen wie bisher 0,2 % Frischhefe heraus. Mit Biga oder Poolish zählt die Reifezeit des Vorteigs und wie viel Mehl im Vorteig ist.
- Der Schalter **„Automatisch“** steht im Bereich „Hefe“, die Zusammenfassung endet dann mit „automatisch“. Wird die Menge von Hand geändert (Tippen oder Minus und Plus), gilt diese Menge und die Automatik geht aus; ein Tipp auf den Schalter schaltet sie wieder ein. Beim Sauerteig bleibt die Hefe von Hand.
- Die Werte sind Richtwerte: Je nach Mehl, Hefe und Küche kann es schneller oder langsamer gehen.

### Geändert
- Solange die Automatik an ist, bestimmen die Gehzeiten die Hefe, nicht die Voreinstellung. Eine Voreinstellung gilt deshalb auch dann als gewählt, wenn ihre Hefe abweicht.

## [0.74.4] – 2026-11-14 (versionCode 129)

Keine sichtbaren Änderungen an der App. Derselbe Baustein wie in 0.74.3 kam auch über weitere Werkzeuge (zum Prüfen und Testen der App) in älteren Versionen mit; auch dort wird jetzt die Version ohne Sicherheitslücke verwendet. In der App selbst steckt dieser Baustein nicht.

## [0.74.3] – 2026-11-14 (versionCode 128)

Keine sichtbaren Änderungen an der App. Ein Baustein, den nur die Werkzeuge zum Bauen der App verwenden, ist auf eine neuere Version gehoben, die eine gemeldete Sicherheitslücke schließt. In der App selbst steckt dieser Baustein nicht.

## [0.74.2] – 2026-11-13 (versionCode 127)

Keine sichtbaren Änderungen an der App. Intern sind die beiden größten Bildschirme (Rezeptansicht und „Rezept bearbeiten“) in kleinere Dateien aufgeteilt, damit künftige Änderungen sicherer werden.

Diese Version enthält außerdem die Änderungen aus 0.74.1, die nicht einzeln erschienen ist:
- **Teigrechner: Reihen, die seitlich weitergehen, sind erkennbar.** Passen die Kacheln mit den Mengen oder die Voreinstellungen nicht nebeneinander, läuft die Reihe am Rand weich aus.
- **Teigrechner bei großer Schrift:** Die Leiste unten zeigt nur noch den Gesamtteig und „Als Rezept speichern“. So bleibt mehr Platz für die Eingaben.
- **Gehzeiten und Temperaturen:** Der Hinweis unter der Liste beginnt mit „Zeiten und Temperaturen sind Richtwerte.“

## [0.74.1] – 2026-11-13 (versionCode 126)

### Geändert
- **Teigrechner: Reihen, die seitlich weitergehen, sind erkennbar.** Passen die Kacheln mit den Mengen oder die Voreinstellungen nicht nebeneinander, läuft die Reihe am Rand weich aus. So ist zu sehen, dass sie sich seitlich verschieben lässt.
- **Teigrechner bei großer Schrift:** Die Leiste unten zeigt nur noch den Gesamtteig und „Als Rezept speichern“. Die Aufteilung des Vorteigs steht weiterhin als Karte im Formular. So bleibt mehr Platz für die Eingaben.
- **Gehzeiten und Temperaturen:** Der Hinweis unter der Liste beginnt mit „Zeiten und Temperaturen sind Richtwerte.“

## [0.74.0] – 2026-11-12 (versionCode 125)

### Neu
- **Teigrechner: Bereich „Gehzeiten und Temperaturen“** (Pizza und Brot). Eine ruhige Liste zeigt Raum und Kühlschrank, die Reifezeit des Vorteigs, den Teig nach dem Kneten, die Gehzeit des Teigs, die der Teigkugeln bzw. des Laibs und den Backofen. Ein Tipp auf eine Zeile öffnet dort Minus und Plus, ein zweiter schließt sie wieder. Teigkugeln und Laib gehen wahlweise bei Raumtemperatur oder im Kühlschrank; Pizza aus dem Kühlschrank bekommt den Schritt „Teigkugeln aufwärmen“ dazu.
- **Gehzeiten richten sich nach dem Raum:** Ist es wärmer, werden die Gehzeiten bei Raumtemperatur kürzer, ist es kühler, länger (etwa doppelt so schnell je 8 °C mehr). Selbst geänderte Gehzeiten stehen fett und bleiben, wie sie sind.
- **Wassertemperatur:** Der Teigrechner berechnet, wie warm das Wasser sein soll, damit der Teig nach dem Kneten die gewählte Temperatur hat, von Hand oder mit der Maschine geknetet. Sie steht in der Zeile „Hauptteig“, zum Beispiel „276 g Wasser (30 °C)“, und im gespeicherten Rezept. Wäre das Wasser eiskalt oder zu heiß, erscheint ein Hinweis.
- **Rezept mit Zeitplan und Zubereitung:** „Als Rezept speichern“ übernimmt die gewählten Gehzeiten in den Zeitplan und beschreibt jeden Schritt mit Mengen, Ort und Temperatur, zum Beispiel „Biga reifen lassen (1 Tag, im Kühlschrank, 5 °C): Abgedeckt kalt stellen. Fertig, wenn sie leicht säuerlich duftet und etwas aufgegangen ist.“
- **°C oder °F:** Unter Einstellungen › Teigrechner › Temperaturen. Der Link „°C/°F“ im Teigrechner führt direkt dorthin.

### Geändert
- **Mengen vorn:** Die Zusammenfassungen beginnen mit der Menge, zum Beispiel „1,2 g Frischhefe · 0,2 % vom Mehl“ und „277 g Biga · Mehl 30 % (184 g) · Wasser 50 % (92 g)“. Oben im Ergebnis steht „277 g Biga: …“ und „1000 g Hauptteig: 277 g Biga, 429 g Mehl, 276 g Wasser (30 °C), 17 g Salz“.
- **Gespeichertes Rezept:** Die Zwischenüberschriften nennen das Gewicht („Für den Vorteig (277 g Biga)“, „Für den Hauptteig (1000 g)“), und der Hauptteig beginnt mit „277 g Biga (der ganze Vorteig)“.
- Im Zeitplan heißt es „bei Raumtemperatur“ statt „bei Zimmertemperatur“ und „Teigkugeln gehen lassen“ bzw. „Laib gehen lassen“ statt „Geformten Teig gehen lassen“.
- „Zurücksetzen“ stellt auch Raum, Kühlschrank, Knetart, Gehzeiten und Temperaturen auf die Standardwerte.
- Nach dem Speichern von Pizza- und Brotteig heißt es jetzt „Als Entwurf mit Zeitplan und Zubereitung gespeichert.“

## [0.73.0] – 2026-11-04 (versionCode 124)

### Neu
- **Teigrechner: zusätzliche Hefe im Hauptteig.** Bei Biga und Poolish gibt es im Bereich „Hefe“ ein zweites Feld „Zusätzlich im Hauptteig (% vom Mehl)“. Die Hefe im ersten Feld („Im Vorteig“) kommt wie bisher in den Vorteig, die zusätzliche erst beim Kneten in den Hauptteig. Sie steht oben in der Zeile „Hauptteig“, im gespeicherten Rezept unter „Für den Hauptteig“ und zählt bei den Gesamtmengen mit. Die Zusammenfassung zeigt dann beide Mengen, zum Beispiel „Frischhefe · Vorteig 0,2 % · Hauptteig 0,1 % · 1,8 g“. Anfangs steht sie auf 0, dann ändert sich nichts.

## [0.72.0] – 2026-11-04 (versionCode 123)

### Neu
- **Teigrechner: Gewicht des Vorteigs.** Die Zusammenfassung des Vorteigs endet mit seinem Gesamtgewicht, zum Beispiel „Biga · Mehl 30 % · Wasser 50 % · 277 g“.
- **Teigrechner: Zeile „Hauptteig“.** Oben im Ergebnis steht unter „Biga: …“, was zum Kneten dazukommt, zum Beispiel „Hauptteig: Biga, 429 g Mehl, 276 g Wasser, 17 g Salz“. Beim Sauerteig steht dort auch die Hefe, weil sie erst in den Hauptteig kommt.

### Geändert
- **Teigrechner (Pizza und Brot) auf einem Bildschirm:** Hefe, Vorteig und Teig stehen als drei Bereiche untereinander. Jeder zeigt in einer Zeile, was eingestellt ist, zum Beispiel „Frischhefe · 0,2 % vom Mehl · 1,2 g“. Ein Tipp klappt einen Bereich auf, der vorher offene klappt zu. So passen bei normaler Schrift alle Werte ohne Scrollen auf den Bildschirm, auch „Wasser (Hydration)“ und Öl.
- **Pasta und Kuchen ebenso:** Größe, Zutaten und beim Hefeteig die Hefe sind aufklappbare Bereiche mit Zusammenfassung.
- **Ergebnis oben:** Der Gesamtteig steht als erste, hervorgehobene Kachel vor den übrigen Mengen.
- Bei großer Schrift bleibt es bei den Karten zum Scrollen.

## [0.71.1] – 2026-11-03 (versionCode 122)

### Behoben
- **Teigrechner:** Nach „Zurücksetzen“ reagierten die Auswahl der Hefeart, des Vorteigs und der Voreinstellungen teilweise nicht mehr. Jetzt funktionieren sie wieder wie erwartet.

### Geändert
- Die Beschreibungen der Hefearten im Infotext kommen ohne feste Minutenangaben aus. Version 0.71.0 wurde wegen der automatischen Prüfungen nicht veröffentlicht, ihre Neuerungen stehen unten und sind hier enthalten.

## [0.71.0] – 2026-11-03 (versionCode 121)

### Neu
- **Teigwissen: Hefearten.** Neuer Artikel „Hefearten: Frischhefe, Instanthefe und Aktivhefe“ mit Eigenschaften, Verhalten im Teig, Mengenverhältnissen (mit Umrechnungsbeispielen) und Haltbarkeit.

### Geändert
- **Teigrechner (Pizza und Brot):** Die Hefe steht ganz oben, abgesetzt wie der Vorteig: Auswahl der Hefeart und Hefemenge zusammen in einer Fläche.
- **Infotext im Teigrechner:** Die drei Hefearten werden genauer beschrieben, mit Eigenschaften, Mengenverhältnissen, Beispielen und Haltbarkeit.

## [0.70.3] – 2026-11-03 (versionCode 120)

### Geändert
- **Teigrechner (Pizza und Brot):** Hefe und Hefemenge stehen jetzt nebeneinander. Das Öl kommt ans Ende der Zutaten, da es nicht immer gebraucht wird.

## [0.70.2] – 2026-11-02 (versionCode 119)

### Behoben
- **Teigrechner:** Tippen neben ein Zahlenfeld schließt die Tastatur wieder.
- **Teigrechner:** Nach „Zurücksetzen“ lässt sich wieder jede andere Voreinstellung wählen, bei Pizza und Brot. Die Einträge „Standardwerte“ und „Eigene Werte“ gibt es nicht mehr in der Reihe; nachgefragt wird nur noch, wenn Werte von Hand geändert wurden.

## [0.70.0] – 2026-11-01 (versionCode 117)

### Neu
- **Mehlsorten im Teigrechner (Brot und Pizza):** Roggenmehl, Vollkornmehl und Dinkelmehl lassen sich über „Weitere Zutat“ als Anteil am Mehl hinzufügen; der Rest bleibt Weizenmehl. Im Rezept steht das Mehl nach Sorte aufgeteilt (auch im Vorteig im gleichen Verhältnis). Roggen und Vollkorn nehmen mehr Wasser auf, Dinkel eher weniger: Die App schlägt dafür eine Änderung von „Wasser (Hydration)“ vor, die „Übernehmen“ einträgt. Die Zahlen sind grobe Richtwerte.
- **Neue Voreinstellungen beim Brot:** Bauernbrot, Schwarzbrot (beide mit Sauerteig und Roggen), Vollkornbrot und Dinkelbrot.
- **Weitere Zutaten:** Honig, Eier und Saaten (zusätzlich zu Backmalz, Joghurt, Milch und Zucker).

## [0.69.0] – 2026-11-01 (versionCode 116)

### Geändert
- **Pizza ohne „Standardwerte“.** Die erste Voreinstellung war praktisch dasselbe wie „Neapolitanisch“; die Standardwerte sind jetzt die von „Neapolitanisch“ (Wasser 60 %), und „Zurücksetzen“ stellt sie wieder her. Beim Brot entfällt „Brot mit Poolish“ (der Vorteig lässt sich direkt wählen).
- **Brot: „Stück“ statt „Laibe“** bei Anzahl und im gespeicherten Rezept („Stück (je 750 g)“).
- **Pasta und Kuchen: Teigart wie bei Pizza und Brot** als Reihe nebeneinander, durch senkrechte Striche getrennt und seitlich zu verschieben; die gewählte steht fett und größer.
- **Teigwissen: Pfeil an den Artikeln.** Ein Pfeil nach unten bzw. oben zeigt, dass sich ein Artikel aufklappen lässt.

## [0.68.0] – 2026-10-31 (versionCode 115)

### Neu
- **Gewichte in Gramm oder Unzen.** Unter Einstellungen → Teigrechner → „Gewichte“ lässt sich zwischen Gramm (g) und Unzen (oz) wählen. Die Einheit gilt für das Gewicht je Stück, Mehl je Portion und Mehl beim Kuchen, für alle Mengen und Summen im Teigrechner und für das gespeicherte Rezept („Teigkugeln (je 8,8 oz)“). Gerechnet wird weiter in Gramm. Wer die Einheit wechselt, beginnt im Teigrechner bei den gemerkten Werten.

## [0.67.0] – 2026-10-31 (versionCode 114)

### Neu
- **Weitere Zutaten im Teigrechner (Brot und Pizza):** Backmalz, Joghurt, Milch und Zucker, jeweils in % vom Mehl. Über „Weitere Zutat“ erscheint das Feld mit Plus und Minus; mit einer Menge von 0 verschwindet es wieder. Die Zutaten stehen im gespeicherten Rezept und in den Gesamtmengen. Das Wasser in Joghurt und Milch zählt nicht zum Wasser; ein Hinweis steht dabei.
- Die Voreinstellungen Semmel und Bagel enthalten Backmalz, Naan Joghurt und Toastbrot Milch und Zucker.

### Geändert
- Beim Brot darf das Wasser jetzt auch unter 50 % liegen (bis 30 %), damit Teige mit viel Joghurt oder Milch möglich sind.

## [0.66.0] – 2026-10-31 (versionCode 113)

### Neu
- **Viele neue Voreinstellungen.** Pizza: Pinsa romana, Grandma, Chicago Deep Dish (zusätzlich zu New York, Detroit und Focaccia). Brot: Ciabatta, Baguette, Semmel, Bürli, Salzstängel, Laugen, Naan, Toastbrot und Bagel. Die Werte sind gerundete Richtwerte (Herkunft in `docs/recherche/2026-10-12-voreinstellungen.md`).

### Geändert
- **Voreinstellungen nebeneinander statt mit Pfeilen.** Alle Einträge stehen in einer Reihe, durch senkrechte Striche getrennt und seitlich zu verschieben. Der gewählte steht fett in größerer Schrift. Sind die Werte keine der Voreinstellungen, steht „Eigene Werte“ vorn.
- **Werte rechtsbündig.** Die Zahlen in den Feldern mit Minus und Plus stehen rechts, direkt an den Knöpfen.

## [0.65.0] – 2026-10-31 (versionCode 112)

### Neu
- **Neue Voreinstellungen für Pizza:** „New York“, „Detroit“ und „Focaccia“. Die Werte sind gerundete Richtwerte (Herkunft in `docs/recherche/2026-10-12-voreinstellungen.md`).

### Geändert
- **Vorteig als vier Schaltflächen** (Ohne, Biga, Poolish, Sauerteig) wie die Teigart oben, nur dezenter.
- **Voreinstellung größer und linksbündig:** Name fett in größerer Schrift, dahinter in Klammern die Stelle, zum Beispiel „Standardwerte (1 von 6)“.
- **Gesamtteig in der Ergebniszeile:** „Gesamtteig: 1000 g (4 × 250 g)“ statt „4 Teigkugeln (je 250 g)“.
- **Kürzere Namen:** „Instanthefe“ und „Aktivhefe“ statt „Trockenhefe (Instant)“ und „Aktive Trockenhefe“; beim Vorteig heißt es „Wasser (% davon)“.
- Der Hinweis „Wasser, Salz und Öl in % vom Mehl“ bricht nach „Öl“ um.

## [0.64.0] – 2026-10-31 (versionCode 111)

### Geändert
- **Teigrechner: Kopfleiste mit Symbolen.** Ganz oben stehen jetzt „Als Voreinstellung speichern“ (Speichern-Symbol), „Zurücksetzen“ und rechts das Info-Symbol. Das Menü ⋮ entfällt. Das Info-Symbol öffnet „Was bewirkt das?“ in neuer, übersichtlicherer Darstellung (jedes Thema auf einer eigenen Fläche, farbige Beschriftungen); von dort führt „Mehr im Teigwissen“ zu den Artikeln. Bei Pasta und Kuchen öffnet es weiter direkt das Teigwissen.
- **Voreinstellungen: Pfeile nebeneinander.** Beide Pfeile stehen zusammen auf der Seite, die für Plus und Minus gewählt ist; eine eigene Voreinstellung lässt sich mit dem Papierkorb-Symbol löschen.
- **Vorteig ganz oben und abgesetzt.** Die Auswahl des Vorteigs steht über den Teigwerten in einer eigenen umrahmten Fläche, zusammen mit Mehl und Wasser des Vorteigs. Der Hauptteig folgt darunter.
- **„Wasser (Hydration)“** statt „Wasseranteil“ in den Beschriftungen und Hinweisen.

## [0.63.0] – 2026-10-30 (versionCode 110)

### Geändert
- **Teigrechner: ruhiger und ein gemeinsamer Standard.** Unter geänderten Werten erscheint keine Zeile „Standard“ mehr; geänderte Werte stehen stattdessen fett. Die Standardwerte stellt „Zurücksetzen“ für alle Werte gemeinsam wieder her.
- **Minus und Plus nebeneinander.** Beide Knöpfe stehen jetzt zusammen rechts vom Wert, sodass der Daumen an einer Stelle bleibt. Unter Einstellungen → Teigrechner → „Plus und Minus“ lassen sie sich auch links vom Wert anzeigen, zum Beispiel für Linkshänder.

## [0.62.0] – 2026-10-30 (versionCode 109)

### Geändert
- **Pasta und Kuchen im Teigrechner ebenfalls auf einem Bild.** Wie bei Pizza und Brot lassen sich bei normaler Schrift alle Werte ohne Scrollen einstellen: Teigart, Größe (runde oder eckige Backform, Mehl), Einheit und Hefeart sind Auswahlfelder, die übrigen Werte stehen paarweise mit Plus und Minus. Das Ergebnis steht oben, „Als Rezept speichern“ unten. Zurücksetzen ist jetzt das Symbol neben dem Hinweis zum rohen Teig. Bei großer Schrift bleibt es bei den Karten.

## [0.61.0] – 2026-10-30 (versionCode 108)

### Geändert
- **Teigrechner (Pizza und Brot) auf einem Bild.** Bei normaler Schrift lassen sich alle Werte ohne Scrollen einstellen: Die Felder stehen paarweise nebeneinander, Hefeart und Vorteig sind Auswahlfelder in der Größe der Felder. Die Voreinstellungen stehen in einer Zeile; Speichern, Löschen, Zurücksetzen und „Was bewirkt das?“ liegen im Menü ⋮ daneben. Was für den Vorteig anzusetzen ist, steht oben im Ergebnis. Bei großer Schrift bleibt es bei den Karten zum Scrollen.
- **Plus und Minus zählen beim Halten selbst weiter.** Beim langen Drücken zählt der Wert zuerst langsam und dann immer schneller hoch oder runter, bis losgelassen wird oder die Grenze erreicht ist. Ein kurzes Tippen macht weiter genau einen Schritt.

## [0.60.3] – 2026-10-30 (versionCode 107)

### Geändert
- **Mengen in einer eigenen Spalte.** In der Zutatenliste stehen die Mengen („500 g“, „2 EL“) jetzt rechtsbündig untereinander, die Zutaten links daneben. Das ist besser zu überfliegen. Bei großer Schrift bleibt die Zeile wie bisher in einem Stück, damit nichts abgeschnitten wird.
- **Grundrezepte sehen aus wie normale Rezepte.** Zutaten stehen in derselben Karte mit gestrichelten Linien und Mengenspalte, die Schritte sind nummeriert wie in der Rezeptansicht.

## [0.60.2] – 2026-10-29 (versionCode 106)

### Geändert
- **Einheitlichere Wortwahl.** In den deutschen Texten der App und im README steht statt „Handy“ nun „Gerät“, passend zum neuen Kernsatz. Die Darstellung „Wie das Handy“ heißt jetzt „Wie das Gerät“.

## [0.60.1] – 2026-10-27 (versionCode 105)

### Geändert
- **Menü in der Rezeptliste ohne Schriftgröße.** Beim langen Berühren eines Rezepts im Kochbuch stehen nur noch Favorit, Teilen, Als Datei teilen und Löschen. Die Schriftgröße bleibt im Menü des geöffneten Rezepts.
- **Handy quer: flacheres Foto im Rezept.** Das Foto nimmt weniger Höhe ein, sodass die Zubereitung früher zu sehen ist.

## [0.60.0] – 2026-10-26 (versionCode 104)

### Neu
- **Menü zum Rezept beim langen Berühren.** Hält man ein Rezept im Kochbuch gedrückt, erscheint dasselbe Menü wie oben im Rezept (⋮): Favorit, Teilen, Als Datei teilen, Schriftgröße und Löschen.
- **Schriftgröße klein, mittel und groß.** Im Menü stehen drei Knöpfe mit einem „A“. Die Wahl gilt für alle Rezepte und ersetzt „Große Schrift beim Kochen“; wer die große Schrift eingeschaltet hatte, behält „groß“.

## [0.59.3] – 2026-10-26 (versionCode 103)

### Verbessert
- **Kochleiste oben bei Handy quer.** Im Querformat auf dem Handy stehen „Zurück“, „Weiter“, Mikrofon und Vorlesen jetzt oben in der Leiste neben MOLTOBENE, zusammen mit „Schritt 2 von 5“. Zutaten und Zubereitung bekommen dadurch mehr Platz. Auf Tablets und bei großer Schrift bleibt die Leiste unten.

## [0.59.2] – 2026-10-26 (versionCode 102)

### Verbessert
- **Neuer Kernsatz.** Unter Einstellungen → Info und in der Beschreibung steht jetzt: „Moltobene sammelt Kochrezepte aus allen Quellen an einem Ort, lokal gespeichert, ohne Cloud.“ Das gilt auch für Tablets.

## [0.59.1] – 2026-10-26 (versionCode 101)

### Verbessert
- **Drehen und Falten.** Läuft beim Drehen des Tablets oder Faltens des Handys gerade „Aufnehmen“ (Rezept einsprechen), geht die Aufnahme weiter, und der bisher gesprochene Text bleibt erhalten. Schritt und Reiter in der Kochansicht bleiben ebenfalls stehen.
- **Foto-Auswahl bei großer Schrift.** Die Höhe des Fotos richtet sich nach dem tatsächlich freien Platz, nicht mehr nach der Bildschirmhöhe. Im Querformat und im Mehrfenster-Modus bleibt die Auswahlfläche dadurch gut nutzbar.
- **Hinweise zum Sichern und Wiederherstellen.** Unter Einstellungen steht jetzt: Es gibt keinen automatischen Abgleich zwischen Geräten, Rezepte wandern nur über die Sicherungsdatei. Die Sicherungsdatei enthält alle Rezepte und Fotos unverschlüsselt und sollte nur an vertrauenswürdige Stellen weitergegeben werden.

## [0.59.0] – 2026-10-23 (versionCode 100)

### Neu
- **Tablets werden unterstützt.** Auf breiten Bildschirmen (Tablet, auch Handy quer) stehen im Rezept die Zutaten links und die Zubereitung mit Foto rechts nebeneinander; jede Spalte blättert für sich. Titel, Portionen und Zutaten stehen links, die Reiter Zubereitung, Notizen und Quelle rechts.
- **Gut lesbare Breite.** Einstellungen, Hinzufügen und Bearbeiten, Teigrechner, Teigwissen, Grundrezepte, Lizenzen, Startseite und die Liste im Kochbuch laufen auf breiten Bildschirmen nicht mehr über die ganze Breite, sondern stehen mittig.
- **Sprachbefehle beim Vorlesen mit Kopfhörern.** Sind Kopfhörer oder ein Headset angeschlossen, gelten beim Vorlesen alle Sprachbefehle („Weiter“, „Zurück“, „Wiederholen“, „Stopp“). Über den Lautsprecher gilt weiterhin nur „Stopp“, weil das Mikrofon die Stimme sonst mithört.
- **Pfeiltasten im Rezept.** Mit einer Tastatur (Tablet, Chromebook) blättern die Pfeiltasten auf und ab, links und rechts wechseln zwischen Zubereitung, Notizen und Quelle.

### Geändert
- Der Rundgang auf dem Emulator prüft jetzt auch Tablet quer und hoch.

## [0.58.0] – 2026-10-23 (versionCode 99)

### Neu
- **Im Rezept wischen.** Nach links oder rechts wischen wechselt zwischen Zutaten, Zubereitung, Notizen und Quelle; die Reiter lassen sich weiter antippen.
- **Reiter „Quelle“.** Quelle, Video und Originalseiten stehen gesammelt auf einem eigenen Reiter und nicht mehr unter den Notizen. Der Reiter erscheint nur, wenn es etwas davon gibt.

### Geändert
- Im Teigrechner teilt sich das Öl die Reihe mit dem Hinweis „in % vom Mehl“ und braucht keine eigene Zeile mehr.

## [0.57.0] – 2026-10-22 (versionCode 98)

### Neu
- **Aufnehmen (Beta).** Auf der Seite „Hinzufügen“ unter „Sprache“ lässt sich ein Rezept einsprechen: erst der Titel, dann Zutaten und Zubereitung. Der Text erscheint beim Sprechen und wird bei „Fertig“ zum Entwurf, den es zu prüfen gilt. Die Erkennung läuft auf dem Handy mit dem Erkennungspaket aus den Einstellungen; das Mikrofon wird erst beim Antippen abgefragt, und die Aufnahme wird nicht gespeichert, nur der erkannte Text.

## [0.56.0] – 2026-10-22 (versionCode 97)

### Neu
- **Aus Audio übernehmen (Beta).** Eine Audiodatei auf dem Handy, zum Beispiel eine Sprachnachricht oder eine eigene Aufnahme, wird auf dem Handy erkannt und als Entwurf übernommen. Dafür wird das Erkennungspaket aus den Einstellungen unter „Spracheingabe“ gebraucht. Die Audiodatei wird nicht gespeichert, und es werden weder Ton noch Video aus anderen Quellen heruntergeladen.
- **Neues, kompakteres Aussehen.** Die Startseite zeigt das Gericht des Tages als großes Foto mit kleinen Kacheln darunter. Das Kochbuch (bisher „Sammlung“) ist eine Liste mit Zeit und Portionen je Rezept und Reitern für Alle, Favoriten und Entwürfe; links oben führt ein Startsymbol zurück zur Startseite.
- **Rezept mit Reitern.** Zutaten, Zubereitung und Notizen stehen auf eigenen Reitern, das Foto ist flacher. Beim Weiterschalten mit der Kochleiste springt die Ansicht zur Zubereitung.
- **Teigrechner übersichtlicher.** Das Ergebnis steht oben fest und rechnet mit. Werte lassen sich mit Minus und Plus ändern oder antippen und tippen. Der Vorteig ist hervorgehoben und zeigt Mehl, Wasser und Hefe des Vorteigs als Kacheln. Ein Tipp auf „Was ist Biga?“ oder „Was ist Trockenhefe?“ öffnet ein leicht durchsichtiges Fenster mit einer Erklärung; neu erklärt werden Biga, Poolish, Sauerteig, Frischhefe, Trockenhefe (Instant) und Aktive Trockenhefe.
- **Einstellungen als Liste.** Oben stehen Schalter für „Bildschirm bleibt beim Kochen an“ und „Kopfhörertasten beim Vorlesen“. Darunter zeigt jede Gruppe Symbol und Stand und öffnet sich als eigene Ansicht.
- **Hinzufügen als eigene Seite.** Die Wege sind in Gruppen geordnet (Selbst, Aus einer Quelle übernehmen, Sprache, Rechner), jeder mit einem kurzen Hinweis.

### Geändert
- „Sammlung“ heißt jetzt „Kochbuch“ (englisch „Cookbook“), auch bei „Kochbuch sichern“ und „Kochbuch wiederherstellen“. Das Kochbuch startet neu als Liste; wer das Raster gewählt hatte, behält es.
- Im Teigrechner steht der Name des Bildschirms klein in der oberen Leiste statt als Überschrift darunter.

## [0.55.0] – 2026-10-21 (versionCode 96)

### Neu
- **Speicher in den Einstellungen.** Der neue Bereich „Speicher“ zeigt, wie viel Platz die App auf dem Handy belegt: Programm, Fotos, Vorschaubilder, Rezepte, Sprachpaket, Erkennungspaket, gespeicherte Übersetzungen und Zwischenspeicher, jeweils einzeln und als Summe.
- **Aufräumen.** Sprachpaket und Erkennungspaket lassen sich dort löschen (und später neu laden), der Zwischenspeicher mit „Zwischenspeicher leeren“. Fotos und Rezepte werden nie gelöscht. Die Sicherungsdatei liegt außerhalb der App und wird nicht mitgezählt.

## [0.54.1] – 2026-10-21 (versionCode 95)

### Geändert
- **YouTube ohne Rezepttext in der Beschreibung.** Die Meldung nennt jetzt einen Ausweg: Wird die Zutatenliste im Video eingeblendet, ein Bildschirmfoto davon machen und über „Aus Foto übernehmen“ ergänzen. Titel, Link und Beschreibung bleiben wie bisher als Entwurf erhalten.
- Intern: Die Dateien, die ein Build zum Nachsehen ablegt (Bildschirmfotos, Berichte), werden auf GitHub nach 7 Tagen gelöscht, damit der Speicher nicht mehr vollläuft.

## [0.54.0] – 2026-10-17 (versionCode 94)

### Neu
- **Zeitplan für Teige.** Der Teigrechner legt bei Pizza und Brot einen Zeitplan an: Vorteig ansetzen, reifen lassen (z. B. Biga 1 bis 3 Tage im Kühlschrank), Teig kneten, gehen lassen, formen, backen. Die Phasen stehen im Rezept als Zeitplan und zusätzlich als Zubereitung.
- **„Teig starten“.** Im Rezept startet der Knopf den Ablauf. Für jede Phase zeigt die App, ob sie erledigt, aktuell oder noch offen ist, und wann es frühestens und spätestens weitergeht (im Zeitformat des Handys). „Phase abschließen“ rechnet alle folgenden Zeiten ab diesem Zeitpunkt neu; ein Irrtum lässt sich zurücknehmen.
- **Laufende Teige auf der Startseite.** Eine Kachel ganz oben zeigt jeden laufenden Teig mit der aktuellen Phase und dem nächsten Zeitpunkt. Tippen öffnet das Rezept.
- Die App meldet sich nicht von selbst (kein Wecker, keine Benachrichtigung, keine neue Berechtigung): Der Stand ist immer sichtbar, sobald die App geöffnet wird. Die Zeiten sind Richtwerte.
- Teigrechner: Die Regler sind schlanker (dünne Leiste, kleiner Daumen, kleine Marke für den Standardwert, keine Rastpunkte) und brauchen weniger Höhe.
- Rezeptansicht: Zutaten, Zubereitung und Notizen sind wieder in normaler Schrift; nur der aktuelle Schritt beim Kochen ist groß. Die Zutaten sind durch dünne gestrichelte Linien getrennt.
- Der Zeitplan ist Teil der Sicherung; ältere Sicherungen lassen sich weiter wiederherstellen. Laufende Teige bleiben auf dem Handy und kommen nicht in die Sicherung.

## [0.53.0] – 2026-10-17 (versionCode 93)

### Neu
- **Teigrechner kompakter.** Werte stehen jetzt paarweise nebeneinander (z. B. Teigkugeln und Gewicht, Wasseranteil und Salz), die Karte „Voreinstellung“ braucht weniger Platz, und es muss weniger gescrollt werden. Bei Biga, Poolish oder Sauerteig zeigt die Leiste unten jetzt auch Mehl, Wasser und Hefe des Vorteigs. Bei großer Schrift bleibt alles untereinander.
- **Einstellungen aufgeräumt.** Die Gruppen sind jetzt Karten, die sich auf- und zuklappen lassen. Zugeklappt passen alle auf einen Bildschirm; „Sammlung“ ist beim Öffnen aufgeklappt.
- **Beim Kochen größere Schrift.** Zutaten, Schritte und Notizen sind etwas größer, die Überschriften ebenso. „Große Schrift beim Kochen“ vergrößert weiter.

## [0.52.1] – 2026-10-16 (versionCode 92)

### Geändert
- **Spracheingabe als Beta gekennzeichnet.** Unter Einstellungen → Spracheingabe steht jetzt ein Hinweis: Die Spracheingabe ist noch nicht auf allen Handys getestet und kann in einer lauten Küche unzuverlässig sein. Die Tasten in der Kochleiste gehen immer.

### Behoben
- **Wiederherstellen: Fotos bleiben auch dann erhalten, wenn die eigenen Voreinstellungen des Teigrechners nicht gespeichert werden können.** Zuvor konnten in diesem seltenen Fall (z. B. Speicher voll) die gerade wiederhergestellten Rezepte ihre Fotos verlieren.

## [0.52.0] – 2026-10-16 (versionCode 91)

### Neu
- **Eigene Voreinstellungen des Teigrechners in der Sicherung.** Beim Sichern der Sammlung kommen die eigenen Voreinstellungen mit in die Sicherungsdatei. Beim Wiederherstellen, auch auf einem neuen Handy, werden sie ergänzt; vorhandene mit gleichem Namen bleiben, nichts wird gelöscht. Ältere Sicherungen lassen sich weiter wiederherstellen.

## [0.51.0] – 2026-10-16 (versionCode 90)

### Neu
- **Schlagwörter beim Übernehmen.** Hat eine Rezeptseite eine Kategorie oder Stichwörter, erscheinen sie im Entwurf unter „Schlagwörter“ als Vorschläge zum Antippen; nichts wird von selbst gesetzt. Aus einer Rezeptdatei von Moltobene kommen die Schlagwörter jetzt wieder mit, auch wenn sie in der anderen Sprache (Deutsch oder Englisch) geteilt wurden: „Hauptgerichte“ und „Main courses“ werden zum selben mitgelieferten Schlagwort.

## [0.50.0] – 2026-10-16 (versionCode 89)

### Neu
- **Große Schrift beim Kochen.** Im Menü ⋮ der Rezeptansicht schaltet „Große Schrift beim Kochen“ größere Schrift für Zutaten, Schritte und Notizen ein, unabhängig von der Schriftgröße des Handys, zum Lesen aus Armlänge. Die Wahl bleibt gemerkt und ist mit einem Häkchen sichtbar.
- **Notiz direkt in der Rezeptansicht.** Mit „Notiz hinzufügen“ bzw. „Notiz bearbeiten“ lässt sich beim Kochen festhalten, was beim nächsten Mal anders sein soll, ohne in „Bearbeiten“ zu wechseln. Eine angefangene Notiz bleibt beim Drehen des Handys erhalten. Notizen werden wie bisher nie geteilt oder übersetzt.

## [0.49.1] – 2026-10-16 (versionCode 88)

### Geändert
- **Leere Sammlung:** Der Text sagt jetzt, was möglich ist: Rezepte selbst eintippen oder aus Link, Foto oder Text übernehmen, und dass alles nur auf dem Handy bleibt.
- **Kernsatz in der App:** Unter Einstellungen → Info steht jetzt der Satz „Moltobene sammelt Kochrezepte aus allen Quellen an einem Ort, gespeichert nur auf dem eigenen Handy.“
- **Wiederherstellen:** Bei der Sicherung heißt es jetzt „Rezepte aus einer Sicherungsdatei wiederherstellen“ statt „übernehmen“; „übernehmen“ bleibt den Quellen vorbehalten.
- Die Beschreibung jedes Releases auf GitHub enthält jetzt einen kurzen englischen Absatz.

## [0.49.0] – 2026-10-16 (versionCode 87)

### Neu
- **Sammlung sortieren.** Neben der Suche gibt es ein Symbol „Sortieren“ mit zwei Möglichkeiten: „Titel A–Z“ (bisher, jetzt mit richtiger Einordnung von Umlauten und Akzenten, „Äpfel“ steht also bei A statt hinter „Zwiebelkuchen“) und „Zuletzt hinzugefügt“ (neueste Rezepte zuerst). Die Wahl bleibt gemerkt, gilt auch für Suche und Filter und ist nicht Teil der Sicherung.

## [0.48.3] – 2026-10-16 (versionCode 86)

Keine sichtbaren Änderungen an der App. Der Rundgang auf dem Emulator prüft zusätzlich eine Darstellung mit künstlich verlängerten Texten („Pseudosprache“), damit abgeschnittene Texte früher auffallen.

## [0.48.2] – 2026-10-16 (versionCode 85)

### Geändert
- **Rezeptansicht: Foto reicht bis unter die Leiste.** Oben in der Rezeptansicht ist die Leiste durchsichtig, das Foto läuft darunter, und ein weicher Verlauf hält Schriftzug und Symbole lesbar. Beim Blättern wird die Leiste wie bisher deckend. Rezepte ohne Foto und die Ansicht mit Übersetzungsbalken bleiben unverändert.

## [0.48.1] – 2026-10-16 (versionCode 84)

### Geändert
- **Hinweis im Dialog „Aus Link übernehmen“.** Der Dialog sagt jetzt zusätzlich, dass die Seite ohne Cookies und ohne Anmeldung geladen wird.

## [0.48.0] – 2026-10-14 (versionCode 83)

### Neu
- **Spracheingabe beim Kochen (Deutsch).** In der Kochleiste gibt es einen Mikrofon-Knopf neben dem Lautsprecher. Antippen schaltet das Zuhören ein, das Mikrofon bleibt dann an, bis es ausgeschaltet wird: mit dem Knopf oder mit „Mikrofon aus“, „Mikro aus“, „ausschalten“, „Ende“, „beenden“ oder „fertig“. Die Befehle sind „Weiter“, „Zurück“, „Wiederholen“, „Vorlesen“ und „Stopp“. Beim Vorlesen gilt nur „Stopp“, weil das Mikrofon das Vorlesen sonst mithört. Es zählt nur ein einzelnes Wort als Befehl; normales Gerede in der Küche soll nichts auslösen.
- **Erkennungspaket.** Die Spracheingabe braucht einmalig ein Paket (etwa 46 MB, belegt etwa 96 MB), das unter Einstellungen → Spracheingabe heruntergeladen und wieder gelöscht werden kann. Die Erkennung läuft ganz auf dem Handy; es wird nichts aufgenommen, gespeichert oder gesendet.
- **Neue Berechtigung „Mikrofon“.** Sie wird erst beim ersten Antippen des Mikrofon-Knopfes abgefragt. Das Mikrofon hört nur zu, solange der Knopf an ist, das Rezept offen und der Bildschirm an ist.

### Geändert
- Die Datenschutzerklärung nennt Mikrofon und Erkennungspaket.

## [0.47.3] – 2026-10-14 (versionCode 82)

### Geändert
- **Übersetzungsbalken bleibt oben stehen.** Der Fortschritt beim Übersetzen, der Hinweis auf die maschinelle Übersetzung und die Meldungen dazu stehen jetzt fest unter der obersten Zeile und wandern beim Blättern im Rezept nicht mehr mit nach oben weg.

## [0.47.2] – 2026-10-14 (versionCode 81)

### Geändert
- **„Vorlesen“ als Lautsprecher-Symbol.** In der Kochleiste steht rechts statt des Texts „Vorlesen“ ein Lautsprecher; beim Vorlesen wird daraus ein „Anhalten“-Symbol. Der Screenreader sagt weiterhin „Aktuellen Schritt vorlesen“ bzw. „Vorlesen anhalten“.

## [0.47.1] – 2026-10-14 (versionCode 80)

### Geändert
- **Kochleiste aufgeräumt.** „Zurück“ und „Weiter“ stehen nebeneinander, „Vorlesen“ steht getrennt davon ganz rechts. Der Knopf „Zutaten“ zum Vorlesen der Zutaten ist entfallen; bei großer Schrift entfällt auch das Symbol „Weitere Kochaktionen“. „Zurück“ und „Weiter“ stehen dann oben, „Vorlesen“ darunter rechts.

## [0.47.0] – 2026-10-14 (versionCode 79)

### Neu
- **Kopfhörertasten einstellbar.** In den Einstellungen unter „Vorlesen“ steht jetzt, was die Tasten Wiedergabe/Pause, Weiter und Zurück beim Kochen auslösen: Vorlesen starten/anhalten, nächster Schritt, vorheriger Schritt oder nichts. Das hilft bei Kopfhörern, die Tipp-Gesten selbst umwandeln: Welche Geste welchen Befehl sendet, legt der Kopfhörer fest, oft in dessen eigener App; in Moltobene lässt sich jetzt wählen, was dieser Befehl bewirkt.

### Geändert
- Der Hinweistext zu den Kopfhörertasten sagt nicht mehr, dass zwei Drücke „Weiter“ und drei „Zurück“ sind. Das gilt nur für manche Kopfhörer mit Kabel.

## [0.46.1] – 2026-10-14 (versionCode 78)

Keine sichtbaren Änderungen an der App. Vorbereitung der Spracheingabe: Das Erkennungspaket für Deutsch lässt sich nachvollziehbar bauen, prüfen und von der App sicher entpacken. Es gibt noch keinen Knopf dafür und noch keine Berechtigung.

## [0.46.0] – 2026-10-14 (versionCode 77)

### Neu
- **Teigrechner: eine Bedienung pro Wert.** Jeder Wert hat jetzt immer einen Regler mit der Zahl darüber, die sich antippen und tippen lässt. Der Umschalter „Zahlen | Regler“ ist weg. Plus und Minus gibt es nur noch bei kleinen ganzen Zahlen wie der Anzahl.
- **„Standard“ nur, wenn der Wert abweicht:** Weicht ein Wert vom Standard ab, steht eine Zeile „Standard 250 g“ mit „Auf Standard“ darunter. Beim Standardwert bleibt das Feld ruhig, der Standard ist weiter als Marke auf dem Regler zu sehen.

## [0.45.0] – 2026-10-14 (versionCode 76)

### Neu
- **Kochleiste zeigt den Schritt:** Über den Knöpfen steht „Schritt 2 von 5“, sobald ein Schritt markiert ist. „Weiter“ ist jetzt der betonte Knopf, denn beim Kochen wird er am häufigsten gebraucht. Der aktuelle Schritt hat zusätzlich einen kräftigen Balken am linken Rand, nicht nur eine Hintergrundfarbe.
- **Große Schrift:** Bei großer Schrift stehen die Knöpfe in zwei Reihen (Zurück und Weiter, darunter Vorlesen). „Zutaten vorlesen“ liegt dann hinter dem Symbol „Weitere Kochaktionen“.
- **Niedrigeres Foto:** Das Foto in der Rezeptansicht ist höchstens so hoch wie 3 zu 5 der Breite, höhere Fotos werden zugeschnitten. Zutaten und Schritte rücken dadurch weiter nach oben. Antippen öffnet das ganze Foto wie bisher.

## [0.44.0] – 2026-10-13 (versionCode 75)

### Neu
- **Hinweise beim Übernehmen bleiben sichtbar:** Der Hinweis „Prüfen, ob alles an der richtigen Stelle steht“ steht jetzt ganz oben im Formular, mit Symbol, und nicht mehr unter dem Foto. Er geht erst mit dem Speichern.
- **Fehler beim Übernehmen als Karte statt kurzer Meldung:** Konnte eine Seite oder Datei nicht gelesen werden, bleibt die Meldung mit Warnsymbol stehen, bis sie geschlossen wird. Bei Links ohne Verbindung, Zeitüberschreitung oder Serverfehler gibt es dazu „Erneut versuchen“. Der Link bleibt als Quelle gespeichert.
- Die Wege „Aus Link / Foto / Text übernehmen“ im Formular brechen in die nächste Zeile um und sind nicht mehr abgeschnitten.

## [0.43.0] – 2026-10-13 (versionCode 74)

### Neu
- **Neue Startseite mit Foto:** „Was koche ich heute?“ ist jetzt die größte Kachel und zeigt das Foto des vorgeschlagenen Rezepts (ohne Foto eine ruhige Fläche mit dem Anfangsbuchstaben). Tippen öffnet das Rezept, der Knopf daneben zeigt ein anderes.
- Die Kachel „Rezepte“ heißt jetzt „Sammlung“ und zeigt darunter die zuletzt geöffneten Rezepte als kleine Bilder. Die doppelte Zeile „Zuletzt geöffnet“ ist weg.
- Teigrechner und Grundrezepte stehen als zwei schmale Kacheln nebeneinander, jede mit eigenem Symbol und kürzerem Text; bei großer Schrift untereinander.

## [0.42.1] – 2026-10-13 (versionCode 73)

### Behoben
- **Kopfhörertasten reagierten bei manchen Handys gar nicht.** Android leitet die Tasten nur an Apps weiter, die selbst Ton ausgeben. Solange die Kopfhörertasten aktiv sind, läuft jetzt ein stummer Ton im Hintergrund der offenen Rezeptansicht (ohne Lautstärke, ohne Berechtigung). Er endet mit dem Verlassen der Ansicht oder wenn der Bildschirm ausgeht.

## [0.42.0] – 2026-10-13 (versionCode 72)

### Neu
- **Kopfhörertasten beim Vorlesen.** Wurde in einem Rezept einmal das Vorlesen gestartet, steuern Wiedergabe/Pause, Weiter und Zurück am Kopfhörer (oder an der Smartwatch) das Vorlesen. Ein Doppeldruck auf die Kopfhörertaste ist der nächste Schritt, ein dreifacher der vorherige; „Weiter“ und „Zurück“ lesen den Schritt gleich vor. Das läuft nur, solange das Rezept offen und der Bildschirm an ist, ohne Dienst und ohne neue Berechtigung. Solange das Rezept offen ist, bekommt eine Musik-App diese Tasten nicht. In den Einstellungen unter „Vorlesen“ lässt sich das abschalten.

### Geändert
- **Teigwissen im Teigrechner.** Die Artikel öffnen sich jetzt über ein Info-Symbol in der obersten Zeile des Teigrechners. Die Kachel „Teigwissen“ auf der Startseite entfällt.

## [0.41.0] – 2026-10-13 (versionCode 71)

### Neu
- **Teigwissen.** Auf der Startseite gibt es die neue Kachel „Teigwissen“ mit drei Artikeln zum Nachschlagen, in Deutsch und Englisch:
  - **Mehltypen in Deutschland, Österreich, der Schweiz und Italien.** Pro Land eine Liste der gebräuchlichen Bezeichnungen mit Bedeutung und Verwendung. Ausdrücklich ohne Gleichsetzung der Länder („Type 405 gleich 00“ gibt es nicht). Erklärt, dass das „W“ in Österreich für Weizen steht (W480), in Italien dagegen die Backkraft meint.
  - **Weizen, Dinkel, Roggen und Vollkorn.** Wie sich die Getreidearten im Teig verhalten, dazu grobe Nährwerte je 100 g als gerundete Spannen („Richtwert“, keine Ernährungsberatung).
  - **Gluten, Eiweiß und Backkraft.** Warum Teig elastisch wird und was Kneten, Wasser, Salz und Gehzeit am Kleber ändern.
- Die Zahlen und Zuordnungen sind zusammengefasst und gerundet; die Verpackung des Herstellers geht vor. Quellen und offene Punkte stehen unter `docs/recherche/`.

## [0.40.0] – 2026-10-13 (versionCode 70)

### Neu
- **Vorlesen: Stimme, Tempo und Tonhöhe.** In den Einstellungen gibt es den Abschnitt „Vorlesen“. Für Deutsch und Englisch lässt sich eine Stimme aus den auf dem Handy installierten Stimmen wählen, die ohne Internet funktionieren; Regionen wie „Deutsch (Österreich)“ ersetzen „mit Akzent“. Zu jeder Stimme gibt es eine Hörprobe. Tempo und Tonhöhe lassen sich mit Plus und Minus einstellen oder mit den Voreinstellungen „Entspannt“, „Normal“ und „Lebhaft“ wählen. Die Auswahl bleibt auf dem Handy und wird beim Vorlesen verwendet; fehlt die gewählte Stimme später, nimmt die App die beste passende und weist in der Kochleiste darauf hin. Hinweis: Die Sprachausgabe von Android meldet weder Geschlecht noch Charakter einer Stimme, dazu gibt es deshalb keine Auswahl.
- **Teigrechner: Nachfrage vor dem Ersetzen.** Wurden Werte geändert, fragt ein kurzes Fenster nach, bevor eine Voreinstellung sie ersetzt. Zuvor lassen sie sich mit „Als Voreinstellung speichern“ merken.

## [0.39.1] – 2026-10-13 (versionCode 69)

### Geändert
- **Hinweise „Was bewirkt das?“ überarbeitet** nach der fachlichen Prüfung: Zahlen sind jetzt als grobe Orientierung gekennzeichnet, der Wasseranteil ist definiert (Wasser in Prozent vom gesamten Mehl, Vorteig zählt mit), die Salzangaben nennen keine pauschale Regel mehr, die Ölwirkung ist neutraler beschrieben, die feste Grenze für den Kühlschrank ist entfernt, und beim Vorteig stehen Temperatur zur Reifezeit, der Bezug des Mehlanteils und der Unterschied zum Sauerteig.
- Die Karte „Voreinstellung“ sagt jetzt, dass eine Voreinstellung ein Startpunkt und keine garantierte Rezeptur ist.

## [0.39.0] – 2026-10-13 (versionCode 68)

### Neu
- **Teigwissen: „Was bewirkt das?“ im Teigrechner.** An den Karten „Teig“, „Hefe“ und „Vorteig“ steht ein Fragezeichen. Es öffnet kurze Hinweise zu Wasseranteil, Salz, Öl, Hefe und Gehzeit sowie Vorteig: was der Wert bewirkt, welche Werte üblich sind und worauf zu achten ist. Alle Zahlen sind Richtwerte; die Texte sind in beiden Sprachen einzeln geschrieben und lassen sich bei großer Schrift scrollen.

## [0.38.1] – 2026-10-13 (versionCode 67)

### Behoben
- **Meldungen bei großer Schrift lesbar:** Bei großer Schrift stand die Aktion neben dem Text, und Wörter brachen mitten im Wort um, etwa bei „Keine Stimme für Deutsch …“. Jetzt steht die Aktion unter dem Text, und die Meldung zum Vorlesen ohne Stimme ist kürzer. Das gilt für alle Meldungen der App.

## [0.38.0] – 2026-10-12 (versionCode 66)

### Neu
- **Teigrechner: Voreinstellungen.** Bei Pizza und Brot steht oben die Karte „Voreinstellung“ mit Pfeilen zum Durchschalten; Antippen des Namens öffnet die Liste. Mitgeliefert sind für Pizza „Standardwerte“, „Neapolitanisch“ und „Pizza vom Blech“, für Brot „Standardwerte“, „Weißbrot“ und „Brot mit Poolish“. Eine Voreinstellung setzt Wasseranteil, Salz, Öl, Hefe und Vorteig; Anzahl und Gewicht bleiben. Ändert sich danach ein Wert, steht dort „Eigene Werte“, die mitgelieferten bleiben unverändert.
- **Eigene Voreinstellungen.** Mit „Als Voreinstellung speichern“ lassen sich die aktuellen Werte unter einem eigenen Namen merken (bis zu 20 je Teigart) und mit „Voreinstellung löschen“ wieder entfernen. Sie bleiben auf dem Handy und sind noch nicht Teil der Sicherungsdatei.
- Die mitgelieferten Werte sind gerundete Richtwerte und können je nach Mehl und Ofen abweichen; sie lassen sich jederzeit ändern.

## [0.37.1] – 2026-10-12 (versionCode 65)

### Geändert
- **Startseite neu geordnet:** Die Kacheln stehen jetzt in der Reihenfolge „Rezepte“, „Teigrechner“, „Grundrezepte“, „Was koche ich heute?“ und „Zuletzt geöffnet“.
- **„Was koche ich heute?“ schmaler:** Die Kachel ist nur noch eine Zeile hoch und zeigt den Titel des vorgeschlagenen Rezepts. Tippen auf die Kachel öffnet das Rezept, der Knopf mit dem Pfeil rechts zeigt ein anderes.

## [0.37.0] – 2026-10-12 (versionCode 64)

### Neu
- **Teigrechner: Regler.** Über den Feldern steht der Schalter „Zahlen | Regler“. Mit „Regler“ erscheint unter jedem passenden Wert ein Regler, der den üblichen Bereich zeigt (etwa 50 bis 90 % beim Wasseranteil); die Zahl im Feld bleibt immer sichtbar und lässt sich weiter eintippen, auch außerhalb des Reglerbereichs. Eine Marke zeigt den Standardwert. Bei wenigen Stufen rastet der Regler ein; die Hefe läuft auf einer gestauchten Skala, damit kleine Mengen treffbar sind. Die Wahl wird gemerkt.
- **Teigrechner: Auswahlfelder.** Die Kuchenart steht in einem Auswahlfeld statt in sechs Chips. Bei großer Schrift sind auch Hefeart und Vorteig Auswahlfelder; bei normaler Schrift bleiben es die schnellen Chips.

## [0.36.0] – 2026-10-12 (versionCode 63)

### Neu
- **Teigrechner: Plus und Minus.** Jeder Wert (Anzahl, Gewicht, Wasseranteil, Salz, Öl, Hefe, Vorteig, bei Pasta und Kuchen alle Anteile und Maße) hat neben dem Eingabefeld die Knöpfe „−“ und „+“ für die Feineinstellung mit passender Schrittweite, etwa 1 % beim Wasseranteil oder 0,1 % beim Salz. An den Grenzen bleibt der Wert stehen.
- **Standardwerte markiert.** Unter jedem Wert steht „Standard“ oder, wenn er abweicht, „Standard: 65 %“; ein Knopf setzt den einzelnen Wert auf den Standard zurück (zusätzlich zu „Zurücksetzen“ für alles).
- **Übersichtlichere Ergebnisleiste.** Über „Als Rezept speichern“ steht die Überschrift des Ergebnisses fett, darunter die Gesamtmengen als Kacheln mit großer Menge und Namen (seitlich zu verschieben). Bei großer Schrift stehen die Gesamtmengen als Liste im Formular.
- Die Eingabefelder stehen untereinander über die volle Breite. Die zuletzt benutzten Werte werden erst nach einer kurzen Pause gemerkt.

## [0.35.0] – 2026-10-12 (versionCode 62)

### Neu
- **Grundrezepte:** Auf der Startseite gibt es die Kachel „Grundrezepte“ mit zehn bewährten Rezepten: Tomatensauce, Pfannkuchenteig, Béchamelsauce, Mürbeteig (3-2-1), Kartoffelpüree, Vinaigrette, Gemüsebrühe, Spätzleteig, Pesto Genovese und Vanillesauce. Antippen zeigt Zutaten und Zubereitung, „Übernehmen“ legt daraus ein ganz normales Rezept in der Sammlung an (Quelle „Moltobene“, mit Portionen, Schlagwörtern und Hinweisen zu Haltbarkeit und Sicherheit), das sich danach bearbeiten, umrechnen und übersetzen lässt. Ist ein Grundrezept schon übernommen, fragt die App mit „Öffnen“ oder „Trotzdem übernehmen“ nach. Die Texte sind eigens auf Deutsch und Englisch geschrieben; ihre Herkunft steht in `docs/recherche/2026-10-12-grundrezepte.md`.
- **Schlagwörter:** Beim Bearbeiten lassen sich dreizehn mitgelieferte Schlagwörter antippen – Hauptgerichte, Beilagen, Vorspeisen, Suppen, Salate, Saucen, Pastagerichte, Aufläufe, Desserts, Brot, Kuchen, Pizza und Grundrezepte – und eigene hinzufügen (bis zu 20 je Rezept). Ein eigenes Schlagwort, das einem mitgelieferten entspricht, wird zu diesem. Eigene Schlagwörter werden nie übersetzt; mitgelieferte erscheinen in der Sprache der App.
- **Anzeige:** In der Rezeptansicht stehen die Schlagwörter unter dem Titel.
- **Filter in der Sammlung:** Neben „Alle“, „Favoriten“ und „Entwürfe“ gibt es für jedes verwendete Schlagwort eine Auswahl mit der Anzahl der Rezepte („Saucen · 12“). Mehrere Schlagwörter zugleich zeigen nur Rezepte, die alle haben. Bei großer Schrift steht statt der Auswahl eine Schaltfläche „Schlagwort: Alle“ mit einer Liste.
- **Teilen:** In der Rezeptdatei stehen die Schlagwörter als Stichwörter, mitgelieferte in der Sprache der App.

## [0.34.0] – 2026-10-12 (versionCode 61)

### Neu
- **Kochleiste im Rezept:** Unten stehen „Zurück“, „Vorlesen“, „Weiter“ und „Zutaten“. „Weiter“ und „Zurück“ gehen durch die Schritte und scrollen den aktuellen Schritt ins Bild; nach dem letzten Schritt erscheint „Letzter Schritt“. „Vorlesen“ liest den aktuellen Schritt vor, nochmals antippen („Anhalten“) beendet es; „Zutaten“ liest die noch nicht abgehakten Zutaten in den angezeigten Mengen vor. Gelesen wird nur auf Antippen, mit der Sprachausgabe des Handys und nur mit Stimmen, die ohne Internet funktionieren, in der Sprache des gezeigten Rezepttextes. Fehlt eine solche Stimme, erklärt eine Meldung ehrlich, was fehlt, und führt zu den Einstellungen des Handys. Das Vorlesen hält an, wenn die Ansicht verlassen wird, der Bildschirm ausgeht oder ein Anruf kommt. Mengen und Einheiten werden ausgeschrieben („2 EL“ als „2 Esslöffel“, „≈“ als „etwa“). Dafür braucht die App keine Berechtigung.
- **Startseite: „Was koche ich heute?“** Die Kachel schlägt ein Rezept aus der eigenen Sammlung vor, Favoriten werden bevorzugt, Entwürfe nie. „Kochen“ öffnet das Rezept, „Anderes Rezept“ zeigt ein anderes. Ohne Rezepte führt die Kachel zu „Rezept hinzufügen“.
- **Startseite: „Zuletzt geöffnet“:** Die bis zu fünf zuletzt geöffneten Rezepte, das neueste zuerst. Die Liste bleibt nur auf dem Handy, sie ist nicht in der Sicherung und wird nie geteilt.

## [0.33.0] – 2026-10-12 (versionCode 60)

### Neu
- **Startseite:** Beim Öffnen der App erscheint nicht mehr gleich die Rezeptliste, sondern eine Startseite mit großen Kacheln: „Rezepte“ (mit der Anzahl der Rezepte) führt in die Sammlung, „Teigrechner“ öffnet den Teigrechner. Hinzufügen und Einstellungen sind wie in der Sammlung zu erreichen. Die Zurück-Taste führt aus der Sammlung zur Startseite, von dort beendet sie die App. Der Teigrechner bleibt zusätzlich unter „Hinzufügen“. Bei großer Schrift untereinander und scrollbar.
- **Einstellung „Start“:** Unter „Beim Öffnen der App“ lässt sich „Startseite“ (Standard) oder „Rezepte“ wählen. Mit „Rezepte“ beginnt die App wie bisher in der Sammlung, die Startseite liegt dann dahinter.
- Geteilte Rezepte, Links und Dateien öffnen sich beim Start wie bisher gleich zum Übernehmen.

## [0.32.0] – 2026-10-12 (versionCode 59)

### Neu
- **Teigrechner für Pasta und Kuchen:** Zur Teigart kommen „Pasta“ und „Kuchen“. Pasta gibt es als Eierteig (auch nur mit Eigelb, mit oder ohne Hartweizengrieß) und als Wasserteig, z. B. Grieß und Wasser für Orecchiette. Die Mengen richten sich nach Portionen und Mehl je Portion; bei Eiern steht dazu „etwa 4 Eier“.
- **Kuchen in sechs Arten:** Rührteig, Biskuit, Mürbeteig, Hefeteig (auch für Hefezopf), Brandteig und Quark-Öl-Teig. Die Mehlmenge folgt der Backform (rund oder eckig, in cm oder Zoll, nach der Fläche wie bei „Backform umrechnen“) oder wird direkt eingegeben. Alle Angaben sind Richtwerte; die Backzeit rechnet die App nie um, ein Hinweis erinnert an die Stäbchenprobe.
- Wie bei Pizza und Brot gibt „Als Rezept speichern“ einen Entwurf. Bei Kuchen steht die Backform als Einheit im Rezept, sodass „Umrechnen … nach Backform“ sie gleich erkennt. Die zuletzt benutzten Werte merkt sich der Rechner für jede Art getrennt.

## [0.31.0] – 2026-10-12 (versionCode 58)

### Neu
- **Neue Sammlung:** Die Rezepte erscheinen als Karten mit großem Foto, zwei nebeneinander. Rezepte ohne Foto bekommen eine ruhige Fläche mit dem Anfangsbuchstaben. Ein Umschalter neben der Suche wechselt zwischen Karten und Liste, die Wahl bleibt gemerkt. Das Suchfeld ist schlanker, und darunter stehen die Filter „Alle“, „Favoriten“ und „Entwürfe“, sobald es Favoriten oder Entwürfe gibt.
- **Ein Knopf für alles:** Unten rechts steht „Hinzufügen“. Er öffnet die Wege Rezept eintippen, Aus Link, Aus Foto, Aus Text und Aus Datei übernehmen sowie den Teigrechner. Oben bleiben der Schriftzug und die Einstellungen; bei großer Schrift verschwindet der Schriftzug nicht mehr.
- **Favoriten:** In der Rezeptansicht gibt es im Menü „Als Favorit markieren“. Favoriten tragen ein Herz und lassen sich filtern.
- **Teigrechner neu gestaltet:** Die Eingaben stehen in Karten (Teig, Hefe, Vorteig), Anzahl und Gewicht nebeneinander, die Teigart wird oben umgeschaltet. Unten bleiben die Summen („594 g Mehl · 386 g Wasser · …“) und „Als Rezept speichern“ immer sichtbar, auch beim Ändern der Eingaben. Mit Vorteig steht die Aufteilung in einer eigenen Karte.
- **Rezeptansicht:** Portionen und „Umrechnen …“ stehen zusammen in einer Karte, die Zutaten ebenfalls. Das Foto hat weiche Ecken. Beim Bearbeiten stehen „Aus Link / Foto / Text übernehmen“ als kleine Schaltflächen in einer Zeile.

### Behoben
- Zwischenüberschriften im Entwurf aus dem Teigrechner hatten zwei Doppelpunkte; in den Feldern des Teigrechners steht im Deutschen das Dezimalkomma.

## [0.30.0] – 2026-10-11 (versionCode 57)

### Neu
- **Teigrechner für Pizza und Brot:** Neues Rechner-Symbol oben in der Sammlung. Anzahl und Gewicht der Teigkugeln bzw. Laibe, Wasseranteil, Salz, Öl und Hefe eingeben, auf Wunsch mit Vorteig (Biga, Poolish oder Sauerteig). Die App rechnet aus, wie viel Mehl, Wasser, Salz und Hefe nötig sind, getrennt nach Vorteig und Hauptteig.
- Frischhefe, Trockenhefe (Instant) und aktive Trockenhefe sind wählbar; die gleichwertige Menge der anderen Hefearten steht dabei.
- „Als Rezept speichern“ legt einen Entwurf an, der sich wie jedes Rezept umrechnen, teilen und ergänzen lässt. Die Zubereitung wird dort dazugeschrieben. Die zuletzt benutzten Werte merkt sich der Rechner auf dem Handy.
- Unmögliche Eingaben werden am Feld erklärt, etwa wenn der Vorteig mehr Wasser bräuchte, als der ganze Teig haben soll.

## [0.29.0] – 2026-10-11 (versionCode 56)

### Neu
- **Backform umrechnen:** „Umrechnen …“ hat jetzt „Nach Backform“. Zur Wahl stehen rund mit Durchmesser oder eckig mit Länge × Breite, in cm oder Zoll. Die Mengen richten sich nach der Fläche der Form: Von Ø 26 cm auf Ø 28 cm sind es etwa 16 % mehr, nicht 8 %. Steht die Backform im Rezept eindeutig da, etwa „Springform (Ø 26 cm)“ oder „26er Springform“, ist sie vorausgefüllt; sonst wird sie eingetippt. Die App rät nie still. Bei Zoll steht die Form zusätzlich in Zoll, z. B. „Ø 23 cm (9 Zoll)“.
- Der Hinweis nennt beide Formen und sagt ehrlich: „Die Backzeit kann sich ändern – früher prüfen, ob der Kuchen durch ist.“ Backzeit und Temperatur rechnet die App nie um. Das gespeicherte Rezept ändert sich nicht.

## [0.28.4] – 2026-10-11 (versionCode 55)

### Geändert
- Keine sichtbaren Änderungen an der App. Der Prüflauf auf GitHub liest die Messwerte der Testsammlung jetzt richtig aus dem Protokoll des Handys.

## [0.28.3] – 2026-10-11 (versionCode 54)

### Geändert
- Keine sichtbaren Änderungen an der App. Der Prüflauf auf GitHub stolpert nicht mehr über das Leeren des Protokolls auf Android 8.

## [0.28.2] – 2026-10-11 (versionCode 53)

### Geändert
- Keine sichtbaren Änderungen an der App. Für die Qualitätsprüfung gibt es einen neuen Prüflauf auf GitHub (von Hand zu starten): ein virtuelles Android-8-Handy mit wenig Arbeitsspeicher, eine Testsammlung mit 1.000 Rezepten mit Fotos und Messungen von Start, Blättern und Suchen. Dazu läuft eine Prüf-Fassung, die so verkleinert ist wie die veröffentlichte App, auf Abstürze.

## [0.28.1] – 2026-10-11 (versionCode 52)

### Behoben
- **Foto übernehmen bei großer Schrift:** In „Bereich auswählen“ behält das Foto jetzt mindestens die halbe Bildschirmhöhe, die ganze Seite lässt sich scrollen, und die Knöpfe stehen untereinander. In der Seitenübersicht brechen die Knopftexte nicht mehr mitten im Wort um. In „Aus Text übernehmen“ steht das Eingabefeld vor dem langen Hinweis und ist gleich zu sehen.

### Geändert
- Die Hinweise bei „Aus Foto übernehmen“ sind aktuell: Alle Seiten werden zusammen gelesen, einen Bereich braucht es nur, um etwas auszulassen, z. B. Werbung auf einem Bildschirmfoto. Der Hinweis auf zwei Spalten entfällt, weil die Texterkennung sie seit Version 0.14.0 selbst trennt.
- Einheitlich „Bereich auswählen“ statt „wählen“.

## [0.28.0] – 2026-10-11 (versionCode 51)

### Neu
- **Umrechnen …:** Unter den Portionen steht „Umrechnen …“. Ein Fenster bietet „Nach Portionen“ und „Nach Zutat“. Bei „Nach Zutat“ wird eine Zutat gewählt und die Menge eingetippt, die vorhanden ist, z. B. 300 g statt 200 g Mehl; alle anderen Mengen rechnen mit. Das geht auch bei Rezepten ohne Portionsangabe, etwa vielen Kuchen. Die Zutat, nach der gerechnet wird, zeigt genau die eingetippte Menge. Eingaben wie 0 oder unsinnig große Werte werden abgelehnt.
- Portionen lassen sich bis 999 umrechnen (bisher 99). Wird nach einer Zutat umgerechnet, stehen bei krummen Portionen „etwa“ und die gerundete Zahl.
- „Zurücksetzen“ zeigt wieder die Mengen des Rezepts. Das gespeicherte Rezept ändert sich nie.

## [0.27.2] – 2026-10-10 (versionCode 50)

### Geändert
- Keine sichtbaren Änderungen an der App. Zwei Prüfwerkzeuge, mit denen die App vor jeder Veröffentlichung automatisch getestet wird, sind auf dem neuesten Stand. Sie sind nicht Teil der App, die auf dem Handy installiert wird.

## [0.27.1] – 2026-10-09 (versionCode 49)

### Behoben
- **Übersetzung ließ Zutatenzeilen mit Brüchen im Original:** Eine Zeile wie „½ cup (80 grams) all-purpose flour, plus extra for dusting the pasta“ blieb englisch, weil die Übersetzung „½“ als „1/2“ oder „0,5“ schrieb und die Mengenprüfung das für eine Änderung hielt. Brüche in anderer Schreibweise („½“, „1/2“, „0,5“, „1½“, „1 1/2“) gelten jetzt als dieselbe Menge; echte Abweichungen (z. B. ¼ statt ½) werden weiterhin abgelehnt. Bereits übersetzte Rezepte werden einmal neu übersetzt, wenn die Übersetzung das nächste Mal angezeigt wird.

## [0.27.0] – 2026-10-09 (versionCode 48)

### Neu
- **Bildschirm in der Rezeptansicht:** In den Einstellungen gibt es den neuen Abschnitt „Kochen“. Dort lässt sich wählen, ob der Bildschirm in der Rezeptansicht anbleibt (wie bisher), 15 oder 30 Minuten nach dem letzten Tippen ausgeht oder sich wie das Handy verhält. Jede Berührung, auch beim Blättern, lässt die Zeit neu beginnen. Die App braucht dafür keine neue Berechtigung.
- **Backform als Rezeptmenge:** Angaben wie „Springform Ø 26 cm“, „Für eine 26er Springform“, „Blech 30 x 40 cm“ oder “One 9-inch cake” werden jetzt richtig gelesen, aus Internetseiten, Rezeptdateien, Text und Fotos. Größen wie „26 cm“ zählen nicht mehr als Portionen (bisher wurden daraus z. B. 26 Portionen). Ist etwas unklar, bleiben die Portionen leer, statt geraten zu werden. Eine Backform ohne Anzahl steht trotzdem beim Rezept und wird beim Teilen mitgegeben. Zwischen − und + steht jetzt z. B. „Springform (Ø 26 cm): 2“.
- **Lizenz:** Moltobene ist jetzt ausdrücklich freie Software unter der GNU General Public License v3.0 (GPL-3.0). Sie steht unter Einstellungen → Info → „Open-Source-Lizenzen“ an erster Stelle.

### Geändert
- **Sinnvoll gerundet beim Umrechnen:** Beim Ändern der Portionen werden Stückangaben auf ½ gerundet (unter 1 auf ¼), Gramm und Milliliter ab 100 auf 5, ab 10 auf ganze Gramm und darunter auf 0,5. Statt „3,75 Eier“ steht also „≈ 4 Eier“. Gerundete Mengen beginnen mit „≈“, der Screenreader liest „etwa …, umgerechnet“. Stückzahlen stehen als Bruch da, z. B. „1½ Zwiebeln“. Löffel, Tassen, Liter und Kilo werden weiterhin genau umgerechnet. Das gespeicherte Rezept bleibt wie immer unverändert.
- **Packungen in Klammern werden mitgerechnet:** „21 g Frischhefe (½ Würfel)“ wird beim Verdoppeln zu „42 g Frischhefe (1 Würfel)“. Würfel, Päckchen und Packungen werden nur als Anzahl umgerechnet, nie in Gramm.
- **Übersetzung kennt mehr Küchenwörter:** Begriffe zum Backen wie Backform, Kastenform, Blech, Teigkugel, Nudelholz, Küchenmaschine, Gehzeit, Umluft und Ober-/Unterhitze werden jetzt richtig übersetzt, ins Englische mit amerikanischen Wörtern wie “powdered sugar”, “heavy cream” und “green onions”. Aufgenommen wurde nur, was in Probesätzen nachweislich besser wurde. Bereits übersetzte Rezepte werden dafür einmal neu übersetzt, wenn die Übersetzung das nächste Mal angezeigt wird.
- Kleine Textkorrekturen, z. B. lautet der Hinweis im Feld „Portionen“ jetzt „z. B. Stück, Springform Ø 26 cm“.

## [0.26.0] – 2026-10-08 (versionCode 47)

### Neu
- **Darstellung wählbar:** In den Einstellungen gibt es den neuen Abschnitt „Darstellung“. Unter „Hell oder dunkel“ lässt sich „Wie das Handy“ (wie bisher), „Hell“ oder „Dunkel“ wählen, unabhängig von der Einstellung des Handys.
- **Fünf Farbwelten:** Unter „Farben“ stehen „Schiefer“ (wie bisher), „Kobalt“, „Salbei“, „Terrakotta“ und „Safran“ zur Auswahl, jede hell und dunkel. Alle sind gleich gut lesbar wie „Schiefer“. Die ganze App wechselt sofort. M und B im Schriftzug MOLTOBENE bleiben immer im Blau des Logos.

### Behoben
- **Rezepte von Blogs ohne Überschrift „Zutaten“:** Manche Seiten leiten die Zutaten mit einem Satz ein, z. B. „For this recipe, you will need:“ (so bei pastagrammar.com), statt „Ingredients“ darüberzuschreiben. Dort meldete „Aus Link übernehmen“ bisher „kein Rezept gefunden“. Jetzt werden solche Einleitungen erkannt, auch auf Deutsch („Für dieses Rezept brauchst du:“), Italienisch, Französisch und Spanisch. Lange Zutatenzeilen mit Erklärung in Klammern bleiben Zutaten, „…, to taste“ bleibt hinten stehen, und „Back to blog“ oder Kommentare unter dem Rezept kommen nicht mehr in die Zubereitung.

## [0.25.0] – 2026-10-08 (versionCode 46)

### Neu
- **Alle Links aus der Videobeschreibung zur Auswahl:** Beim Übernehmen eines YouTube-Videos stehen jetzt alle Links aus der Beschreibung zur Auswahl, der wahrscheinlichste Link zum Rezept oben. Links zu Instagram, Facebook, TikTok, Amazon, anderen Shops und anderen Videos werden weggelassen, dort steht nie das Rezept. Geladen wird erst der angetippte Link. Steht dort kein Rezept, bleibt die Auswahl stehen und ein anderer Link lässt sich versuchen.
- **Neues Feld „Video“:** Der Link zum YouTube-Video wird getrennt von der Quelle gespeichert. Wird das Rezept von einer Internetseite übernommen, ist diese Seite die Quelle und das Video steht unter „Video“. Das Feld lässt sich beim Bearbeiten auch selbst ausfüllen. In der Rezeptansicht ist der Link antippbar. Er kommt in die Sicherung und wird beim Teilen mitgegeben (Notizen weiterhin nie).

### Geändert
- Im Dunkelmodus sind M und B im Schriftzug MOLTOBENE jetzt kräftiger blau und näher am Blau des Logos, aber weiterhin gut lesbar.

## [0.24.0] – 2026-10-08 (versionCode 45)

### Geändert
- **Symbole oben statt großer Knöpfe:** In der Sammlung stehen „Rezept hinzufügen“ (+) und „Rezept übernehmen“ jetzt als Symbole oben neben MOLTOBENE, vor den Einstellungen. Die beiden großen Knöpfe unten rechts sind weg, so verdecken sie keine Rezepte mehr. In der leeren Sammlung bleiben die beiden Knöpfe in der Mitte. Der Screenreader liest bei den Symbolen „Rezept hinzufügen“ und „Rezept übernehmen“.
- **MOLTOBENE auf jedem Bildschirm:** Der Schriftzug steht jetzt oben überall, auch in den Einstellungen, beim Bearbeiten und bei den Open-Source-Lizenzen. Darunter steht groß, wo man gerade ist, z. B. „Einstellungen“ oder „Rezept bearbeiten“. Bei der Seitenübersicht, „Bereich auswählen“ und dem Vollbild steht der Name klein direkt unter MOLTOBENE, damit das Foto möglichst viel Platz hat.
- **Schriftzug wie im Logo:** MOLTOBENE ist fett, M und B sind blau wie im App-Symbol. Im Dunkelmodus ist das Blau heller, damit es gut lesbar bleibt.

## [0.23.1] – 2026-10-08 (versionCode 44)

### Geändert
- **Neues App-Symbol:** ein weißes „MB“ mit Lächeln auf Kobaltblau, rundherum kleine Zeichen für die Quellen der Rezepte: Kochbuch, Foto, Kamera, Internet, Video und Datei. Ab Android 13 passt sich das Symbol auf Wunsch den Farben des Handys an („Designbasierte Symbole“).

## [0.23.0] – 2026-10-08 (versionCode 43)

### Geändert
- **MOLTOBENE oben:** Die Sammlung heißt oben jetzt MOLTOBENE statt „Sammlung“. Auch in der Rezeptansicht steht MOLTOBENE oben in der Leiste und bleibt beim Blättern stehen. Der Screenreader liest „Moltobene“. Ist bei sehr großer Schrift zu wenig Platz, fällt der Name in der Rezeptansicht weg, statt abgeschnitten zu werden.
- **Umschalter „DE | EN“ oben in der Leiste:** Er bleibt beim Blättern sichtbar, auch mitten in der Zubereitung. Die Originalsprache ist mit einem Sternchen markiert, z. B. „DE* | EN“. Die gewählte Sprache ist ausgefüllt und fett. Fortschritt und Hinweise zur Übersetzung stehen weiter unter dem Titel.
- **Teilen im Menü:** In der Rezeptansicht steht „Rezept teilen“ jetzt als erster Eintrag im Menü ⋮, damit oben Platz für MOLTOBENE und den Umschalter ist.
- Der Hinweis unter einer Übersetzung ist kürzer: „Maschinell übersetzt. Mit dem Original vergleichen.“

### Behoben
- Im Umschalter brach „DE · Original“ auf zwei Zeilen um, dadurch waren die beiden Hälften unterschiedlich hoch.

## [0.22.0] – 2026-10-07 (versionCode 42)

### Neu
- **Sprache des Rezepts wählen:** Beim Bearbeiten steht unter der Quelle das Feld „Sprache des Rezepts“. Zur Wahl stehen „Automatisch erkennen“ sowie Deutsch, English, Italiano, Français und Español, jeweils mit ihrem eigenen Namen. Die Sprache bestimmt, wie Mengen beim Umrechnen der Portionen gelesen werden und ob der Umschalter „DE | EN“ zum Übersetzen erscheint. Das hilft vor allem bei kurzen Rezepten, deren Sprache die App nicht sicher erkennt.

### Geändert
- Bei neu eingetippten Rezepten erkennt die App die Sprache jetzt am Text. Bisher nahm sie die Sprache des Handys an, sodass z. B. ein englisches Rezept auf einem deutschen Handy als deutsch galt. Lässt sich die Sprache nicht sicher erkennen, bleibt sie offen und wird später erneut am Text erkannt.

## [0.21.0] – 2026-10-07 (versionCode 41)

### Neu
- **Rezepte übersetzen (Deutsch ↔ Englisch):** Bei deutschen und englischen Rezepten steht in der Rezeptansicht unter dem Titel ein Umschalter „DE | EN“. Die Originalsprache ist mit „Original“ markiert, der Screenreader liest den Namen der Sprache vor. Ein Tippen auf die andere Sprache übersetzt Titel, Zutaten und Zubereitung direkt auf dem Handy, ohne Internet. Ein Fortschritt zeigt, wie weit die Übersetzung ist; „Abbrechen“ hält sie an. Notizen werden nie übersetzt.
- Die Übersetzung ist ein maschineller Vorschlag; ein Hinweis erinnert daran, sie mit dem Original zu vergleichen. Unter einem übersetzten Titel steht der Titel im Original. Zeilen, bei denen die Übersetzung nicht stimmen kann, etwa weil eine Zahl fehlt oder sich ändert, bleiben im Original stehen. Typische Küchenbegriffe wie „icing sugar“ (Puderzucker) oder „Tellerlinsen“ (brown lentils) übersetzt ein eigenes Küchenwörterbuch.
- Abhaken, aktueller Schritt und Portionen umrechnen funktionieren auch in der Übersetzung, und die Häkchen bleiben beim Umschalten erhalten. Das gespeicherte Rezept bleibt in seiner Originalsprache. Die Übersetzung wird zusätzlich auf dem Handy gemerkt und erscheint beim nächsten Öffnen sofort; ändert sich das Rezept, wird neu übersetzt.
- **Sprachpaket Deutsch–Englisch:** Für die Übersetzung wird einmal das Sprachpaket gebraucht, unter Einstellungen → Übersetzung. Download etwa 172 MB, auf dem Handy etwa 274 MB, am besten im WLAN. Mit Fortschritt, Abbrechen und Löschen. Die App prüft das Paket beim Herunterladen mit einer festen Prüfsumme. Es kommt nicht in die Sicherung und lässt sich jederzeit neu laden. Fehlt es, zeigt die Rezeptansicht den Weg zu den Einstellungen.
- Die Datenschutzerklärung nennt jetzt auch den Download des Sprachpakets.
- Unter „Open-Source-Lizenzen“ stehen die Modelle des Sprachpakets: OPUS-MT der Universität Helsinki, Lizenz CC BY 4.0.

## [0.20.0] – 2026-10-07 (versionCode 40)

### Neu
- **Zutaten abhaken:** In der Rezeptansicht hat jede Zutat ein Kästchen. Ein Tippen auf die Zeile hakt sie ab: Sie bekommt ein Häkchen und wird durchgestrichen. Der Screenreader sagt „abgehakt“ bzw. „nicht abgehakt“.
- **Aktueller Schritt:** Ein Tippen auf einen Schritt der Zubereitung markiert ihn als aktuellen Schritt, mit Pfeil und farbigem Hintergrund. So geht die Stelle beim Kochen nicht verloren. Ein weiteres Tippen hebt die Markierung auf.
- **Portionen umrechnen:** Neben den Portionen stehen − und +. Die Mengen werden für die neue Anzahl umgerechnet, fett hervorgehoben und so geschrieben wie im Rezept: „1.000 g“ wird zu „2.000 g“, „½ TL“ zu „1 TL“, „1 1/2 cups“ zu „3 cups“. Umgerechnet werden Mengen am Anfang einer Zeile und Gewicht oder Volumen in Klammern, z. B. „3 EL (45 g)“. Zahlen mitten im Text wie „Saft von 2 Zitronen“ bleiben, wie sie sind; ein Hinweis sagt das. „Zurücksetzen“ zeigt wieder die Mengen des Rezepts. Das gespeicherte Rezept ändert sich dabei nie.
- Im Menü oben setzt „Abhaken zurücksetzen“ alle Häkchen und den aktuellen Schritt zurück.
- Häkchen, aktueller Schritt und Portionen bleiben erhalten, wenn das Handy gedreht wird oder Android die App im Hintergrund beendet.

### Geändert
- Beim Bearbeiten heißt das Feld neben den Portionen jetzt „Einheit (optional)“ statt „Angabe (optional)“.

## [0.19.1] – 2026-10-07 (versionCode 39)

### Behoben
- **Aus Link übernehmen:** Auf manchen Seiten fand die App kein Rezept, obwohl Zutaten und Zubereitung dort stehen, z. B. bei joshuaweissman.com. Betroffen waren Seiten, die mit bestimmten Baukästen für Internetseiten gestaltet sind. Jetzt kommen die Zutaten (auch in Gruppen wie „Gremolata:“) und die Zubereitung ins Rezept, dazu Titel, Portionen, Zeiten und das Foto der Seite.
- Kommentare und Hinweise auf weitere Rezepte unter einem Rezept landen nicht mehr in der Zubereitung.

## [0.19.0] – 2026-10-07 (versionCode 38)

### Neu
- **Rezepte aus YouTube-Videos:** „Aus Link übernehmen“ und „Teilen mit…“ aus der YouTube-App nehmen jetzt auch Links zu Kochvideos an, auch Shorts. Die App liest die Videobeschreibung. Steht dort ein Rezept, kommen Zutaten, Portionen und, falls vorhanden, die Zubereitung ins Rezept, dazu der Titel und das Vorschaubild des Videos. Werbung, Links, Kapitelmarken und Schlagwörter bleiben draußen. Als Quelle wird der Link zum Video gespeichert, ohne den Zusatz, mit dem YouTube verfolgt, wer einen Link geteilt hat. Ein Hinweis erinnert daran, das Rezept mit dem Video zu vergleichen, denn in Beschreibungen fehlt oft etwas.
- **Link zum ganzen Rezept:** Verweist die Videobeschreibung auf das Rezept auf einer Internetseite, steht das unter dem Rezept, z. B. „Die Videobeschreibung verweist auf ein Rezept bei …“. Mit „Aus Link übernehmen“ wird das Rezept von dort übernommen und ersetzt, was aus der Beschreibung kam, solange daran noch nichts geändert wurde. Geladen wird diese Seite nur auf Wunsch.
- Steht in der Beschreibung kein Rezept, bleiben Titel und Link des Videos als Entwurf erhalten, die ganze Beschreibung steht unter „Übernommener Text“.

### Geändert
- Einige Koch-Portale haben die App bisher abgewiesen (z. B. REWE, EDEKA oder Cookie and Kate). Die App fragt Seiten jetzt so an wie ein üblicher Browser, deshalb lassen sich auch dort Rezepte übernehmen. Dabei werden keine Angaben zum Handy oder zur Person mitgeschickt.
- „So einfach geht’s“ wird wie „Zubereitung“ als Überschrift erkannt, auch bei „Aus Text übernehmen“.

YouTube kann den Aufbau seiner Seiten jederzeit ändern. Die Übernahme aus Videos ist deshalb ein bestmöglicher Versuch ohne Zusage.

## [0.18.0] – 2026-10-07 (versionCode 37)

### Neu
- **Sicherung geprüft:** Nach dem Sichern liest die App die Sicherungsdatei noch einmal: das Inhaltsverzeichnis und die Liste der Rezepte. Erst wenn alles da ist, kommt „Sammlung gesichert“. Fotos werden dafür nicht noch einmal ausgepackt, das Sichern dauert also kaum länger. Ist die Datei unvollständig, etwa weil der Speicher voll war oder die App beendet wurde, wird sie entfernt. So bleibt keine Sicherung liegen, die sich später nicht wiederherstellen lässt.
- **Zuletzt gesichert:** In den Einstellungen steht unter „Sammlung sichern“, wann zuletzt gesichert wurde und wie viele Rezepte es waren, oder „Noch nie gesichert“. Nach dem Wiederherstellen auf einem neuen Handy gilt die verwendete Sicherung als letzte.
- **Ruhiger Hinweis in der Sammlung:** Sind 10 oder mehr Rezepte neu oder geändert und noch nicht gesichert, steht oben in der Sammlung z. B. „12 Rezepte sind noch nicht gesichert.“ mit „Sichern“. Der Hinweis lässt sich ausblenden und erscheint erst nach 10 weiteren Rezepten wieder. Es gibt kein Fenster und keine Benachrichtigung.

### Geändert
- Ist beim Sichern oder Wiederherstellen kein Speicherplatz mehr frei, sagt die App das jetzt genau so und nennt den nächsten Schritt. Bisher hieß es beim Wiederherstellen fälschlich „Die Sicherungsdatei ist beschädigt“.

## [0.17.1] – 2026-10-07 (versionCode 36)

### Geändert
- Keine sichtbaren Änderungen an der App. GitHub prüft die Bausteine der App jetzt auch auf bekannte Sicherheitslücken und warnt, falls eine bekannt wird. Dafür darf GitHub die Liste der Bausteine ermitteln, ohne die App zu bauen. Dass auf GitHub nie eine unsignierte Version entsteht, ist weiterhin sichergestellt.

## [0.17.0] – 2026-10-06 (versionCode 35)

### Neu
- **Aus Datei übernehmen:** Rezeptdateien lassen sich jetzt übernehmen. Gemeint sind etwa Dateien, die jemand mit „Als Rezeptdatei teilen“ aus Moltobene verschickt hat, oder Rezepte anderer Apps im offenen Standardformat. Eine solche Datei öffnet sich direkt aus WhatsApp, E-Mail oder dem Dateimanager über „Öffnen mit…“ bzw. „Teilen mit…“. Alternativ steht „Aus Datei übernehmen“ im Fenster „Rezept übernehmen“. Titel, Zutaten, Zubereitung, Portionen, Zeiten, Quelle und das mitgeschickte Foto kommen ins Rezept.
- Auch gespeicherte Rezeptseiten (HTML) werden gelesen.
- Dateien werden ohne Internet gelesen. Steht in einer Datei nur ein Link auf ein Foto im Internet, wird es nicht geladen. Dateien über 10 MB werden nicht angenommen.

### Behoben
- Ein mit Moltobene geteilter Rezepttext endet mit „Quelle: …“. Beim Übernehmen mit „Aus Text übernehmen“ landete diese Zeile bisher als letzter Schritt in der Zubereitung. Jetzt wird sie zur Quelle; bei Büchern kommt auch die Seite ins Feld „Seite“.
- Portionsangaben wie „Für 1 Zopf“ oder „Für 1 Springform (26 cm)“ wurden zu „1 Portion“. Jetzt bleibt die Einheit erhalten. Zeitangaben wie „Für 10 Minuten“ gelten nicht mehr als Portionen.

## [0.16.0] – 2026-10-06 (versionCode 34)

### Neu
- **Aus Link übernehmen:** Rezepte von Koch-Portalen und Rezept-Blogs lassen sich jetzt mit ihrem Link übernehmen – mit Titel, Zutaten, Zubereitung, Portionen, Zeiten und Foto. Der Weg steht im Fenster „Rezept übernehmen“ an erster Stelle und beim Bearbeiten neben „Aus Foto übernehmen“ und „Aus Text übernehmen“. Ein Link lässt sich einfügen oder direkt aus der Zwischenablage übernehmen.
- **„Teilen“ aus dem Browser:** Wird eine Rezeptseite aus dem Browser an Moltobene geteilt, lädt die App die Seite gleich und macht daraus ein Rezept.
- Fast alle großen Koch-Portale und die üblichen Rezept-Blogs enthalten ihre Rezepte zusätzlich in einem Standardformat, das die App vollständig liest. Steht auf einer Seite kein Rezept in diesem Format, ordnet die App den Text der Seite ein, wie bei „Aus Text übernehmen“. Klappt auch das nicht, bleibt der Link als Quelle gespeichert.
- **Nichts geht verloren:** Der Link wird schon vor dem Laden als Quelle gespeichert. Ohne Internet, bei einer Seite, die nicht antwortet, oder bei einer gesperrten Seite sagt eine Meldung, was passiert ist und was sich tun lässt. Das Laden lässt sich jederzeit abbrechen.
- Übernommene Rezepte bleiben in ihrer Originalsprache und behalten ihre Quelle. Ein Hinweis bittet darum, das Ergebnis zu prüfen.
- **Zeiten:** Vorbereitungs- und Gesamtzeit aus übernommenen Rezepten stehen in der Rezeptansicht, z. B. „Gesamtzeit: 45 Min.“.
- **Datenschutzerklärung:** Unter Einstellungen → Info steht jetzt kurz, was die App speichert und wann sie ins Internet geht.

### Geändert
- Die App braucht jetzt eine einzige Berechtigung: den Internetzugang. Sie geht nur ins Internet, wenn ein Rezept aus einem Link übernommen wird. Dann wird genau diese eine Seite geladen, bei Bedarf auch ihr Foto. Die Verbindung ist immer verschlüsselt, Cookies werden nicht gespeichert, und es gibt keinen Abruf im Hintergrund. Die Übermittlung an Microsoft aus Version 0.14.0 bleibt abgeschaltet.
- Unter „Open-Source-Lizenzen“ steht jetzt auch jsoup, das die Internetseiten liest.

## [0.15.1] – 2026-10-06 (versionCode 33)

### Behoben
- **Texterkennung auf Handys mit wenig Speicher:** Reicht der Speicher für die Texterkennung nicht, stürzt die App nicht mehr ab. Stattdessen erscheint: „Für die Texterkennung ist gerade zu wenig Speicher frei. Andere Apps schließen und erneut versuchen oder weniger Seiten auf einmal lesen.“
- **Seiten bleiben nach einem Fehler erhalten:** Klappt die Texterkennung nicht, geht es zurück zur Seitenübersicht. Die Fotos müssen nicht neu ausgewählt werden; „Text erkennen“ lässt sich gleich wiederholen, und einzelne Seiten lassen sich vorher entfernen.
- Vor dem Lesen der Seiten werden die bisherigen Eingaben eines neuen Rezepts als Entwurf gesichert, falls Android die App währenddessen beendet.

### Geändert
- Die Texterkennung braucht weniger vom knappen Arbeitsspeicher der App: Das große Lesemodell (21 MB) wird nicht mehr doppelt im Speicher gehalten.

## [0.15.0] – 2026-10-05 (versionCode 32)

### Neu
- **Fotos ganz ansehen:** Das Foto eines Rezepts wird jetzt in seinem eigenen Format gezeigt, Hoch- wie Querformat, statt auf einen festen Ausschnitt zugeschnitten. Antippen öffnet es als Vollbild; vergrößern geht mit zwei Fingern, doppeltem Tippen oder den Schaltflächen. Das gilt in der Rezeptansicht und beim Bearbeiten.
- **Fotoserie ohne Unterbrechung:** Beim Fotografieren von Rezeptseiten öffnet sich die Kamera nach jedem Foto gleich wieder für die nächste Seite. „Zurück“ in der Kamera beendet die Serie und zeigt die Seitenübersicht; nach 6 Seiten endet sie von selbst.

### Behoben
- **Kochbuchseiten mit mehreren schmalen Spalten** werden jetzt Spalte für Spalte gelesen. Bisher lief die Zubereitung quer über alle Spalten und konnte mitten in der zweiten Spalte beginnen.
- **Titel neben der Zutatenliste:** Ein großer Titel oben auf der Seite wird jetzt auch übernommen, wenn links daneben z. B. eine Zutaten-Karte steht. Ein Titel über zwei Zeilen wird zu einem Titel zusammengefügt.
- „Sie brauchen:“ und ähnliche Überschriften (auch auf Englisch, Italienisch, Französisch und Spanisch) werden als Überschrift der Zutaten erkannt.
- Nährwerte wie „Enthält pro Portion … kcal“ hängen nicht mehr am letzten Schritt, sondern stehen als eigener Eintrag am Ende der Zubereitung.

## [0.14.1] – 2026-10-05 (versionCode 31)

### Behoben
- **Keine Berechtigung und keine Telemetrie mehr:** Version 0.14.0 enthielt unbemerkt einen Baustein von Microsoft, der Nutzungsdaten der Texterkennung ins Internet senden konnte, und dafür die Internet-Berechtigung. Beides ist entfernt; die App hat wieder keine Berechtigung. Ob tatsächlich etwas gesendet wurde, ist nicht belegt.
- Damit das nicht wieder passiert, wird jede neue Version vor der Veröffentlichung auf Berechtigungen geprüft.
- Beim Start räumt die App Reste auf: Dateien, die dieser Baustein angelegt haben kann, und die alten Sprachpakete der früheren Texterkennung (rund 12 MB).

## [0.14.0] – 2026-10-03 (versionCode 30)

### Neu
- **Neue Texterkennung:** Fotos von Kochbüchern, Zetteln und Bildschirmen werden jetzt deutlich zuverlässiger gelesen – auch schräg aufgenommene, gewölbte oder teilweise im Schatten liegende Seiten. In Tests mit nachgestellten Handyfotos stieg der Anteil richtig gelesener Wörter bei schwierigen Fotos von etwa 40 % auf über 95 %. Umlaute und Akzente (z. B. „È più buono“) bleiben erhalten.
- **Zutaten und Zubereitung automatisch erkannt:** Die App erkennt jetzt selbst, was auf einer Seite nebeneinander steht. Bei Kochbuchseiten mit zwei Spalten kommen erst alle Zutaten, dann die Zubereitung – ohne dass Bereiche markiert werden müssen. Tabellen wie in Rezept-Apps (Zutat links, Menge rechts) werden Zeile für Zeile zur Zutat mit Menge. Getrennte Absätze der Zubereitung bleiben getrennte Schritte.
- Die Texterkennung läuft weiterhin nur auf dem Handy, ohne Internet und ohne Google-Dienste. Sie kennt alle Sprachen der App zugleich; die Sprache des Rezepts wird am Text erkannt.

### Geändert
- Die App ist größer (etwa 45 MB statt 14 MB), weil das neue Erkennungsprogramm und seine Modelle mitgeliefert werden. Die alten Sprachpakete (rund 12 MB) werden beim ersten Lesen vom Handy entfernt.
- „Bereich auswählen“ ist nur noch selten nötig, z. B. um Werbung oder Knöpfe auf Bildschirmfotos auszulassen.
- Unter „Open-Source-Lizenzen“ stehen jetzt PaddleOCR, OnnxOCR und ONNX Runtime; lange Lizenztexte werden abschnittweise angezeigt.

## [0.13.0] – 2026-10-03 (versionCode 29)

### Neu
- **Mehrere Fotos hintereinander:** Längere Rezepte lassen sich jetzt Seite für Seite fotografieren, ohne dass nach jedem Foto gelesen wird. Die Seiten sammeln sich in einer Übersicht mit Vorschaubildern; dort gibt es „Weitere Seite fotografieren“ und „Weitere Fotos auswählen“. Erst „Text erkennen“ liest alle Seiten zusammen und macht daraus ein Rezept. Bis zu 6 Seiten auf einmal.
- In der Übersicht lässt sich jede Seite wieder entfernen. Wer abbricht, wird vorher gefragt, damit keine Fotos aus Versehen verloren gehen.

### Geändert
- „Bereich auswählen“ kommt nicht mehr bei jedem Foto, sondern nur noch bei Bedarf über das Symbol an der Seite in der Übersicht, z. B. bei Kochbuchseiten mit zwei Spalten. Ohne Bereich wird die ganze Seite gelesen.
- Die Sprache des Textes wird jetzt im Menü oben rechts in der Übersicht gewählt.
- Auch Fotos aus „Teilen mit…“ und das Rezeptfoto kommen zuerst in die Übersicht.

## [0.12.0] – 2026-10-02 (versionCode 28)

### Neu
- **„Aus Text übernehmen“:** Ein Rezept aus einer Nachricht, einer E-Mail oder einer Notiz einfügen – von Hand oder mit „Aus der Zwischenablage einfügen“. Titel, Portionen, Zutaten und Zubereitung werden automatisch eingeordnet; der vollständige Text bleibt beim Rezept erhalten, damit nichts verloren geht. Ein Link im Text wird zur Quelle.
- **„Teilen mit…“ für Text:** Moltobene erscheint jetzt auch im Teilen-Menü, wenn Text geteilt wird, z. B. aus WhatsApp oder einer E-Mail. Der Text kommt direkt in ein neues Rezept. Wird nur ein Link geteilt, etwa aus dem Browser, speichert die App ihn mit dem Titel der Seite als Quelle. Das Lesen von Internetseiten selbst folgt in einer späteren Version; bis dahin lässt sich der Rezepttext von der Seite kopieren und mit „Aus Text übernehmen“ einfügen.
- Die Zwischenablage wird nur gelesen, wenn „Aus der Zwischenablage einfügen“ angetippt wird. Die App bleibt ohne Internet und braucht keine Berechtigung.

### Geändert
- In der Sammlung heißt der Knopf jetzt „Rezept übernehmen“ und führt zur Auswahl „Aus Foto übernehmen“ oder „Aus Text übernehmen“.
- „Erkannter Text“ heißt jetzt „Übernommener Text“, weil er auch aus eingefügtem Text stammen kann.
- Hinweise beim Bearbeiten bleiben länger sichtbar.

## [0.11.2] – 2026-10-02 (versionCode 27)

### Geändert
- Keine sichtbaren Änderungen an der App. Die Bausteine, aus denen die App besteht, und die Werkzeuge, mit denen sie gebaut wird, sind auf dem neuesten Stand – darunter die Bausteine für Bildschirme, Datenbank und Fotos sowie die Programmiersprache Kotlin. Neuere Bausteine enthalten Fehlerbehebungen und Verbesserungen und halten die App für künftige Android-Versionen fit.

## [0.11.1] – 2026-10-02 (versionCode 26)

### Geändert
- Keine sichtbaren Änderungen an der App. Jede neue Version wird vor der Veröffentlichung automatisch auf einem virtuellen Android-Handy durchgeklickt: Rezept hinzufügen, Titel vergessen, suchen, ansehen, löschen, aus Foto übernehmen und die Einstellungen – jeweils im hellen und dunklen Modus, mit 200 % Schrift und auf Englisch. Klappt dabei etwas nicht, wird die Version nicht veröffentlicht. Von jedem Bildschirm entsteht ein Foto, damit Aussehen und Texte vor der Veröffentlichung geprüft werden können.

## [0.11.0] – 2026-10-02 (versionCode 25)

### Neu
- **„Teilen mit…“:** Moltobene erscheint jetzt im Teilen-Menü von Android, wenn Bilder geteilt werden. Ein Bildschirmfoto oder ein Foto aus WhatsApp oder E-Mail lässt sich so direkt übernehmen: Die App öffnet ein neues Rezept und beginnt gleich mit „Bereich auswählen“. Auf einmal werden höchstens 6 Bilder gelesen.
- Angenommen werden nur Bilder, die eine andere App ausdrücklich freigibt. Sie werden sofort in die App kopiert; danach behält Moltobene keinen Zugriff. Eine Berechtigung ist dafür nicht nötig, und die App bleibt ohne Internet.

### Geändert
- Einheitliche Namen: Der Weg heißt beim Bearbeiten jetzt wie in der Sammlung „Aus Foto übernehmen“ (bisher „Text aus Foto erkennen“); „Rezeptfoto lesen“ heißt jetzt „Rezeptfoto verwenden“.

## [0.10.1] – 2026-10-02 (versionCode 24)

### Geändert
- Keine sichtbaren Änderungen. Die Bausteine der Texterkennung werden jetzt bei jedem Bauen gegen feste Prüfsummen geprüft: das Texterkennungs-Programm Tesseract, das nicht signiert ist, und die fünf Sprachpakete, die genau den Originalen entsprechen müssen. Ein unbemerkt ausgetauschter Baustein käme so nie in die App – wichtig, bevor die App für das Übernehmen von Internetseiten erstmals ins Internet darf.

## [0.10.0] – 2026-10-02 (versionCode 23)

### Neu
- **Seite der Quelle:** Neben „Quelle“ gibt es das Feld „Seite“. In der Rezeptansicht und beim Teilen erscheint sie als „S. 47“ (auf Englisch „p. 47“). Bei einem Link gibt es keine Seite.
- **Vorschläge für die Quelle:** Nach der Texterkennung stehen unter der Quelle antippbare Vorschläge – die zuletzt genutzten Bücher aus der eigenen Sammlung und die Seitenzahl, die auf der Seite erkannt wurde. Wer mehrere Rezepte aus demselben Kochbuch übernimmt, muss den Buchtitel nicht jedes Mal neu tippen. Es gibt dafür kein zusätzliches Fenster.

### Geändert
- Eine Quelle mit Seite gilt als Buch. Ältere Angaben wie „Omas Kochbuch, S. 42“ in einem Feld bleiben unverändert erhalten.

## [0.9.2] – 2026-10-02 (versionCode 22)

### Geändert
- Die Texterkennung ist schneller, besonders bei mehreren Seiten und Bereichen: Das Sprachpaket wird nur noch einmal geladen statt für jede Seite und jeden Bereich neu.
- Während der Erkennung zeigt ein Balken, wie weit sie ist. Bei mehreren Seiten steht dazu z. B. „Seite 2 von 3 wird gelesen …“; der Screenreader sagt das von selbst an.

### Behoben
- „Abbrechen“ wirkte in den ersten Sekunden einer Erkennung manchmal nicht. Jetzt hält es die Erkennung jederzeit an.

## [0.9.1] – 2026-10-01 (versionCode 21)

### Behoben
- Bei Rezepten über mehrere Seiten blieben Seitenzahlen mitten in Zutaten oder Zubereitung stehen. Sie werden jetzt auf jeder Seite einzeln entfernt.
- Eine Zeile, die nur aus einer Zahl besteht (z. B. „47“), gilt nicht mehr als Zutat.
- Überschriften werden auch erkannt, wenn ein Akzent falsch gelesen wurde: Aus „Elaboración“ wurde mit dem falschen Sprachpaket „Elaboraciön“, und die Überschrift landete bei den Zutaten.
- Mehr Einheiten werden erkannt, sodass Mengen am Zeilenende nach vorne kommen: „gr“ (z. B. „Farina 00 300 gr“), „Esslöffel“, „Teelöffel“, „Gramm“, „Liter“, „Stange“, „tablespoon“, „teaspoon“, „tbsp.“, „c. à s.“, „c. à c.“, „cda.“, „cdta.“ und weitere.

### Geändert
- Die App ist gut ein Drittel kleiner zum Herunterladen und Aktualisieren (14,0 statt 21,9 MB): Die Bausteine der Texterkennung werden jetzt gepackt ausgeliefert. Auf dem Handy belegt sie etwa gleich viel Platz wie bisher.
- Die Sprachpakete der Texterkennung gehen beim Umzug auf ein neues Handy nicht mehr mit (rund 12 MB weniger). Sie werden dort beim ersten Lesen wieder bereitgestellt.

## [0.9.0] – 2026-10-01 (versionCode 20)

### Neu
- **Bereiche zuordnen:** In „Bereich auswählen“ lassen sich mit „Bereich hinzufügen“ mehrere Rahmen auf eine Seite legen. Für jeden Rahmen wird unter „Im Rahmen steht:“ gewählt, was darin steht: „Alles“, „Titel“, „Zutaten“ oder „Zubereitung“. Bezeichnete Rahmen gehen ohne Raten direkt ins passende Feld – so werden z. B. Kochbuchseiten mit Zutaten links und Zubereitung rechts richtig gelesen. Die Bezeichnung steht als Text am Rahmen.
- Ein Rahmen „Alles“ liest nicht noch einmal, was schon in einem bezeichneten Rahmen liegt; so entsteht nichts doppelt.
- Ein Rahmen wird durch Antippen gewählt; „Bereich entfernen“ nimmt ihn wieder heraus, „Ganze Seite“ setzt alles zurück. Wer nichts ändert, liest wie bisher die ganze Seite.

### Geändert
- Die Rahmen haben jetzt eine helle Linie unter der farbigen und sind so auf weißen Buchseiten wie auf dunklen Bildschirmfotos gut zu sehen.
- Als Originalseite wird bei mehreren Rahmen der Bereich behalten, der alle Rahmen umfasst.

## [0.8.0] – 2026-10-01 (versionCode 19)

### Neu
- **Sprache des Textes:** Im Menü oben rechts in „Bereich auswählen“ lässt sich festlegen, in welcher Sprache der Text geschrieben ist – Deutsch, English, Italiano, Français oder Español. Das hilft bei kurzen Ausschnitten, an denen sich die Sprache nicht erkennen lässt. Voreingestellt ist „Automatisch erkennen“.

### Behoben
- Beim Lesen einer weiteren Seite fehlten manchmal Zutaten oder Schritte: Stand ein Wort wie „Salz“ schon als Teil einer längeren Zeile („1 TL Salz“) da, wurde es nicht ergänzt. Jetzt werden ganze Zeilen verglichen. Wird dieselbe Seite zweimal gelesen, entstehen trotzdem keine doppelten Zeilen.
- Die Sprache eines Rezepts wird nur noch übernommen, wenn sie eindeutig erkannt oder gewählt wurde, und eine schon vorhandene Angabe wird nicht mehr überschrieben. Beim Teilen geht so keine bloß geratene Sprache mehr mit.
- Ist die erste Seite zu kurz, um die Sprache zu erkennen, prüft die App die folgenden Seiten.

## [0.7.0] – 2026-10-01 (versionCode 18)

Erkannte Rezepte leichter prüfen – und die Vorlage beim Rezept behalten.

### Neu
- **Seiten ansehen:** Nach der Texterkennung lassen sich alle gelesenen Seiten als Vollbild ansehen und vergrößern – mit zwei Fingern, doppeltem Tippen oder den Schaltflächen „Vergrößern“ und „Verkleinern“. So lässt sich der erkannte Text Zeile für Zeile mit der Vorlage vergleichen.
- **Originalseiten:** Beim Speichern fragt die App einmal „Gelesene Seiten behalten?“. Behaltene Seiten liegen getrennt vom Foto des Gerichts beim Rezept und lassen sich in der Rezeptansicht mit „Originalseite ansehen“ öffnen – praktisch z. B. für handgeschriebene Familienrezepte. Gespeichert wird nur der gewählte Bereich, ohne Aufnahmeort. Originalseiten werden mitgesichert, aber nie geteilt, und lassen sich beim Bearbeiten unter „Seiten ansehen“ einzeln entfernen.
- Eine gelesene Seite lässt sich mit „Als Rezeptfoto verwenden“ zum Foto des Rezepts machen, z. B. wenn die Buchseite das Gericht zeigt.
- Der erkannte Text lässt sich mit „Erkannten Text entfernen“ löschen, z. B. wenn ein Bildschirmfoto fremde Namen enthielt.

### Geändert
- Die erste gelesene Seite wird nicht mehr automatisch zum Rezeptfoto. Die Sammlung zeigt so Fotos der Gerichte statt Textseiten.
- Statt der kurzen Meldung bleibt nach der Erkennung der Hinweis „Text ins Rezept übernommen. Mengen und Einheiten auf Lesefehler prüfen.“ bis zum Speichern sichtbar. Die Frage „Foto behalten?“ direkt nach der Erkennung entfällt.
- Meldungen zur Texterkennung sagen jetzt, was sich tun lässt, z. B. „Kein Text gefunden. Am besten klappt es mit einem scharfen, gerade aufgenommenen Foto bei gutem Licht.“
- Sicherungen enthalten jetzt auch die Originalseiten. Ältere Sicherungen bleiben lesbar.

## [0.6.1] – 2026-10-01 (versionCode 17)

### Behoben
- Die Texterkennung geht nicht mehr verloren, wenn während des Lesens eine andere App geöffnet wird und Android Moltobene im Hintergrund beendet:
  - Ausgewählte Fotos und Kamerafotos werden sofort in die App übernommen und bleiben bis zum Ende der Erkennung erhalten.
  - Wurde die Erkennung im Hintergrund noch fertig, steht ihr Ergebnis beim Zurückkehren im Rezept. Ein neues Rezept wird dann zusätzlich als Entwurf gespeichert.
  - Wurde sie unterbrochen, erscheint „Texterkennung wurde unterbrochen.“ – mit „Erneut erkennen“ werden dieselben Seiten mit denselben Bereichen noch einmal gelesen.
- Die übernommenen Fotos liegen nur in einem eigenen App-Ordner, der weder in Sicherungen noch beim Umzug auf ein neues Handy mitgeht. Sie werden nach dem Erkennen gelöscht, Reste beim nächsten Start.

## [0.6.0] – 2026-10-01 (versionCode 16)

### Neu
- **Bereich auswählen:** Vor der Texterkennung erscheint jedes Foto mit einem Rahmen. Gelesen wird nur, was im Rahmen liegt – bei einem Bildschirmfoto z. B. nur die Zutaten, ohne Kopfzeile, Knöpfe und Werbung. Ecken und Ränder lassen sich verschieben, „Ganze Seite“ setzt den Rahmen zurück. Bei mehreren Fotos geht es mit „Nächste Seite“ weiter.

### Geändert
- Bildschirmfotos werden sauberer gelesen: Status- und Browserleiste gelten nicht mehr als Zutaten-Tabelle. Was die Erkennung nur aus Symbolen, Knöpfen oder Fotos „liest“, und Wortfetzen wie „A Wa u“ werden weggelassen. Dadurch entstehen kaum noch falsche Zutaten.

## [0.5.2] – 2026-10-01 (versionCode 15)

### Geändert
- Texterkennung: Zutaten-Tabellen, wie sie viele Rezept-Seiten und -Apps zeigen (Zutat links, Menge rechts, Trennlinien dazwischen), werden jetzt Zeile für Zeile gelesen. Jede Zeile wird eine Zutat mit der Menge vorne, z. B. „500 g Hackfleisch gemischt“ – auch wenn die Zutat über zwei Zeilen geht.
- Mengen am Zeilenende („Oregano getrocknet 1 Pr“) kommen nach vorne, „etwas Salz, Pfeffer“ zählt als Zutat, und typische Lesefehler bei Einheiten werden korrigiert („500 q“ wird „500 g“).
- Zutaten über zwei Zeilen („Hackfleisch“ / „gemischt“) werden zusammengefügt.
- Werbung auf Bildschirmfotos („Anzeige“) und unlesbare Bildreste werden nicht mehr übernommen.

## [0.5.1] – 2026-10-01 (versionCode 14)

### Neu
- Nach der Texterkennung fragt die App „Foto behalten?“. Zeigt das Foto nur die Buchseite, lässt es sich mit einem Tipp entfernen und spart Speicherplatz. Gelöscht wird es erst beim Speichern des Rezepts.
- Einstellungen → Info → „Open-Source-Lizenzen“: die quelloffenen Bausteine, auf denen die App aufbaut, mit ihren Lizenzen.

## [0.5.0] – 2026-10-01 (versionCode 13)

Rezepte aus Fotos übernehmen: Die App liest Titel, Zutaten und Zubereitung selbst.

### Neu
- **Text aus Foto erkennen** (beim Bearbeiten eines Rezepts): liest das Rezeptfoto, ausgewählte Fotos oder ein neu aufgenommenes Foto. Leere Felder werden ausgefüllt, Zutaten und Zubereitung ergänzt.
- **Aus Foto übernehmen** (in der Sammlung): ein neues Rezept direkt aus Fotos von Kochbuch, Zettel oder Bildschirmfoto. Bei Rezepten über mehrere Seiten die Fotos einfach der Reihe nach auswählen.
- Die Erkennung kennt Deutsch, Englisch, Italienisch, Französisch und Spanisch und wählt die passende Sprache selbst, damit auch Akzente wie in „Crème brûlée“ stimmen.
- Der vollständige erkannte Text bleibt beim Rezept erhalten und lässt sich beim Bearbeiten anzeigen und kopieren.

### Hinweis
- Erkannter Text sollte geprüft werden: Bei Handschrift, Schatten oder gewölbten Buchseiten macht die Erkennung Fehler.
- Die Texterkennung ist fest eingebaut und läuft nur auf dem Handy, ohne Internet und ohne Google-Dienste. Die App ist dadurch größer geworden.

## [0.4.1] – 2026-10-01 (versionCode 12)

### Behoben
- Beim Teilen eines Rezepts mit Foto kam in manchen Apps, z. B. WhatsApp, nur das Foto an. Der Rezepttext wird jetzt zusammen mit dem Foto übergeben.

## [0.4.0] – 2026-10-01 (versionCode 11)

Rezepte lassen sich jetzt teilen.

### Neu
- **Rezept teilen** (Symbol oben rechts in der Rezeptansicht): Titel, Portionen, Zutaten, Zubereitung, Quelle und Foto gehen als gut lesbarer Text z. B. per Messenger oder E-Mail an andere. Eigene Notizen bleiben dabei privat.
- **Als Rezeptdatei teilen** (Menü ⋮): eine Datei im offenen Standard schema.org, die auch andere Rezept-Apps lesen können. Das Foto steckt mit in der Datei.
- **Neu in Version …:** Nach einem Update zeigt die App einmal kurz, was neu ist. Die Übersicht steht auch in den Einstellungen unter „Info“.

### Geändert
- „Rezept löschen“ steht jetzt im Menü ⋮ oben rechts in der Rezeptansicht.
- Geteilte Fotos werden neu gespeichert, damit garantiert kein Aufnahmeort mitgeht.

## [0.3.1] – 2026-10-01 (versionCode 10)

### Geändert
- Ab Android 13 passt sich das App-Symbol an, wenn in den Android-Einstellungen einfarbige Symbole („Designbasierte Symbole“) eingeschaltet sind.
- Jede neue Version lässt sich auf Echtheit prüfen: Zu jeder APK gibt es eine Prüfsumme, den Fingerabdruck des Signaturzertifikats und einen fälschungssicheren Herkunftsnachweis von GitHub. Wie das geht, steht in der README.
- Bevor eine Version erscheint, wird jetzt automatisch geprüft, ob sie korrekt signiert ist und sich als Update installieren lässt.
- Sicherheitslücken lassen sich vertraulich melden (siehe SECURITY.md).
- Die Projektseite auf GitHub erklärt jetzt, was die App kann und wie man sie installiert.

## [0.3.0] – 2026-09-29 (versionCode 9)

Die erste Version der Rezeptsammlung.

### Neu
- **Rezepte hinzufügen, bearbeiten und löschen:** Titel, Foto, Portionen, Zutaten (eine pro Zeile, Zwischenüberschriften mit Doppelpunkt), Zubereitung (ein Schritt pro Zeile), Quelle und Notizen.
- **Sammlung:** Liste aller Rezepte mit Vorschaubild und Suche in Titeln, Zutaten und Notizen.
- **Rezeptansicht:** Foto, Zutaten und Zubereitung übersichtlich. Beim Ansehen bleibt der Bildschirm an.
- **Fotos** aus der Galerie auswählen oder mit der Kamera aufnehmen. Sie werden verkleinert und ohne Aufnahmeort gespeichert.
- **Sammlung sichern und wiederherstellen** (Einstellungen): alle Rezepte mit Fotos in einer Datei. Beim Wiederherstellen wird nichts gelöscht.
- **Nichts geht verloren:** Eingaben überstehen Anrufe und das Drehen des Handys. Ein neues Rezept wird automatisch als „Entwurf“ gespeichert, wenn die App in den Hintergrund geht.

### Geändert
- Die App speichert nichts mehr in der Google-Cloud-Sicherung. Gesichert wird über die eigene Sicherungsdatei. Ab Android 12 bleibt der direkte Umzug von Handy zu Handy möglich.
- Die App braucht weiterhin keine einzige Berechtigung und keinen Internetzugang.

## [0.2.5] – 2026-09-29 (versionCode 8)

### Geändert
- Neues Farbkonzept „Schiefer“: ein ruhiges Blaugrau für hellen und dunklen Modus, das den Fotos der Gerichte den Vortritt lässt. Die App übernimmt nicht mehr die Farben vom Hintergrundbild.
- Das App-Symbol hat jetzt die neue Hauptfarbe.

### Behoben
- Beim Start im Dunkelmodus blitzt der Bildschirm nicht mehr weiß auf.
- Die Startseite ist mit großer Schrift und mit der Vorlesefunktion (Screenreader) besser nutzbar.

## [0.2.4] – 2026-09-29 (versionCode 7)

### Geändert
- Die App ist jetzt zweisprachig vorbereitet: Auf deutschsprachigen Handys erscheint sie auf Deutsch, auf allen anderen auf Englisch.
- Ab Android 13 lässt sich die Sprache der App in den Android-Einstellungen unter „App-Sprache“ getrennt vom Handy wählen.

## [0.2.3] – 2026-09-29 (versionCode 6)

### Geändert
- Keine sichtbaren Änderungen an der App. Jede neue Version wird jetzt vor der Veröffentlichung automatisch auf Fehler geprüft und getestet und nur veröffentlicht, wenn sie korrekt signiert ist.

## [0.2.2] – 2026-09-29 (versionCode 5)

### Geändert
- Die App ist jetzt deutlich kleiner und startet schneller: Beim Bauen wird nicht benötigter Code automatisch entfernt und der Rest optimiert.

## [0.2.1] – 2026-09-29 (versionCode 4)

### Geändert
- Keine sichtbaren Änderungen an der App. Ein Team aus Fachleuten für Gestaltung, Sicherheit, Texte und weitere Bereiche prüft die App ab jetzt regelmäßig und schlägt Verbesserungen vor.

## [0.2.0] – 2026-09-29 (versionCode 3)

### Neu
- Die Startseite zeigt jetzt unter dem App-Namen dezent die aktuelle Versionsnummer an. Sie wird beim Bauen automatisch übernommen.

## [0.1.1] – 2026-09-29 (versionCode 2)

### Geändert
- Keine sichtbaren Änderungen an der App. Die Werkzeuge, mit denen die App gebaut wird, sind auf dem neuesten Stand.

## [0.1.0] – 2026-09-29 (versionCode 1)

### Neu
- Erste Version: eine Startseite mit dem Namen „Moltobene“, das Grundgerüst für alle weiteren Funktionen.
- Läuft auf Android 8.0 und neuer.
- Jede neue Version wird automatisch gebaut, signiert und hier veröffentlicht.
