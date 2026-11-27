# Befundbögen

Alle 28 Vorlagen für die physiotherapeutische Untersuchung nach ICF (BFS für Physiotherapie Cham) als originale Word-Dateien, gesammelt in einer kleinen App. Die Vorlagen bleiben immer leer: herunterladen, in Word ausfüllen, weiterleiten, und beim nächsten Mal wieder frisch herunterladen.

## Android-App

**[Befundboegen.apk herunterladen](https://github.com/Leonyx23/Befund/raw/main/docs/app/Befundboegen.apk)** (ca. 4 MB, ab Android 10)

1. Link am Handy öffnen und die Datei herunterladen.
2. Die APK antippen. Beim ersten Mal fragt Android, ob dein Browser oder Dateimanager Apps installieren darf: erlauben.
3. „Befundbögen“ öffnen. Alle Formulare sind in der App enthalten und funktionieren auch ohne Internet.

In der App speichert „Herunterladen“ eine leere Kopie unter **Downloads/Befundbögen** und bietet an, sie direkt in Word zu öffnen oder zu teilen. „Alle 28 speichern“ legt alle Formulare auf einmal dort ab.

Die App kommt nicht aus dem Play Store. Deshalb zeigt Android beim Installieren einen Hinweis zu unbekannten Quellen.

## Web-Version

Der Ordner [`docs/`](docs/) ist dieselbe App als Webseite, mit Vorschau, Suche, Download pro Formular und allen 28 als ZIP. Damit sie unter `https://leonyx23.github.io/Befund/` läuft, einmal GitHub Pages einschalten: **Settings → Pages → Branch `main`, Ordner `/docs` → Save**. Im Browser lässt sie sich dann auch als Web-App auf den Startbildschirm legen und funktioniert offline.

## Formulare

| Bereich | Formulare |
| --- | --- |
| Deckblatt & Anamnese | ICF-Deckblatt, ICF-Übersicht, Psychisch-kognitiver Bereich, Kinder vor Abschluss der Vertikalisierung |
| Inspektion & Messung | Sichtbefund und Bodychart, Körperbau – Längenmessung, Körperbau – Umfangmessung, Palpation peripherer Pulse, Untersuchung einer Region |
| Beweglichkeit & Kraft | ROM (Neutral-Null-Methode), Muskelprüfung, Grobe Kraft |
| Neurologie & Sensibilität | Allgemeiner Tonus und Kennmuskeln, Reflexe, Sensibilität und Schmerzstatus, Sensibilität und Bewegungsempfinden, Nervale Strukturen im Seitenvergleich, Koordination |
| Motorik & Funktion | Beobachten der Motorik, Auffällige Bewegungskomponenten und Vorzugshaltungen, Bewegungsübergänge, Ganganalyse, Funktionstest und Selbstversorgung, Eigene Testanordnung |
| Atmung & Belastbarkeit | Atembefund, Belastbarkeit und Vitalfunktion |
| Spezielle Befunde | Befund Mamma ablatio, Befund Wochenbett |

Die Word-Dateien liegen unter [`docs/files/`](docs/files/). „Sichtbefund und Bodychart“ war ursprünglich eine alte .doc-Datei und ist hier ins aktuelle Word-Format (.docx) umgewandelt.

## Aufbau

```
docs/        Web-App (GitHub Pages) – zugleich der Inhalt der Android-App
  files/     die 28 Word-Vorlagen
  img/       Vorschaubilder
  app/       fertige Android-App (APK)
android/     Android-Projekt (WebView, Java, ohne Zusatzbibliotheken)
```

## Android-App selbst bauen

Voraussetzungen: JDK 17 oder neuer, Android SDK (Platform 35).

```bash
cd android
export ANDROID_HOME=/pfad/zum/android-sdk
# optional, für eine eigene Signatur:
export BEFUND_KEYSTORE=/pfad/zu/keystore.jks BEFUND_KS_PASS=geheim
./gradlew assembleRelease
cp app/build/outputs/apk/release/app-release.apk ../docs/app/Befundboegen.apk
```

Ändert sich ein Formular, die Datei in `docs/files/` ersetzen (gleicher Dateiname) und die App neu bauen. Für die Web-Version reicht der Austausch der Datei; danach in `docs/sw.js` die Versionsnummer in `CACHE` erhöhen.
