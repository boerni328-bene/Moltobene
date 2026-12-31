# Google-Entwicklerverifizierung: Lage am 31.12.2026

Prüfung zu #75, ergänzt den Marktbericht vom 09.10.2026. Bisheriger Beschluss des Projektinhabers (11.10.2026): registrieren als Privatperson, aber erst Richtung 1.0. **Stand 31.12.2026: offen, ob überhaupt registriert wird.** Anleitung für den Fall: `docs/google-registrierung.md`.

## Was sicher ist (Angaben von Google)
- **Termin:** Die weltweite Einführung beginnt im Januar 2027 mit sieben Verteilern (Google Play, Galaxy Store, Honor, Oppo, Xiaomi, Transsion, Vivo) und wird „over several months“ auf alle Länder und alle Installationswege ausgeweitet, also auch auf APKs von GitHub ([Blog, 19.11.2026](https://developer.android.com/blog/posts/android-developer-verification-2027)). Für andere Stores nennt Google März 2027 ([Leitfaden für Stores](https://developer.android.com/developer-verification/guides/distributor-resources)).
- **Offen:** Für direkt installierte APKs nennt Google keinen Monat, für Deutschland, Österreich, die Schweiz oder die EU weder Termin noch Sonderregel.
- **Betroffen:** zertifizierte Geräte ab Android 8.
- **Ohne Registrierung** ([FAQ](https://developer.android.com/developer-verification/guides/faq), [Hilfe](https://support.google.com/android/answer/17588095?hl=de)): Installation nur nach einer einmaligen Freigabe in den Entwickleroptionen mit 24 Stunden Wartezeit, danach sieben Tage oder unbegrenzt gültig, oder per Kabel (ADB). **Das gilt auch für Updates**: Ohne Freigabe schlagen sie fehl. Ob installierte Apps weiterlaufen, sagt Google auf den gelesenen Seiten nicht ausdrücklich.
- **Volle Registrierung:** 25 $, Lichtbildausweis, Adressnachweis, geprüfte E-Mail und Telefonnummer. Eingetragen werden Paketname und SHA-256-Fingerabdruck; bei schon verbreiteten Paketnamen wird zusätzlich eine selbst signierte APK hochgeladen. Der private Schlüssel bleibt hier. Die Anmeldung ist schon möglich.
- **Kostenloses Konto:** jetzt bis 50 Geräte (im Oktober noch 20), jedes einzeln freigeschaltet. Für öffentliche Downloads ungeeignet.
- **Paketname:** Hat kein Schlüssel 50 oder mehr bekannte Installationen, gilt „wer zuerst kommt“. Ein Fremder könnte `com.moltobene.app` also theoretisch vorher eintragen.

## Was unsicher ist
- **Sichtbarkeit des Namens:** Google schreibt, die Angaben dienten nur der Prüfung und Zuordnung. Laut Android Authority werden sie Nutzern nicht gezeigt. Eine ausdrückliche Zusage steht nicht auf den gelesenen Google-Seiten. Bei Google Play gelten andere Regeln.
- **EU:** Die Kommission beobachtet die Lage und spricht mit Google über Artikel 6(4) des Digital Markets Act, hat sich aber nicht festgelegt ([Antwort E-000612/2026 vom 01.04.2026](https://redmapl3.europarl.europa.eu/RedmapFront/media/reds_iMaQp_Asw/E-10-2026-000612-ASW/E-10-2026-000612-ASW_en.pdf)). Ein förmliches Verfahren dazu ist nicht belegt.
- **F-Droid, IzzyOnDroid:** Beide lehnen die Pflicht ab („Keep Android Open“), ein fester Plan ist nicht bekannt.

## Bewertung für Moltobene
- Kurzfristig ändert sich nichts; README erklärt die Installation ohne Registrierung.
- Das Hauptrisiko sind **ausbleibende Updates** bei vorhandenen Nutzern, nicht nur neue Installationen.
- Empfehlung: Die Registrierung nicht an 1.0 binden, sondern bis Ende Februar 2027 erledigen, falls 1.0 bis dahin nicht erschienen ist. Die Entscheidung liegt beim Projektinhaber und ist offen; die Registrierung (Ausweis, Zahlung) ist nur ihm selbst möglich.
- Ohne Registrierung bleibt die App nutzbar: Installation und Updates gehen dann über die einmalige Freigabe, wie im README beschrieben.
