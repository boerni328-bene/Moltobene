# Moltobene bei Google registrieren – Schritt für Schritt

**Nur falls sich der Projektinhaber dafür entscheidet.** Stand 31.12.2026 ist offen, ob Moltobene überhaupt registriert wird (#75). Hintergrund: `docs/marktberichte/2026-12-31-google-entwicklerverifizierung.md`. Grundlage sind Googles Hilfeseiten vom 31.12.2026; die Knöpfe können inzwischen anders heißen.

**Nie in den Chat, in ein Issue oder ins Repository schreiben:** Ausweis, Adresse, Telefonnummer, Zahlungsdaten, Passwörter.

## 1. Bereitlegen
- Ein Google-Konto, das dauerhaft bleibt. Zahlungsprofil und Kontoart lassen sich bei Privatkonten später nicht wechseln.
- Ein gültiger Lichtbildausweis aus dem EWR oder der Schweiz: Reisepass, Personalausweis, Führerschein oder Aufenthaltstitel.
- Ein Adressnachweis, **höchstens 90 Tage alt**: Rechnung für Strom, Wasser, Gas, Internet oder Kabelfernsehen, Schreiben der Versicherung, Konto- oder Kreditkartenauszug. Ein amtlicher Ausweis mit Adresse wird ebenfalls genannt.
- E-Mail-Adresse und Telefonnummer, die einen Code empfangen können.
- 25 US-Dollar, laut Google einmalig.

Name und Adresse müssen im Google-Zahlungsprofil **genau so** stehen wie auf dem Nachweis (Schreibweise, zweiter Vorname, Hausnummer).

## 2. Konto anlegen (Projektinhaber)
1. https://android.google.com/developerconsole/developers öffnen und anmelden. Das ist die „Android Developer Console“ für Apps außerhalb von Google Play, nicht die „Play Console“.
2. Verteilung: **Full distribution** (volle Verteilung). Das kostenlose „Limited distribution“ reicht nur für 50 Geräte; ein Wechsel geht nur mit einem neuen Konto.
3. Kontoart: **Personal** (privat). Auch das ist endgültig.
4. Entwicklername: „Moltobene“ ist möglich, er darf vom echten Namen abweichen.
5. Zahlungsprofil auswählen oder anlegen, E-Mail und Telefon mit dem Code bestätigen, Nutzungsbedingungen lesen, Gebühr bezahlen.
6. Ausweis und Adressnachweis hochladen und auf die Bestätigung warten. Eine Dauer nennt Google nicht. Vorher lässt sich keine App eintragen.

## 3. App eintragen
1. „Package names“ → „Register package name“.
2. Paketname: `com.moltobene.app`, Anzeigename: `Moltobene`.
3. „Select key“ oder „Add key“, SHA-256-Fingerabdruck (öffentlich, steht auch im README):

   `2A:8A:99:1C:E9:68:47:D2:0B:AC:DF:74:4F:1E:E8:95:E7:28:35:8B:06:83:EA:99:3E:42:58:65:F6:D5:2C:1A`
4. Kennt Google die App schon, verlangt es einen Nachweis: „Upload APK“ zeigt einen kurzen Text zum Kopieren. **Hier anhalten** und Claude Bescheid geben; daraus entsteht eine eigens signierte Nachweis-APK, die nur bei Google hochgeladen wird.
5. Google bestätigt per E-Mail. In der Liste steht dann „Registered“.

Der Schlüssel unter `D:\Claude\Schluessel\moltobene` wird dabei nie hochgeladen oder weitergegeben.

## 4. Danach (Claude)
- README: Hinweis „noch nicht registriert“ und die Anleitung zur Freigabe anpassen (deutsch und englisch).
- #75 abschließen, Übergabe aktualisieren.
- Kommt später F-Droid mit eigener Signatur dazu: dessen Fingerabdruck als weiteren Schlüssel eintragen („Adding additional keys“).

## Für die Nachweis-APK (Technik)
- Datei `app/src/main/assets/adi-registration.properties`, Inhalt genau der Text aus der Konsole. Release-Build mit dem vorhandenen Schlüssel; sie muss nicht veröffentlicht werden. Google erlaubt auch ein leeres Projekt mit demselben Paketnamen.
- Der Text ist an das Entwicklerkonto gebunden, das Repository ist öffentlich: vorher mit dem Projektinhaber klären, ob er auf einen Zweig darf oder über ein Actions-Secret in den Build kommt.

## Was sichtbar wird
E-Mail und Telefonnummer sind laut Google nicht öffentlich. Der Entwicklername dient vor allem der eigenen Übersicht. Zum rechtlichen Namen und zur Adresse steht auf den gelesenen Seiten keine ausdrückliche Zusage; bei der Anmeldung darauf achten.

## Quellen
[Erste Schritte](https://support.google.com/android-developer-console/answer/16604405?hl=en) · [Verteilung](https://support.google.com/android-developer-console/answer/16640817?hl=en) · [Benötigte Angaben](https://support.google.com/android-developer-console/answer/16640818?hl=en) · [Dokumente je Land](https://support.google.com/android-developer-console/answer/16501669?hl=en) (Deutschland und Österreich gelesen) · [Identität bestätigen](https://support.google.com/android-developer-console/answer/16641416?hl=en) · [Paketnamen eintragen](https://support.google.com/android-developer-console/answer/16640821?hl=en)
