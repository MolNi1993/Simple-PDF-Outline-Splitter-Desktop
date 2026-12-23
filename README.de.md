<p align="center">
  <img src="docs/icon.png" width="112" alt="App-Symbol von Outline Splitter">
</p>

<h1 align="center">Simple PDF Outline Splitter Desktop</h1>

<p align="center">
  <b>PDF-Dateien nach ihrer Gliederung (Lesezeichen) aufteilen – unter Windows und Linux</b><br>
  nach Ebene oder ausgewählten Punkten · Links und Anmerkungen bleiben erhalten · 11 Oberflächensprachen · offline
</p>

<p align="center">
  <a href="LICENSE"><img alt="Lizenz: Apache-2.0" src="https://img.shields.io/badge/License-Apache--2.0-blue"></a>
  <img alt="Windows 10/11 x64" src="https://img.shields.io/badge/Windows-10%20%7C%2011%20x64-0078D4">
  <img alt="Linux x86-64" src="https://img.shields.io/badge/Linux-x86--64-FCC624">
  <a href="../../releases/latest"><img alt="Version 4.0" src="https://img.shields.io/badge/Version-4.0-success"></a>
  <img alt="Keine Internetverbindung nötig" src="https://img.shields.io/badge/Internet-not%20required-lightgrey">
</p>

<p align="center">
  <a href="README.md">English</a> ·
  <a href="README.fr.md">Français</a> ·
  <b>Deutsch</b> ·
  <a href="README.ru.md">Русский</a> ·
  <a href="README.zh.md">中文</a> ·
  <a href="README.hi.md">हिन्दी</a>
</p>

---

Outline Splitter teilt ein PDF entlang seiner Gliederung in mehrere PDFs auf – also entlang der Lesezeichen, die ein PDF-Programm als Inhaltsverzeichnis anzeigt. Du bekommst eine Datei je Kapitel, je Abschnitt oder nur für die Punkte, die du auswählst. Alles geschieht auf deinem Rechner; das Programm verbindet sich nie mit dem Internet.

Das Besondere: **Fast alles bleibt erhalten.** Anmerkungen (auch eigene Daten anderer Apps), Formularfelder, die Gliederung selbst, Links, Anhänge, Ebenen, Metadaten, Sprache und Seitenbezeichnungen werden in jeden Teil übernommen. Links in ein anderes Kapitel zeigen danach auf die passende Teildatei, und Verweise auf Seiten außerhalb einer Datei werden gekappt – deshalb sind die Teile zusammen kaum größer als das Original.

Dies ist die Desktop-Ausgabe der Android-App [Outline Splitter](https://github.com/MolNi1993/Simple-PDF-Outline-Splitter), mit derselben Technik und denselben Ergebnissen.

**Download:** Installationsprogramm, portable Ausgabe, AppImage und `.deb`-Paket liegen auf der [Releases-Seite](../../releases/latest). Benötigt Windows 10 oder 11 (64 Bit) oder eine 64-Bit-Linux-Distribution (x86-64). Java muss nicht installiert sein.

<table align="center">
<tr>
<td align="center"><img src="docs/images/de/3_whole.png" width="410" alt="Ganzes PDF nach Ebene aufteilen, mit Vorschau"><br><sub>Ganzes PDF nach Ebene aufteilen, mit Vorschau</sub></td>
<td align="center"><img src="docs/images/de/4_select.png" width="410" alt="Punkte in der Gliederung auswählen"><br><sub>Punkte in der Gliederung auswählen</sub></td>
</tr>
<tr>
<td align="center"><img src="docs/images/de/5_running.png" width="410" alt="Fortschritt, vergangene Zeit und Restzeit"><br><sub>Fortschritt, vergangene Zeit und Restzeit</sub></td>
<td align="center"><img src="docs/images/de/6_finished.png" width="410" alt="Ergebnis (dunkles Farbschema)"><br><sub>Ergebnis (dunkles Farbschema)</sub></td>
</tr>
<tr>
<td align="center"><img src="docs/images/de/2_start.png" width="410" alt="Dateien hineinziehen"><br><sub>Dateien hineinziehen</sub></td>
<td align="center"><img src="docs/images/de/1_language.png" width="410" alt="Erster Start: Sprache wählen"><br><sub>Erster Start: Sprache wählen</sub></td>
</tr>
</table>

## Funktionen

* **Nach Ebene aufteilen** – Ebene 1 teilt an den obersten Punkten (z. B. Kapiteln), Ebene 2 zusätzlich an deren Unterpunkten usw. Eine Vorschau zeigt, welche Punkte eine neue Datei beginnen.
* **Punkte auswählen** – in der aufgeklappten Gliederung einen oder mehrere Punkte ankreuzen. Jeder wird mit seinen Unterpunkten exportiert, als eigene Datei oder alle zusammen in einer.
* **Eingabe** – Hineinziehen, einzelne Dateien, Mehrfachauswahl oder ganze Ordner; jede weitere Auswahl ergänzt die Liste. PDFs lassen sich auch über das Kontextmenü des Dateimanagers öffnen.
* **Ausgabe** – neben der jeweiligen Quelldatei oder in einem dauerhaften Standardordner, auf Wunsch mit Unterordner je PDF. Vorhandene Dateien werden nie überschrieben, stattdessen wird „ (2)“ angehängt.
* **Fortschritt** – Prozent, vergangene und geschätzte restliche Zeit im Fenster, in der Titelleiste und in der Windows-Taskleiste; endet ein Lauf im Hintergrund, erscheint eine Benachrichtigung. Während eines Laufs geht der Rechner nicht in den Ruhezustand.
* **Optionen** – geteilte Seiten in beide Teile, originale Seitenzahlen, Anhänge in jeden Teil, verlustfrei verkleinern.
* **11 Sprachen** – Englisch, Deutsch, Mandarin (vereinfachtes Chinesisch), Hindi, Spanisch, Französisch, Hocharabisch, Bengali, Portugiesisch, Russisch und Urdu. Beim ersten Start erscheint die Sprachwahl; später lässt sich die Sprache unter ⋮ → „Einstellungen …“ ändern. Arabisch und Urdu werden von rechts nach links angezeigt.
* **Helles und dunkles Farbschema**, standardmäßig wie das System.

## Installation

**Windows**

| Datei | |
|---|---|
| `Simple-PDF-Outline-Splitter-Desktop-v4.0-Windows-x64-Setup.exe` | Installation für den aktuellen Benutzer, ohne Administratorrechte. Legt einen Startmenü-Eintrag an und auf Wunsch eine Verknüpfung auf dem Desktop sowie „Mit Outline Splitter aufteilen“ im Kontextmenü von PDF-Dateien. |
| `Simple-PDF-Outline-Splitter-Desktop-v4.0-Windows-x64-Portable.zip` | Entpacken und `OutlineSplitter.exe` starten. Einstellungen und Protokolle bleiben im Programmordner. |

Die Dateien sind nicht mit einem gekauften Zertifikat signiert. Windows SmartScreen kann deshalb beim ersten Start warnen: „Weitere Informationen“ → „Trotzdem ausführen“. Den Download kannst du mit der Prüfsumme in `SHA256SUMS.txt` vergleichen.

**Linux**

| Datei | |
|---|---|
| `Simple-PDF-Outline-Splitter-Desktop-v4.0-Linux-amd64.deb` | Für Debian, Ubuntu, Linux Mint und andere: `sudo apt install ./Simple-PDF-Outline-Splitter-Desktop-v4.0-Linux-amd64.deb` |
| `Simple-PDF-Outline-Splitter-Desktop-v4.0-Linux-x86_64.AppImage` | Für alle Distributionen (glibc 2.17 oder neuer): ausführbar machen (`chmod +x`) und starten. |

## Bedienung

1. **PDFs hinzufügen** – ins Fenster ziehen oder „Datei“, „Mehrere“ bzw. „Ordner“ benutzen.
2. **Festlegen, was passieren soll** – „Ganzes PDF aufteilen“ mit einer Gliederungsebene oder „Punkte auswählen“ und das Gewünschte ankreuzen.
3. **Bei Bedarf:** im Bereich „Ausgabe“ einen Standard-Ausgabeordner und weitere Optionen festlegen.
4. **„Jetzt aufteilen“** anklicken. Seiten vor dem ersten Gliederungspunkt werden als „000 Vorspann“ gespeichert. Ein Klick auf ein Ergebnis öffnet die Datei.

| Tastenkürzel | |
|---|---|
| Strg+O | Dateien hinzufügen |
| Strg+Umschalt+O | Ordner hinzufügen |
| Strg+Eingabe | Aufteilen starten |
| Strg+L | Debug-Protokoll anzeigen |
| Strg+, | Einstellungen |

## Gut zu wissen

* PDFs ohne Gliederung lassen sich nicht aufteilen. PDFs, die zum Öffnen ein Kennwort verlangen, werden nicht unterstützt.
* Schränkt ein PDF nur Rechte ein, werden seine Teile ohne Verschlüsselung gespeichert.
* Der Strukturbaum für Vorleseprogramme (Tags) und XFA-Formulardaten beschreiben das ganze Dokument und fehlen in den Teilen; gewöhnliche Formularfelder bleiben erhalten. Digitale Signaturen verlieren ihre Gültigkeit, weil jeder Teil eine neue Datei ist.

## Daten und Privatsphäre

Das Programm enthält keine Netzwerkfunktionen, keine Telemetrie und keine Update-Prüfung. Gespeichert werden nur Einstellungen und Debug-Protokolle:

| | Einstellungen | Protokolle |
|---|---|---|
| Windows | `%LOCALAPPDATA%\Outline Splitter` | `…\logs` |
| Windows, portabel | `data` im Programmordner | `data\logs` |
| Linux | `~/.config/outline-splitter` | `~/.local/state/outline-splitter/logs` |

Das Debug-Protokoll läuft in den ersten 24 Stunden nach dem ersten Start, danach nur in der ersten Minute nach jedem Start (einstellbar von 0 Minuten bis „dauerhaft“). Es enthält Dateinamen, Schritte, Zeiten, das Betriebssystem und Fehler, aber keine PDF-Inhalte; der Pfad des Benutzerordners wird durch `~` ersetzt.

## Selbst bauen

Voraussetzungen: Linux mit JDK 17 oder neuer; für die Pakete zusätzlich `curl`, `python3`, `unzip`, `nsis`, `gcc-mingw-w64-x86-64`, `squashfs-tools` und `dpkg-deb`. Auch die Windows-Pakete entstehen unter Linux.

```bash
./gradlew dist-linux dist-windows          # Programmdateien in build/dist/
bash packaging/build_packages.sh           # alle Pakete in build/packages/
bash packaging/build_packages.sh windows   # nur ein Betriebssystem
./gradlew test                             # Tests
./gradlew screenshots                      # Bilder in docs/images/
python3 tools/gen_strings.py               # Texte aller 11 Sprachen neu erzeugen
```

Alle Texte stehen in `tools/strings/*.py`, je Eintrag alle Sprachen nebeneinander. Das Test-PDF ist frei erfunden und lässt sich mit `tools/make_test_pdf.py` neu erzeugen. Ist Java installiert, startet `java -jar outline-splitter.jar` in `build/dist/<System>/app` das Programm direkt.

```
gradle.properties                Versionsnummer
src/main/kotlin/io/github/outlinesplitter/
  Outline.kt                     Gliederung lesen (alle Ebenen), Seitenbereiche, Aufteilungsplan
  PartWriter.kt                  einen Teil schreiben: Seiten behalten, Verweise bereinigen
  PdfOutlineSplitter.kt          Ablauf je PDF (Plan, Dateinamen, Fortschritt)
  SplitController.kt             Zustand, Modus, Auswahl, Ablauf über alle Eingaben
  SplitRunner.kt, Desktop.kt     Hintergrundlauf, Taskleiste, Benachrichtigungen, Farbschema
  SingleInstance.kt              Dateien an das bereits offene Fenster übergeben
  Storage.kt, AppDirs.kt         Eingaben, Ausgabeordner, Ordner des Programms
  DebugLog.kt                    Debug-Protokoll und Absturzberichte
  ui/                            Fenster, Dialoge, Einstellungen (Compose Multiplatform)
tools/                           Texte und Generator, Test-PDF-Generator
packaging/                       Starter, Installationsprogramm, Desktop-Dateien, Lizenzen, Bauskript
```

## Fremdsoftware

[Apache PDFBox](https://pdfbox.apache.org/), [Compose Multiplatform](https://github.com/JetBrains/compose-multiplatform), [FileKit](https://github.com/vinceglb/FileKit), [JNA](https://github.com/java-native-access/jna) und eine verkleinerte Java-Laufzeit von [Eclipse Temurin](https://adoptium.net/). Die vollständige Liste mit Lizenzen steht in [packaging/licenses](packaging/licenses/THIRD-PARTY.txt).

## Lizenz

[Apache License 2.0](LICENSE)
