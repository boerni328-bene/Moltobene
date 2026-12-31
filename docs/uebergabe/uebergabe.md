# Moltobene – Übergabe (einzige Datei, wird laufend überschrieben)

Stand: 31.12.2026 · `main` = **Version 0.79.0** (versionCode 137, erschienen am 31.12.2026), Auftrag des Inhabers „in allen Aspekten viel besser machen“. Kein offener Arbeitszweig. Regeln in `CLAUDE.md`, Codeaufbau in `docs/aufbau.md`, Verlauf in Git und `CHANGELOG.md`.

## Projekt in drei Sätzen
Moltobene: Android-App (Kotlin, Compose, `com.moltobene.app`, ab Android 8), die Kochrezepte aus allen Quellen sammelt, lokal gespeichert, ohne Cloud. Kostenlos, GPL-3.0, GitHub Releases (`boerni328-bene/Moltobene`, öffentlich). Gebaut nur über GitHub Actions (kein Android Studio/Java auf dem PC). Projektinhaber ist kein Entwickler: Deutsch, kurz, vor größeren Entscheidungen fragen.

## Zuletzt: 0.79.0
- Inhalt vollständig in `CHANGELOG.md`: Timer und Zutaten beim Schritt, Zutaten teilen, Zeiten im Formular, Suche mitten im Wort, „Schnellste zuerst“, laufende Teige oben auf der Startseite, Texte aus Nachrichten, unvollständige Internetseiten, geteilte Textdateien, Schreibfehler werden gemeldet.
- Technik: `docs/aufbau.md` (letzte Absätze). Kein neuer Datenbank-Aufbau, keine neue Berechtigung, keine neue Bibliothek (nur neuere Fassungen der vorhandenen).
- Bewusst so: Timer laufen nur bei geöffneter App (kein Wecker, keine Benachrichtigung). Übergabe an die Uhr-App von Android bräuchte die Berechtigung `SET_ALARM`: Frage an den Inhaber.
- targetSdk bleibt 35: 36 lässt sich auf dem Emulator (Android 14) nicht prüfen.
- **Geprüft:** Build, Testlauf und Release grün (Lauf 53006114578), Bildschirmfotos in `bildschirmfotos/0.79.0-lauf2` durchgesehen. Auf einem echten Handy noch nicht ausprobiert (Klang des Timers!).
- **Messung mit 1.000 Rezepten** (Prüflauf, Android 8, gleiches Verfahren): 0.78.1 (2 Läufe) gegen 0.79.0 (3 Läufe): Kaltstart 236–260 gegen 268–345 ms, Blättern 20–24 gegen 19–30 ms je Bild, Suche beim Tippen gesamt 39–44 gegen 73–119 ms, Speicher rund 50 gegen 54–56 MB. **0.79.0 ist also nicht schneller, eher etwas langsamer**, weit unter den Grenzwerten (4 s Start, 0,5 s Suche). Messungen vor dem 31.12.2026 sind nicht vergleichbar: Sie maßen die Debug-Fassung und die Startseite.
- **Bausteine** auf aktuellem Stand (Gradle 9.9.3, Kotlin 2.4.21, Compose 2026.11.01, compileSdk 37.1); Sicherheitslücke im Bauwerkzeug (Dependabot #11, bouncycastle) behoben. **`onnxruntime` bleibt absichtlich bei 1.30.0**: Ab 1.31 ist im Baustein Telemetrie von Microsoft voreingestellt an (Kommentar in `gradle/libs.versions.toml`). Die Dependabot-Vorschläge 95 und 97 sind damit auf `main` (außer onnxruntime); schließen sie sich nicht von selbst, von Hand schließen.

## Offene Entscheidungen des Inhabers
- **#75 Google-Entwicklerverifizierung:** **Offen, ob überhaupt** (Inhaber, 31.12.2026: weiß es noch nicht; keine Erinnerung gewünscht, nicht drängen). Ersetzt die früheren Festlegungen (erst zu 1.0, bis Ende Februar 2027). Falls ja, Anleitung und Technik der Nachweis-APK: `docs/google-registrierung.md`; Lage: `docs/marktberichte/2026-12-31-google-entwicklerverifizierung.md`. README erklärt die Installation ohne Registrierung; nur bei einer Registrierung anpassen.
- Suche und Kaltstart wieder etwas schneller machen (siehe Messung; Ursache noch nicht untersucht)?

- Timer zusätzlich an die Uhr-App übergeben (neue Berechtigung)?
- Weg zu 1.0? Teigrechner in zwei Stufen („einfach“ und „Feinheiten“), erst als Entwurf?
- Zwischenstände als Vorabversion statt als „neueste Version“?
- Alte Zweige, deren Inhalt nicht eindeutig auf `main` ist: `neues-design`, `verbesserungen-0741`, `video-hinweis` (nur lokal), `zuhoeren-modus`, `v0370`, `claude/remote-control-sejwxu`, `claude/trusting-galileo-xg0tgz`; Stash „Zeitplan kompakt, erster Versuch“ kann weg.

## Technische Notizen
- Dependabot #10 (Guava) **behoben** mit 0.74.3/0.74.4: Root-`build.gradle.kts` hebt Guava im Klassenpfad der Bauwerkzeuge (`constraints`) und in allen Konfigurationen des App-Moduls (`eachDependency`, Room-Compiler, Lint, Robolectric) auf mindestens `guava` aus `libs.versions.toml`. Prüfen geht vor dem Push mit `gh api repos/…/dependency-graph/compare/main...<zweig>`.
- Tablet-Test `kochbuchUndRezept` (Pfeiltaste, `TabletTourTest.kt:62`) schlug einmal auf drei Darstellungen fehl und lief beim Wiederholen grün: wackelig, ggf. längere Wartezeit.

## Geplant (nach Freigabe)
- Entwürfe 10C (Gehzeiten): https://claude.ai/artifact/RAw2psMZkncGoKijB3sHSq (privat).

## Offen / zurückgestellt
- README am 31.12.2026 auf 0.79.0 gebracht. Außerhalb des README noch offen: `.github/scripts/release-text.sh` hat den alten englischen Kernsatz und „collection“; der Datenschutztext der App nennt beim Laden der Pakete die eingestellte Sprache nicht (sie wird mitgeschickt).
- Schrift 200 %: mit 0.79.0 durchgesehen und verbessert; übrig ist nur der Kalender von Android (Wochentage berühren die erste Zeile).
- YouTube-Link: Feld „Video“ gibt es; Inhaber nennt bei Bedarf ein Rezept, bei dem er fehlt.
- Wiederherstellen mit Auswahl (ersetzen, ergänzen, Doppelte bestätigen): eigenes Vorhaben.
- Windows-Version: erst nach 1.0 (`docs/besprechungen/2026-10-23-tablet-und-windows.md`).
- Echtes Handy/Tablet prüfen: Kochleiste oben (quer), Menü beim langen Berühren, Schriftgrößen, Kopfhörer-Befehle.
- Cloud-Umgebung „Moltobene“: Artefakte liegen teils auf anderen Speicherhosts (z. B. `productionresultssa17…`); ergänzen nur nach Rückfrage.

## Weg zu Version 1.0 (Abnahmeliste)
1. Prüfung auf echtem Handy durch den Projektinhaber: Blättern, Vorlesen mit TalkBack, Spracheingabe, Kopfhörertasten, „Aufnehmen“, „Aus Audio“, Texterkennung/Übersetzung messen (#52, #62).
2. Teigwissen-Artikel und Erklärtexte im Teigrechner gegenlesen lassen (oder „ohne Gewähr“).
3. Store-Auftritt (#73): eigene Gerichte-Fotos, Texte, Spendenlink nur im Store-Eintrag; Marke „Molto Bene“ vorher prüfen.
4. `/pruefrunde` vor 1.0 (automatisch laut `CLAUDE.md`); Issues erst nach Freigabe.
Offene Issues: #16 (geprüft: „Nach neuer Version suchen“ ist noch nicht gebaut, obwohl die Vision es nennt), #47, #52, #57, #59, #62, #71, #73–#78.

## Arbeitsweise (bewährt)
- Ein Zweig je Aufgabe, bauen mit „Run workflow“ auf dem Zweig, auf grün warten, **Bildschirmfotos ansehen**, dann als Squash auf `main` (bei Konflikten durch alte Squash-Basis: Baum des Zweigs übernehmen, wenn `main` sein Vorgänger-Inhalt ist). Ein Build dauert ca. 25 Minuten.
- Cloud-Sitzung (ohne `gh`): Build per GitHub-Werkzeug „run_workflow“ (`build.yml`, ref = Zweig); Stand über `https://api.github.com/repos/boerni328-bene/Moltobene/actions/runs/<id>/jobs`. Push auf `main` nur nach ausdrücklicher Freigabe je Version; kein Force-Push.
- Fehlersuche: Artefakt `testbericht-<version>`; Lint-Fehler (z. B. `NonObservableLocale`) lassen den Build scheitern.
- Stolpersteine: `remember { }` darf nicht `Unit` liefern; Eigenschaften in ViewModels vor `init`; in Compose Lambdas statt Funktionsverweisen; bei durchsichtiger Leiste Tests mit `performSemanticsAction(OnClick)`; Pseudosprache setzt Werte in »…«; Actions-Speicher kann voll sein.
- Parallele Sitzungen kommen vor: vor Commit, Push und Versionssprung `git fetch origin`, Zweig und `origin/main` prüfen.
