<img src="docs/logo/moltobene-icon-512.png" alt="Logo von Moltobene: ein weißes „MB“ mit Lächeln auf Blau, rundherum Kochbuch, Foto, Kamera, Internet, Video und Datei" width="128" align="right">

# Moltobene

_Moltobene sammelt Kochrezepte aus allen Quellen an einem Ort, lokal gespeichert, ohne Cloud._

Kostenlos, ohne Werbung, ohne Konto und ohne Tracking. Ins Internet geht die App nur auf Wunsch: wenn ein Rezept aus einem Link übernommen oder das Sprachpaket für die Übersetzung bzw. das Erkennungspaket für die Spracheingabe heruntergeladen wird. Die App hat nur zwei Berechtigungen: den Internetzugang dafür und das Mikrofon für die Spracheingabe und das Einsprechen von Rezepten. Das Mikrofon wird erst beim ersten Antippen abgefragt.

> **Hinweis zu Version 0.14.0:** Sie enthielt unbemerkt einen Baustein von Microsoft, der nach jeder Texterkennung Nutzungsdaten an Microsoft gesendet hat (in einer Prüfung nachgewiesen, [#49](https://github.com/boerni328-bene/Moltobene/issues/49)), und dafür die Internet-Berechtigung. Ab Version 0.14.1 ist dieser Baustein entfernt; jede neue Version wird beim Bauen darauf geprüft. Bitte auf die neueste Version aktualisieren.

## Was die App kann

### Rezepte sammeln

- Selbst eintippen und bearbeiten: Titel, Foto, Portionen, Zeiten, Zutaten, Zubereitung, Quelle, Schlagwörter und eigene Notizen
- Aus Internetseiten übernehmen: Link einfügen oder die Seite aus dem Browser an Moltobene teilen. Titel, Zutaten, Zubereitung, Portionen, Zeiten und Foto kommen ins Rezept, die Quelle bleibt erhalten.
- Aus YouTube-Videos übernehmen (bestmöglicher Versuch): Die App liest das Rezept aus der Videobeschreibung. Ihre Links stehen zur Auswahl, so lässt sich das ganze Rezept auf Wunsch von einer Internetseite übernehmen. Der Link zum Video bleibt getrennt von der Quelle unter „Video“ gespeichert.
- Aus Fotos übernehmen: Die Texterkennung liest Titel, Zutaten und Zubereitung aus Fotos von Kochbuch, Zettel oder Bildschirmfoto, auch über mehrere Seiten (Deutsch, Englisch, Italienisch, Französisch, Spanisch). Die Originalseiten lassen sich beim Rezept behalten.
- Aus Text übernehmen: eingefügt aus Nachrichten, E-Mails oder Notizen oder per „Teilen mit…“ aus anderen Apps, auch als Textdatei
- Aus Datei übernehmen: Rezeptdateien aus Moltobene oder im offenen Standard schema.org, direkt aus WhatsApp, E-Mail oder dem Dateimanager, ohne Internet
- Aus Sprache (Beta, nur Deutsch): ein Rezept einsprechen („Aufnehmen“) oder aus einer Audiodatei auf dem Gerät übernehmen, z. B. aus einer Sprachnachricht
- Grundrezepte zum Übernehmen, z. B. Tomaten- und Béchamelsauce

Was aus Internetseiten, Fotos, Texten, Dateien oder Sprache kommt, wird zuerst ein Entwurf, der sich prüfen und bearbeiten lässt.

### Finden und kochen

- Kochbuch durchsuchen (auch mitten im Wort), sortieren, nach Schlagwörtern filtern und Favoriten merken
- Mit dem Rezept kochen: Der Bildschirm bleibt an (einstellbar), Zutaten lassen sich abhaken und der aktuelle Schritt markieren; darunter stehen die Zutaten, die der Schritt nennt
- Mengen umrechnen: nach Portionen, nach einer Zutat oder für eine andere Backform
- Timer aus den Zeitangaben eines Schritts; sie klingeln nur, solange die App geöffnet ist
- Vorlesen mit Stimmen, die ohne Internet funktionieren, auch über Kopfhörertasten steuerbar
- Spracheingabe (Beta, nur Deutsch): nach Antippen des Mikrofon-Knopfes „Weiter“, „Zurück“, „Wiederholen“ oder „Stopp“

### Teig

- Teigrechner für Pizza, Brot, Pasta und Kuchen; das Ergebnis wird ein Rezept
- Zeitplan für Pizza- und Brotteig: vom Backtermin zurückgerechnet, mit Anzeige des laufenden Teigs (ohne Wecker oder Benachrichtigung)
- Teigwissen: Artikel zu Mehl, Getreide, Backkraft und Hefe

### Übersetzen, teilen und sichern

- Rezepte übersetzen (Deutsch ↔ Englisch): direkt auf dem Gerät und ohne Internet, nachdem einmal das Sprachpaket heruntergeladen wurde (etwa 172 MB). Das Original bleibt erhalten, Abhaken und Portionen umrechnen gehen auch in der Übersetzung.
- Einzelne Rezepte teilen: als gut lesbaren Text mit Foto oder als Rezeptdatei im offenen Standard schema.org. Eigene Notizen bleiben dabei privat. Die Zutaten lassen sich auch allein als Liste teilen.
- Das ganze Kochbuch inklusive Fotos als Datei sichern und wiederherstellen, z. B. für den Umzug auf ein neues Gerät
- Darstellung wählen: hell, dunkel oder wie das Gerät, in fünf ruhigen Farbwelten (Schiefer, Kobalt, Salbei, Terrakotta, Safran); auch für Tablets

## Installation

1. Unter [Releases](https://github.com/boerni328-bene/Moltobene/releases/latest) die Datei `moltobene-<Version>.apk` herunterladen.
2. Die Datei auf dem Gerät öffnen. Beim ersten Mal fragt Android, ob der Browser bzw. Dateimanager Apps installieren darf; das einmal erlauben.

Voraussetzung ist Android 8.0 oder neuer.

**Updates** werden genauso installiert, das Kochbuch bleibt dabei erhalten. Eine Sicherung vorher (Einstellungen → Kochbuch sichern) schadet trotzdem nie.

### Wenn Android die Installation ablehnt (ab 2027)

Google führt ab Januar 2027 schrittweise weltweit eine Prüfung ein: Apps, deren Entwickler nicht bei Google registriert sind, lassen sich dann nur noch nach einer einmaligen Freigabe installieren und aktualisieren. Das gilt auch für Dateien von GitHub. Moltobene ist noch nicht registriert (Stand 31.12.2026). Einen genauen Termin für Europa nennt Google nicht; solange Android nichts meldet, ist nichts zu tun.

Die Freigabe dauert einmalig 24 Stunden. Die Namen der Menüs können je nach Hersteller abweichen:

1. Entwickleroptionen einschalten: Einstellungen → Über das Telefon → siebenmal auf „Build-Nummer“ tippen.
2. Einstellungen → System → Entwickleroptionen → „Apps von nicht bestätigten Entwicklern zulassen“ einschalten und der Anleitung folgen. Das Gerät wird dabei neu gestartet.
3. Nach 24 Stunden dort bestätigen und wählen, ob die Freigabe sieben Tage oder unbegrenzt gilt.
4. Die APK öffnen und bei der Warnung „Trotzdem installieren“ wählen.

Die Freigabe gilt für alle nicht registrierten Entwickler, nicht nur für Moltobene. Deshalb nur Dateien aus vertrauenswürdiger Quelle installieren und im Zweifel die [Echtheit prüfen](#echtheit-prüfen). Ist die Freigabe abgelaufen, lassen sich auch Updates erst nach einer neuen Freigabe installieren. Einzelheiten stehen in der [Hilfe von Google](https://support.google.com/android/answer/17588095?hl=de).

## Echtheit prüfen

Moltobene wird nicht über den Play Store verteilt. Ob eine APK wirklich aus diesem Projekt stammt und unverändert ist, lässt sich auf drei Wegen prüfen:

- **Fingerabdruck des Signaturzertifikats (SHA-256).** Alle Versionen sind mit demselben Schlüssel signiert:

  `2A:8A:99:1C:E9:68:47:D2:0B:AC:DF:74:4F:1E:E8:95:E7:28:35:8B:06:83:EA:99:3E:42:58:65:F6:D5:2C:1A`

  Android installiert ein Update nur, wenn dieser Schlüssel passt. Prüfen lässt er sich mit `apksigner verify --print-certs moltobene-<Version>.apk` aus den Android-Build-Tools.
- **Prüfsumme (SHA-256).** Sie steht in der Beschreibung jedes Releases und liegt dort als Datei `moltobene-<Version>.apk.sha256`. Prüfen unter Windows mit `certutil -hashfile moltobene-<Version>.apk SHA256`, unter Linux mit `sha256sum -c moltobene-<Version>.apk.sha256`.
- **Herkunftsnachweis von GitHub** (ab Version 0.3.1). `gh attestation verify moltobene-<Version>.apk --repo boerni328-bene/Moltobene` bestätigt, dass die Datei in diesem Repository von GitHub Actions gebaut wurde.

## Datenschutz

- Rezepte, Fotos und Notizen liegen nur auf dem Gerät. Keine Cloud, kein Konto, keine Weitergabe an Dritte. Inhalte verlassen das Gerät nur, wenn sie selbst geteilt oder gesichert werden.
- Die automatische Android-Cloud-Sicherung ist abgeschaltet. Gesichert wird über die eigene Sicherungsdatei; sie ist nicht verschlüsselt.
- Fotos werden verkleinert und ohne Aufnahmeort gespeichert und geteilt.
- Die Texterkennung ([PP-OCRv6](https://github.com/PaddlePaddle/PaddleOCR) mit [ONNX Runtime](https://onnxruntime.ai), beides quelloffen) ist fest eingebaut und läuft nur auf dem Gerät, ohne Internet und ohne Google-Dienste.
- Das Mikrofon wird nur für die Spracheingabe beim Kochen und zum Einsprechen eines Rezepts gebraucht und erst beim ersten Antippen abgefragt. Es hört nur zu, solange der Knopf an ist (beim Einsprechen bis „Fertig“) und der Bildschirm an ist. Die Sprache wird vollständig auf dem Gerät erkannt ([Vosk](https://alphacephei.com/vosk/), quelloffen); Ton wird weder gespeichert noch gesendet, vom Einsprechen bleibt nur der erkannte Text. Audiodateien, die für „Aus Audio übernehmen“ gewählt werden, bleiben unverändert und werden nicht kopiert.
- Ins Internet geht die App nur auf Wunsch: bei „Aus Link übernehmen“ und beim Herunterladen des Sprachpakets oder des Erkennungspakets. Nach neuen Versionen sucht sie nicht selbst.
- Bei „Aus Link übernehmen“ wird genau diese eine Seite geladen und, falls vorhanden, ihr Foto. Die Seite (und der Server, von dem das Foto kommt) erfährt dabei – wie bei jedem Browser – die IP-Adresse des Geräts, die Uhrzeit und die eingestellte Sprache. Die Verbindung ist immer verschlüsselt, Cookies werden nicht gespeichert, Angaben zum Gerät werden nicht mitgeschickt.
- Sprachpaket (Übersetzung) und Erkennungspaket (Spracheingabe) kommen von dieser Projektseite auf GitHub; GitHub erfährt dabei die IP-Adresse des Geräts, die Uhrzeit und die eingestellte Sprache. Rezepte werden nie gesendet: Übersetzt wird vollständig auf dem Gerät, mit den quelloffenen Modellen [OPUS-MT](https://huggingface.co/Helsinki-NLP) der Universität Helsinki (CC BY 4.0).

Eine kurze Datenschutzerklärung steht auch in der App unter Einstellungen → Info → „Datenschutz“.

## Lizenz

Moltobene steht unter der [GNU General Public License v3.0](LICENSE) (GPL-3.0): Die App darf frei genutzt, weitergegeben und verändert werden; veränderte Fassungen müssen wieder unter derselben Lizenz und mit Quelltext erscheinen. Die eingebauten Bausteine haben eigene Lizenzen (Apache 2.0, MIT, CC BY 4.0), sie stehen in der App unter Einstellungen → Info → „Open-Source-Lizenzen“.

## Weiteres

- [Änderungsprotokoll](CHANGELOG.md)
- [Sicherheitslücken melden](SECURITY.md)

## English

_Moltobene collects recipes from every source in one place, stored locally, without a cloud._

Free, no ads, no account, no tracking. The app is available in English and German.

Recipes can be typed in or imported from web pages, YouTube descriptions (best effort), photos, text, recipe files and speech. The cookbook can be searched, tagged and marked with favorites. While cooking: check off ingredients, adjust amounts, run timers, have steps read aloud and use voice commands. There is also a dough calculator for pizza, bread, pasta and cake (with a schedule for pizza and bread), on-device translation between German and English, sharing of single recipes, and backup of the whole cookbook. Voice features (voice commands, recording a recipe, import from audio) are in beta and understand German only.

The app only goes online on request: when a recipe is imported from a link, or when the language pack for translation or the recognition pack for voice input is downloaded. It has two permissions: internet access and the microphone. The microphone is requested on first tap and used only for voice input while cooking and for recording a recipe; speech is recognized on the device, and no audio is stored or sent.

Note: version 0.14.0 unintentionally contained a Microsoft component that sent usage data to Microsoft after each text recognition (verified in a test, [#49](https://github.com/boerni328-bene/Moltobene/issues/49)), along with the internet permission. The component was removed in 0.14.1, and every build is now checked for it; please update to the latest version.

To install, download `moltobene-<version>.apk` from [Releases](https://github.com/boerni328-bene/Moltobene/releases/latest) and open it on a device with Android 8.0 or newer. Starting in January 2027, Google is gradually rolling out a check worldwide: apps from developers who are not registered with Google can then only be installed or updated after a one-time approval with a 24-hour wait (Settings → System → Developer options, see [Google’s help page](https://support.google.com/android/answer/17588095?hl=en)). Moltobene is not registered yet. The signing certificate fingerprint and checksums are listed above under “Echtheit prüfen”. Moltobene is licensed under the [GNU General Public License v3.0](LICENSE); the licenses of the included components are listed in the app under Settings → About → “Open-source licenses”.
