<p align="center">
  <img src="docs/icon.png" width="112" alt="Outline Splitter app icon">
</p>

<h1 align="center">Simple PDF Outline Splitter Desktop</h1>

<p align="center">
  <b>Split PDF files by their outline (bookmarks) on Windows and Linux</b><br>
  by level or by selected entries · links and annotations kept · 11 interface languages · offline
</p>

<p align="center">
  <a href="LICENSE"><img alt="License: Apache-2.0" src="https://img.shields.io/badge/License-Apache--2.0-blue"></a>
  <img alt="Windows 10/11 x64" src="https://img.shields.io/badge/Windows-10%20%7C%2011%20x64-0078D4">
  <img alt="Linux x86-64" src="https://img.shields.io/badge/Linux-x86--64-FCC624">
  <a href="../../releases/latest"><img alt="Version 4.0" src="https://img.shields.io/badge/Version-4.0-success"></a>
  <img alt="No internet connection required" src="https://img.shields.io/badge/Internet-not%20required-lightgrey">
</p>

<p align="center">
  <b>English</b> ·
  <a href="README.fr.md">Français</a> ·
  <a href="README.de.md">Deutsch</a> ·
  <a href="README.ru.md">Русский</a> ·
  <a href="README.zh.md">中文</a> ·
  <a href="README.hi.md">हिन्दी</a>
</p>

---

Outline Splitter cuts a PDF into several PDFs along its outline – the bookmarks you see in the table of contents of a PDF reader. You get one file per chapter, per section, or only for the entries you pick. Everything happens on your own computer; the program never connects to the internet.

What makes it different is that **almost everything is kept**. Annotations (including custom data written by other apps), form fields, the outline itself, links, attachments, layers, metadata, language and page labels are carried over into every part. Links that point into another chapter are redirected to the matching part file, and references to pages that are not part of a file are cut – so the parts together are hardly larger than the original.

This is the desktop edition of the Android app [Outline Splitter](https://github.com/MolNi1993/Simple-PDF-Outline-Splitter), with the same engine and the same results.

**Download:** installer, portable version, AppImage and `.deb` package are on the [Releases page](../../releases/latest). Requires Windows 10 or 11 (64-bit) or a 64-bit Linux distribution (x86-64). Java does not have to be installed.

<table align="center">
<tr>
<td align="center"><img src="docs/images/en/3_whole.png" width="410" alt="Split a whole PDF by level, with preview"><br><sub>Split a whole PDF by level, with preview</sub></td>
<td align="center"><img src="docs/images/en/4_select.png" width="410" alt="Pick entries from the outline"><br><sub>Pick entries from the outline</sub></td>
</tr>
<tr>
<td align="center"><img src="docs/images/en/5_running.png" width="410" alt="Progress, elapsed and remaining time"><br><sub>Progress, elapsed and remaining time</sub></td>
<td align="center"><img src="docs/images/en/6_finished.png" width="410" alt="Result (dark theme)"><br><sub>Result (dark theme)</sub></td>
</tr>
<tr>
<td align="center"><img src="docs/images/en/2_start.png" width="410" alt="Drag and drop"><br><sub>Drag and drop</sub></td>
<td align="center"><img src="docs/images/en/1_language.png" width="410" alt="First start: choose the language"><br><sub>First start: choose the language</sub></td>
</tr>
</table>

## Features

* **Split by level** – level 1 splits at the top entries (e.g. chapters), level 2 also splits them into their sub-entries, and so on. A preview shows which entries start a new file.
* **Select entries** – tick one or more entries in the fully expanded outline. Each is exported together with its sub-entries, as one file per entry or all in one file.
* **Input** – drag and drop, single files, multiple selection or whole folders; every further selection adds to the list. PDFs can also be opened via the context menu of the file manager.
* **Output** – next to each source file or in a permanent default folder, optionally with one subfolder per PDF. Existing files are never overwritten – “ (2)” is appended instead.
* **Progress** – percentage, elapsed and estimated remaining time in the window, in the title bar and in the Windows taskbar; a notification appears when a run finishes in the background. The computer does not go to sleep during a run.
* **Options** – shared pages in both parts, original page numbers, attachments in every part, lossless size reduction.
* **11 languages** – English, German, Mandarin Chinese (simplified), Hindi, Spanish, French, Modern Standard Arabic, Bengali, Portuguese, Russian and Urdu. A language screen appears on first start; later the language can be changed under ⋮ → “Settings …”. Arabic and Urdu are shown right-to-left.
* **Light and dark theme**, by default the same as the system.

## Installation

**Windows**

| File | |
|---|---|
| `Simple-PDF-Outline-Splitter-Desktop-v4.0-Windows-x64-Setup.exe` | Installer for the current user, no administrator rights needed. Adds a start menu entry and, if you like, a desktop shortcut and “Split with Outline Splitter” in the context menu of PDF files. |
| `Simple-PDF-Outline-Splitter-Desktop-v4.0-Windows-x64-Portable.zip` | Unpack and start `OutlineSplitter.exe`. Settings and logs stay in the program folder. |

The files are not signed with a purchased certificate, so Windows SmartScreen may show a warning on first start: “More info” → “Run anyway”. You can compare the download with the checksum in `SHA256SUMS.txt`.

**Linux**

| File | |
|---|---|
| `Simple-PDF-Outline-Splitter-Desktop-v4.0-Linux-amd64.deb` | For Debian, Ubuntu, Linux Mint and others: `sudo apt install ./Simple-PDF-Outline-Splitter-Desktop-v4.0-Linux-amd64.deb` |
| `Simple-PDF-Outline-Splitter-Desktop-v4.0-Linux-x86_64.AppImage` | For all distributions (glibc 2.17 or newer): make it executable (`chmod +x`) and start it. |

## Usage

1. **Add PDFs** – drag them into the window or use “File”, “Several” or “Folder”.
2. **Choose what should happen** – “Split whole PDF” with an outline level, or “Select entries” and tick what you need.
3. **Optional:** set a default output folder and further options under “Output”.
4. Click **“Split now”**. Pages before the first outline entry are saved as “000 Front matter”. A click on a result opens the file.

| Shortcut | |
|---|---|
| Ctrl+O | Add files |
| Ctrl+Shift+O | Add a folder |
| Ctrl+Enter | Start splitting |
| Ctrl+L | Show the debug log |
| Ctrl+, | Settings |

## Good to know

* PDFs without an outline cannot be split. PDFs that need a password to open are not supported.
* If a PDF only restricts permissions, its parts are saved without encryption.
* The structure tree for screen readers (tags) and XFA form data describe the whole document and are left out of the parts; regular form fields are kept. Digital signatures lose their validity because every part is a new file.

## Data and privacy

The program contains no network functions, no telemetry and no update check. It stores only its settings and debug logs:

| | Settings | Logs |
|---|---|---|
| Windows | `%LOCALAPPDATA%\Outline Splitter` | `…\logs` |
| Windows, portable | `data` in the program folder | `data\logs` |
| Linux | `~/.config/outline-splitter` | `~/.local/state/outline-splitter/logs` |

The debug log is active for the first 24 hours after the first start, afterwards only during the first minute after each start (adjustable from 0 minutes to “always”). It contains file names, steps, timings, the operating system and errors, but no PDF content; the path of your user folder is replaced by `~`.

## Building from source

Requirements: Linux with JDK 17 or newer; for the packages also `curl`, `python3`, `unzip`, `nsis`, `gcc-mingw-w64-x86-64`, `squashfs-tools` and `dpkg-deb`. The Windows packages are built on Linux as well.

```bash
./gradlew dist-linux dist-windows          # program files in build/dist/
bash packaging/build_packages.sh           # all packages in build/packages/
bash packaging/build_packages.sh windows   # only one operating system
./gradlew test                             # tests
./gradlew screenshots                      # images in docs/images/
python3 tools/gen_strings.py               # regenerate the texts of all 11 languages
```

All texts live in `tools/strings/*.py`, one entry per text with all languages side by side. The test PDF is synthetic and can be regenerated with `tools/make_test_pdf.py`. If you have Java installed, `java -jar outline-splitter.jar` in `build/dist/<system>/app` starts the program directly.

```
gradle.properties                version number
src/main/kotlin/io/github/outlinesplitter/
  Outline.kt                     read the outline (all levels), page ranges, split plan
  PartWriter.kt                  write one part: keep its pages, clean up references
  PdfOutlineSplitter.kt          processing of one PDF (plan, file names, progress)
  SplitController.kt             state, mode, selection, run over all inputs
  SplitRunner.kt, Desktop.kt     background run, taskbar, notifications, themes
  SingleInstance.kt              hand files to the window that is already open
  Storage.kt, AppDirs.kt         inputs, output folder, folders of the program
  DebugLog.kt                    debug log and crash reports
  ui/                            window, dialogs, settings (Compose Multiplatform)
tools/                           texts and generator, test PDF generator
packaging/                       launcher, installer, desktop files, licenses, build script
```

## Third-party software

[Apache PDFBox](https://pdfbox.apache.org/), [Compose Multiplatform](https://github.com/JetBrains/compose-multiplatform), [FileKit](https://github.com/vinceglb/FileKit), [JNA](https://github.com/java-native-access/jna) and a reduced [Eclipse Temurin](https://adoptium.net/) Java runtime. The complete list with licenses is in [packaging/licenses](packaging/licenses/THIRD-PARTY.txt).

## License

[Apache License 2.0](LICENSE)
