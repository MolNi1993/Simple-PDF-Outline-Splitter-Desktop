<p align="center">
  <img src="docs/icon.png" width="112" alt="Outline Splitter 应用图标">
</p>

<h1 align="center">Simple PDF Outline Splitter Desktop</h1>

<p align="center">
  <b>在 Windows 和 Linux 上按书签（大纲）拆分 PDF 文件</b><br>
  按层级或所选条目拆分 · 保留链接和注释 · 11 种界面语言 · 离线
</p>

<p align="center">
  <a href="LICENSE"><img alt="许可证：Apache-2.0" src="https://img.shields.io/badge/License-Apache--2.0-blue"></a>
  <img alt="Windows 10/11 x64" src="https://img.shields.io/badge/Windows-10%20%7C%2011%20x64-0078D4">
  <img alt="Linux x86-64" src="https://img.shields.io/badge/Linux-x86--64-FCC624">
  <a href="../../releases/latest"><img alt="版本 4.0" src="https://img.shields.io/badge/Version-4.0-success"></a>
  <img alt="无需联网" src="https://img.shields.io/badge/Internet-not%20required-lightgrey">
</p>

<p align="center">
  <a href="README.md">English</a> ·
  <a href="README.fr.md">Français</a> ·
  <a href="README.de.md">Deutsch</a> ·
  <a href="README.ru.md">Русский</a> ·
  <b>中文</b> ·
  <a href="README.hi.md">हिन्दी</a>
</p>

---

Outline Splitter 按书签把一个 PDF 拆分成多个 PDF，也就是按照 PDF 阅读器中显示为目录的那些书签。您可以得到每章一个文件、每节一个文件，或者只导出您选中的条目。所有处理都在您自己的电脑上进行，程序从不连接互联网。

它的特点是**几乎所有内容都会保留**。注释（包括其他应用写入的自定义数据）、表单域、书签本身、链接、附件、图层、元数据、语言和页码标签都会带入每个部分。指向其他章节的链接会改为指向相应的部分文件，指向文件中不存在的页面的引用会被移除，因此所有部分加起来几乎不比原文件大。

这是 Android 应用 [Outline Splitter](https://github.com/MolNi1993/Simple-PDF-Outline-Splitter) 的桌面版，使用相同的引擎，结果也相同。

**下载：**安装程序、便携版、AppImage 和 `.deb` 包都在[发布页面](../../releases/latest)。需要 Windows 10 或 11（64 位），或 64 位 Linux 发行版（x86-64）。无需安装 Java。

<table align="center">
<tr>
<td align="center"><img src="docs/images/zh/3_whole.png" width="410" alt="按层级拆分整个 PDF，带预览"><br><sub>按层级拆分整个 PDF，带预览</sub></td>
<td align="center"><img src="docs/images/zh/4_select.png" width="410" alt="从书签中选择条目"><br><sub>从书签中选择条目</sub></td>
</tr>
<tr>
<td align="center"><img src="docs/images/zh/5_running.png" width="410" alt="进度、已用时间和剩余时间"><br><sub>进度、已用时间和剩余时间</sub></td>
<td align="center"><img src="docs/images/zh/6_finished.png" width="410" alt="结果（深色主题）"><br><sub>结果（深色主题）</sub></td>
</tr>
<tr>
<td align="center"><img src="docs/images/zh/2_start.png" width="410" alt="拖放文件"><br><sub>拖放文件</sub></td>
<td align="center"><img src="docs/images/zh/1_language.png" width="410" alt="首次启动：选择语言"><br><sub>首次启动：选择语言</sub></td>
</tr>
</table>

## 功能

* **按层级拆分** – 第 1 层在顶层条目（如章）处拆分，第 2 层还会在其子条目处拆分，依此类推。预览会显示哪些条目将开始一个新文件。
* **选择条目** – 在完全展开的书签中勾选一个或多个条目。每个条目连同其子条目一起导出，可各自成为一个文件，也可全部合并为一个文件。
* **输入** – 拖放、单个文件、多选或整个文件夹；每次选择都会追加到列表中。也可以通过文件管理器的右键菜单打开 PDF。
* **输出** – 保存在源文件旁边或固定的默认文件夹中，可为每个 PDF 建立子文件夹。已有文件绝不会被覆盖，而是在文件名后加上“ (2)”。
* **进度** – 在窗口、标题栏和 Windows 任务栏中显示百分比、已用时间和预计剩余时间；在后台完成时会显示通知。处理期间电脑不会进入睡眠状态。
* **选项** – 共用页面放入两个部分、保留原页码、附件放入每个部分、无损压缩。
* **11 种语言** – 英语、德语、中文（简体）、印地语、西班牙语、法语、现代标准阿拉伯语、孟加拉语、葡萄牙语、俄语和乌尔都语。首次启动时会显示语言选择，之后可在 ⋮ →“设置…”中更改。阿拉伯语和乌尔都语从右向左显示。
* **浅色和深色主题**，默认跟随系统。

## 安装

**Windows**

| 文件 | |
|---|---|
| `Simple-PDF-Outline-Splitter-Desktop-v4.0-Windows-x64-Setup.exe` | 为当前用户安装，无需管理员权限。会添加开始菜单项，并可选择添加桌面快捷方式以及 PDF 文件右键菜单中的“用 Outline Splitter 拆分”。 |
| `Simple-PDF-Outline-Splitter-Desktop-v4.0-Windows-x64-Portable.zip` | 解压后运行 `OutlineSplitter.exe`。设置和日志保存在程序文件夹中。 |

这些文件没有使用付费证书签名，因此首次启动时 Windows SmartScreen 可能会显示警告：点击“更多信息”→“仍要运行”。您可以用 `SHA256SUMS.txt` 中的校验和核对下载的文件。

**Linux**

| 文件 | |
|---|---|
| `Simple-PDF-Outline-Splitter-Desktop-v4.0-Linux-amd64.deb` | 适用于 Debian、Ubuntu、Linux Mint 等：`sudo apt install ./Simple-PDF-Outline-Splitter-Desktop-v4.0-Linux-amd64.deb` |
| `Simple-PDF-Outline-Splitter-Desktop-v4.0-Linux-x86_64.AppImage` | 适用于所有发行版（glibc 2.17 或更新版本）：设为可执行（`chmod +x`）后启动。 |

## 使用方法

1. **添加 PDF** – 拖入窗口，或使用“文件”“多个”或“文件夹”。
2. **选择操作** – “拆分整个 PDF”并指定层级，或“选择条目”并勾选所需内容。
3. **可选：**在“输出”中设置默认输出文件夹和其他选项。
4. 点击**“立即拆分”**。第一个书签之前的页面会保存为“000 前置内容”。点击结果即可打开文件。

| 快捷键 | |
|---|---|
| Ctrl+O | 添加文件 |
| Ctrl+Shift+O | 添加文件夹 |
| Ctrl+Enter | 开始拆分 |
| Ctrl+L | 查看调试日志 |
| Ctrl+, | 设置 |

## 须知

* 没有书签的 PDF 无法拆分。不支持需要密码才能打开的 PDF。
* 如果 PDF 仅限制了权限，其各部分将以未加密的形式保存。
* 供屏幕阅读器使用的结构树（标签）和 XFA 表单数据描述的是整个文档，因此不会包含在各部分中；普通表单域会保留。数字签名会失效，因为每个部分都是新文件。

## 数据与隐私

程序不含任何网络功能、遥测或更新检查，只保存设置和调试日志：

| | 设置 | 日志 |
|---|---|---|
| Windows | `%LOCALAPPDATA%\Outline Splitter` | `…\logs` |
| Windows 便携版 | 程序文件夹中的 `data` | `data\logs` |
| Linux | `~/.config/outline-splitter` | `~/.local/state/outline-splitter/logs` |

调试日志在首次启动后的 24 小时内记录，之后只在每次启动后的第一分钟内记录（可设为 0 分钟到“始终”）。日志包含文件名、步骤、时间、操作系统和错误，但不包含 PDF 内容；用户文件夹的路径会替换为 `~`。

## 从源代码构建

需要安装了 JDK 17 或更新版本的 Linux；构建安装包还需要 `curl`、`python3`、`unzip`、`nsis`、`gcc-mingw-w64-x86-64`、`squashfs-tools` 和 `dpkg-deb`。Windows 安装包同样在 Linux 上构建。

```bash
./gradlew dist-linux dist-windows          # 程序文件位于 build/dist/
bash packaging/build_packages.sh           # 所有安装包位于 build/packages/
bash packaging/build_packages.sh windows   # 只构建一个系统
./gradlew test                             # 测试
./gradlew screenshots                      # 图片位于 docs/images/
python3 tools/gen_strings.py               # 重新生成 11 种语言的文本
```

所有文本都在 `tools/strings/*.py` 中，每个条目并列包含所有语言。测试用 PDF 是虚构的，可用 `tools/make_test_pdf.py` 重新生成。如果已安装 Java，在 `build/dist/<系统>/app` 中运行 `java -jar outline-splitter.jar` 即可直接启动程序。

```
gradle.properties                版本号
src/main/kotlin/io/github/outlinesplitter/
  Outline.kt                     读取书签（所有层级）、页面范围、拆分方案
  PartWriter.kt                  写入一个部分：保留其页面，清理引用
  PdfOutlineSplitter.kt          处理一个 PDF（方案、文件名、进度）
  SplitController.kt             状态、模式、选择、处理所有输入
  SplitRunner.kt, Desktop.kt     后台运行、任务栏、通知、主题
  SingleInstance.kt              把文件交给已打开的窗口
  Storage.kt, AppDirs.kt         输入、输出文件夹、程序文件夹
  DebugLog.kt                    调试日志和崩溃报告
  ui/                            窗口、对话框、设置（Compose Multiplatform）
tools/                           文本及生成器、测试 PDF 生成器
packaging/                       启动器、安装程序、桌面文件、许可证、构建脚本
```

## 第三方软件

[Apache PDFBox](https://pdfbox.apache.org/)、[Compose Multiplatform](https://github.com/JetBrains/compose-multiplatform)、[FileKit](https://github.com/vinceglb/FileKit)、[JNA](https://github.com/java-native-access/jna) 以及精简的 [Eclipse Temurin](https://adoptium.net/) Java 运行时。完整列表及许可证见 [packaging/licenses](packaging/licenses/THIRD-PARTY.txt)。

## 许可证

[Apache License 2.0](LICENSE)
