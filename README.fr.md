<p align="center">
  <img src="docs/icon.png" width="112" alt="Icône de l’application Outline Splitter">
</p>

<h1 align="center">Simple PDF Outline Splitter Desktop</h1>

<p align="center">
  <b>Diviser des fichiers PDF selon leurs signets, sous Windows et Linux</b><br>
  par niveau ou par entrées choisies · liens et annotations conservés · 11 langues d’interface · hors ligne
</p>

<p align="center">
  <a href="LICENSE"><img alt="Licence : Apache-2.0" src="https://img.shields.io/badge/License-Apache--2.0-blue"></a>
  <img alt="Windows 10/11 x64" src="https://img.shields.io/badge/Windows-10%20%7C%2011%20x64-0078D4">
  <img alt="Linux x86-64" src="https://img.shields.io/badge/Linux-x86--64-FCC624">
  <a href="../../releases/latest"><img alt="Version 4.0" src="https://img.shields.io/badge/Version-4.0-success"></a>
  <img alt="Aucune connexion Internet requise" src="https://img.shields.io/badge/Internet-not%20required-lightgrey">
</p>

<p align="center">
  <a href="README.md">English</a> ·
  <b>Français</b> ·
  <a href="README.de.md">Deutsch</a> ·
  <a href="README.ru.md">Русский</a> ·
  <a href="README.zh.md">中文</a> ·
  <a href="README.hi.md">हिन्दी</a>
</p>

---

Outline Splitter découpe un PDF en plusieurs PDF en suivant ses signets, c’est-à-dire la table des matières qu’affiche un lecteur PDF. Vous obtenez un fichier par chapitre, par section, ou seulement pour les entrées que vous choisissez. Tout se passe sur votre ordinateur ; le programme ne se connecte jamais à Internet.

Sa particularité : **presque tout est conservé**. Annotations (y compris les données propres à d’autres applications), champs de formulaire, signets, liens, pièces jointes, calques, métadonnées, langue et numérotation des pages sont repris dans chaque partie. Les liens vers un autre chapitre mènent au fichier partiel correspondant, et les renvois vers des pages absentes d’un fichier sont supprimés : l’ensemble des parties est donc à peine plus volumineux que l’original.

C’est l’édition de bureau de l’application Android [Outline Splitter](https://github.com/MolNi1993/Simple-PDF-Outline-Splitter), avec le même moteur et les mêmes résultats.

**Téléchargement :** le programme d’installation, la version portable, l’AppImage et le paquet `.deb` se trouvent sur la [page des versions](../../releases/latest). Nécessite Windows 10 ou 11 (64 bits) ou une distribution Linux 64 bits (x86-64). Il n’est pas nécessaire d’installer Java.

<table align="center">
<tr>
<td align="center"><img src="docs/images/fr/3_whole.png" width="410" alt="Diviser tout le PDF par niveau, avec aperçu"><br><sub>Diviser tout le PDF par niveau, avec aperçu</sub></td>
<td align="center"><img src="docs/images/fr/4_select.png" width="410" alt="Choisir des entrées dans les signets"><br><sub>Choisir des entrées dans les signets</sub></td>
</tr>
<tr>
<td align="center"><img src="docs/images/fr/5_running.png" width="410" alt="Progression, temps écoulé et restant"><br><sub>Progression, temps écoulé et restant</sub></td>
<td align="center"><img src="docs/images/fr/6_finished.png" width="410" alt="Résultat (thème sombre)"><br><sub>Résultat (thème sombre)</sub></td>
</tr>
<tr>
<td align="center"><img src="docs/images/fr/2_start.png" width="410" alt="Glisser-déposer"><br><sub>Glisser-déposer</sub></td>
<td align="center"><img src="docs/images/fr/1_language.png" width="410" alt="Premier démarrage : choix de la langue"><br><sub>Premier démarrage : choix de la langue</sub></td>
</tr>
</table>

## Fonctions

* **Diviser par niveau** – le niveau 1 coupe aux entrées principales (p. ex. les chapitres), le niveau 2 aussi à leurs sous-entrées, etc. Un aperçu montre quelles entrées commencent un nouveau fichier.
* **Choisir des entrées** – cochez une ou plusieurs entrées dans la liste entièrement dépliée. Chacune est exportée avec ses sous-entrées, dans un fichier séparé ou toutes dans un seul.
* **Entrée** – glisser-déposer, fichiers isolés, sélection multiple ou dossiers entiers ; chaque nouvelle sélection complète la liste. Les PDF s’ouvrent aussi depuis le menu contextuel du gestionnaire de fichiers.
* **Sortie** – à côté de chaque fichier source ou dans un dossier par défaut permanent, avec un sous-dossier par PDF si vous le souhaitez. Les fichiers existants ne sont jamais écrasés : « (2) » est ajouté au nom.
* **Progression** – pourcentage, temps écoulé et temps restant estimé dans la fenêtre, la barre de titre et la barre des tâches de Windows ; une notification s’affiche lorsqu’un traitement se termine en arrière-plan. L’ordinateur ne se met pas en veille pendant le traitement.
* **Options** – pages partagées dans les deux parties, numéros de page d’origine, pièces jointes dans chaque partie, réduction de taille sans perte.
* **11 langues** – anglais, allemand, mandarin (chinois simplifié), hindi, espagnol, français, arabe standard moderne, bengali, portugais, russe et ourdou. Le choix de la langue s’affiche au premier démarrage ; vous pouvez ensuite la changer sous ⋮ → « Paramètres … ». L’arabe et l’ourdou s’affichent de droite à gauche.
* **Thèmes clair et sombre**, par défaut comme le système.

## Installation

**Windows**

| Fichier | |
|---|---|
| `Simple-PDF-Outline-Splitter-Desktop-v4.0-Windows-x64-Setup.exe` | Installation pour l’utilisateur actuel, sans droits d’administrateur. Ajoute une entrée au menu Démarrer et, au choix, un raccourci sur le bureau et « Diviser avec Outline Splitter » dans le menu contextuel des PDF. |
| `Simple-PDF-Outline-Splitter-Desktop-v4.0-Windows-x64-Portable.zip` | Décompressez, puis lancez `OutlineSplitter.exe`. Les paramètres et les journaux restent dans le dossier du programme. |

Les fichiers ne sont pas signés avec un certificat payant ; Windows SmartScreen peut donc afficher un avertissement au premier lancement : « Informations complémentaires » → « Exécuter quand même ». Vous pouvez comparer le téléchargement avec la somme de contrôle dans `SHA256SUMS.txt`.

**Linux**

| Fichier | |
|---|---|
| `Simple-PDF-Outline-Splitter-Desktop-v4.0-Linux-amd64.deb` | Pour Debian, Ubuntu, Linux Mint et d’autres : `sudo apt install ./Simple-PDF-Outline-Splitter-Desktop-v4.0-Linux-amd64.deb` |
| `Simple-PDF-Outline-Splitter-Desktop-v4.0-Linux-x86_64.AppImage` | Pour toutes les distributions (glibc 2.17 ou plus récente) : rendez le fichier exécutable (`chmod +x`) et lancez-le. |

## Utilisation

1. **Ajouter des PDF** – glissez-les dans la fenêtre ou utilisez « Fichier », « Plusieurs » ou « Dossier ».
2. **Choisir ce qu’il faut faire** – « Diviser tout le PDF » avec un niveau, ou « Choisir des entrées » et cochez ce qu’il vous faut.
3. **Si besoin :** définissez un dossier de sortie par défaut et d’autres options sous « Sortie ».
4. Cliquez sur **« Diviser maintenant »**. Les pages qui précèdent la première entrée sont enregistrées sous « 000 Pages liminaires ». Un clic sur un résultat ouvre le fichier.

| Raccourci | |
|---|---|
| Ctrl+O | Ajouter des fichiers |
| Ctrl+Maj+O | Ajouter un dossier |
| Ctrl+Entrée | Lancer la division |
| Ctrl+L | Afficher le journal de débogage |
| Ctrl+, | Paramètres |

## Bon à savoir

* Les PDF sans signets ne peuvent pas être divisés. Les PDF qui demandent un mot de passe à l’ouverture ne sont pas pris en charge.
* Si un PDF ne fait que restreindre des droits, ses parties sont enregistrées sans chiffrement.
* L’arbre de structure destiné aux lecteurs d’écran (balises) et les données de formulaire XFA décrivent le document entier et ne figurent pas dans les parties ; les champs de formulaire ordinaires sont conservés. Les signatures numériques perdent leur validité, car chaque partie est un nouveau fichier.

## Données et vie privée

Le programme ne contient ni fonction réseau, ni télémétrie, ni recherche de mises à jour. Il n’enregistre que ses paramètres et des journaux de débogage :

| | Paramètres | Journaux |
|---|---|---|
| Windows | `%LOCALAPPDATA%\Outline Splitter` | `…\logs` |
| Windows, version portable | `data` dans le dossier du programme | `data\logs` |
| Linux | `~/.config/outline-splitter` | `~/.local/state/outline-splitter/logs` |

Le journal de débogage est actif pendant les 24 heures qui suivent le premier démarrage, puis seulement pendant la première minute après chaque démarrage (réglable de 0 minute à « toujours »). Il contient les noms de fichiers, les étapes, les durées, le système d’exploitation et les erreurs, mais aucun contenu de PDF ; le chemin de votre dossier personnel est remplacé par `~`.

## Compiler soi-même

Prérequis : Linux avec JDK 17 ou plus récent ; pour les paquets, également `curl`, `python3`, `unzip`, `nsis`, `gcc-mingw-w64-x86-64`, `squashfs-tools` et `dpkg-deb`. Les paquets Windows sont eux aussi créés sous Linux.

```bash
./gradlew dist-linux dist-windows          # fichiers du programme dans build/dist/
bash packaging/build_packages.sh           # tous les paquets dans build/packages/
bash packaging/build_packages.sh windows   # un seul système
./gradlew test                             # tests
./gradlew screenshots                      # images dans docs/images/
python3 tools/gen_strings.py               # régénérer les textes des 11 langues
```

Tous les textes se trouvent dans `tools/strings/*.py`, avec toutes les langues côte à côte. Le PDF de test est fictif et peut être recréé avec `tools/make_test_pdf.py`. Si Java est installé, `java -jar outline-splitter.jar` dans `build/dist/<système>/app` lance directement le programme.

```
gradle.properties                numéro de version
src/main/kotlin/io/github/outlinesplitter/
  Outline.kt                     lire les signets (tous les niveaux), plages de pages, plan
  PartWriter.kt                  écrire une partie : garder ses pages, nettoyer les renvois
  PdfOutlineSplitter.kt          traitement d’un PDF (plan, noms de fichiers, progression)
  SplitController.kt             état, mode, sélection, traitement de toutes les entrées
  SplitRunner.kt, Desktop.kt     arrière-plan, barre des tâches, notifications, thème
  SingleInstance.kt              transmettre des fichiers à la fenêtre déjà ouverte
  Storage.kt, AppDirs.kt         entrées, dossier de sortie, dossiers du programme
  DebugLog.kt                    journal de débogage et rapports de plantage
  ui/                            fenêtre, dialogues, paramètres (Compose Multiplatform)
tools/                           textes et générateur, générateur du PDF de test
packaging/                       lanceur, installation, fichiers de bureau, licences, script
```

## Logiciels tiers

[Apache PDFBox](https://pdfbox.apache.org/), [Compose Multiplatform](https://github.com/JetBrains/compose-multiplatform), [FileKit](https://github.com/vinceglb/FileKit), [JNA](https://github.com/java-native-access/jna) et un environnement Java [Eclipse Temurin](https://adoptium.net/) réduit. La liste complète avec les licences se trouve dans [packaging/licenses](packaging/licenses/THIRD-PARTY.txt).

## Licence

[Apache License 2.0](LICENSE)
