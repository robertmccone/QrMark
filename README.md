# QrMark

A small, offline Android app for saving QR codes you care about.

Scan a code with the camera (or type text to generate one), give it a name, and it
lands in a list you can reorder. Each saved entry can show its QR image, reveal its
full contents, copy that text to the clipboard, or export a PNG anywhere on the device.

**Everything is local.** There is no backend, no account, and no network calls — the
app never sends your data anywhere.

Note: This project is mostly generated using Claude Code with little direct human programming.

---

## Features

- **Saved list** — scrollable, with a custom name per entry
- **Expandable QR** — tap the QR icon to reveal the code image inline
- **Expandable data** — contents are truncated to two lines; tap to see the whole thing
- **Copy** — puts the decoded text on the clipboard
- **Export** — writes a 1024×1024 PNG through the system file picker, so you choose
  the destination (Downloads, Drive, anywhere)
- **Delete** — with a confirmation dialog naming the entry
- **Reorder** — long-press the drag handle and slide an entry up or down
- **Scan** — CameraX preview with ML Kit barcode detection
- **Create from text** — generate a code from a typed URL or string
- **Validation** — names are required and must be unique; re-scanning a payload you
  already saved shows a warning naming the existing entry, but still lets you save it
- **Dark only** — a single deliberate dark theme, no light variant

## Screens

| Screen | Purpose |
| --- | --- |
| Home | The saved list, with per-entry actions and the add button |
| Scan | Live camera preview; navigates onward as soon as a code is detected |
| Create from text | Type a URL or string to turn into a QR code |
| Save | Preview, name field, duplicate warning, and Cancel / Save |

---

## Requirements

### To run the app
- Android 8.0 (API 26) or newer
- A camera, for scanning (the rest of the app works without one)

### To build it
| Tool | Version |
| --- | --- |
| JDK | 17 |
| Android SDK Platform | 35 |
| Build Tools | 35.0.0 |
| Gradle | 8.11.1 (via the bundled wrapper — no separate install) |

Android Studio is optional. Everything below works from the command line.

---

## Getting set up

Point the build at your Android SDK by creating `local.properties` in the project root:

```properties
sdk.dir=/absolute/path/to/Android/Sdk
```

This file is gitignored because the path differs per machine.

If you don't have the SDK yet, install the command-line tools, then:

```bash
sdkmanager "platform-tools" "platforms;android-35" "build-tools;35.0.0"
```

Set `JAVA_HOME` to a JDK 17 install and `ANDROID_HOME` to your SDK directory.

---

## Building

The Gradle wrapper (`./gradlew`) downloads the correct Gradle version itself, so these
commands work on a fresh clone.

### Debug build

```bash
./gradlew assembleDebug
```

Output: `app/build/outputs/apk/debug/app-debug.apk`

Install to a connected device or running emulator:

```bash
adb install -r app/build/outputs/apk/debug/app-debug.apk
```

### Release build

Release builds are minified with R8 and signed. See
[Signing](#signing) to set up the keystore first.

```bash
./gradlew assembleRelease
```

The build produces one APK per CPU architecture plus a universal fallback:

| File | Size | Use |
| --- | --- | --- |
| `app-arm64-v8a-release.apk` | ~8 MB | **Real phones** — anything from the last decade |
| `app-armeabi-v7a-release.apk` | ~7 MB | Older 32-bit devices |
| `app-x86_64-release.apk` | ~9 MB | Emulators |
| `app-universal-release.apk` | ~24 MB | Fallback if you're unsure |

All are written to `app/build/outputs/apk/release/`.

The splits exist because ML Kit ships a roughly 5 MB native scanning library **per
architecture**. A universal APK carries all four even though a device uses exactly one,
which is the difference between an 8 MB download and a 24 MB one.

---

## Signing

Release builds read credentials from `keystore.properties` in the project root. That
file and the keystore itself are gitignored, so you must create them once:

```bash
keytool -genkeypair -v \
  -keystore keystore/qrmark-release.jks \
  -alias qrmark \
  -keyalg RSA -keysize 4096 -validity 10950 \
  -dname "CN=QrMark, OU=Personal, O=QrMark, L=Unknown, ST=Unknown, C=US"
```

Then write `keystore.properties`:

```properties
storeFile=keystore/qrmark-release.jks
storePassword=<your password>
keyAlias=qrmark
keyPassword=<your password>
```

> **Back up both files.** The signing key is the app's permanent identity. Android
> refuses to upgrade an installed app with a differently-signed build, so losing the
> keystore means every future version requires uninstalling first — which wipes the
> user's saved codes.

If `keystore.properties` is absent, the release build still succeeds but produces an
unsigned APK. That keeps fresh clones and CI working without secrets.

---

## Installing on a phone

The app isn't on Play, so it's sideloaded.

The simplest route is to serve the APK over your local network:

```bash
cd app/build/outputs/apk/release
python3 -m http.server 8000
```

Then browse to `http://<your-computer-ip>:8000` on the phone and download
`app-arm64-v8a-release.apk`.

On first install Android will block it with *"this source isn't allowed to install
unknown apps."* Tap through to Settings, enable the permission for your browser, then
tap the file again. Play Protect may also warn about an unrecognized developer — expected
for a self-signed app.

Emailing the APK works too, though Gmail sometimes blocks `.apk` attachments outright.

---

## Testing

```bash
./gradlew connectedDebugAndroidTest
```

Requires a connected device or running emulator. The instrumented tests exercise the
real decode path — generating QR bitmaps with ZXing and decoding them through the same
ML Kit scanner the camera analyzer uses, covering URL, WiFi-config and Unicode payloads.

Results land in `app/build/outputs/androidTest-results/`.

---

## Project layout

```
app/src/main/java/com/qrmark/app/
├── MainActivity.kt          Navigation host and the add bottom sheet
├── QrMarkApp.kt             Application class; owns the repository
├── data/
│   ├── QrEntry.kt           Room entity (name, data, format, position)
│   ├── QrDao.kt             Queries, plus transactional reorder and delete
│   ├── QrDatabase.kt        Room database singleton
│   └── QrRepository.kt      Data access and name suggestion
├── ui/
│   ├── QrViewModel.kt       Exposes entries as a StateFlow
│   ├── home/HomeScreen.kt   List, expansion, actions, drag reorder
│   ├── scan/ScanScreen.kt   CameraX preview and ML Kit analysis
│   ├── save/SaveScreen.kt   Confirmation, naming, validation
│   ├── save/ManualEntryScreen.kt
│   └── theme/Theme.kt       Dark-only Material 3 palette
└── util/QrGenerator.kt      ZXing bitmap generation
```

### Notable decisions

**QR images are regenerated, never stored.** Only the decoded text is persisted, and the
image is re-encoded on demand. The database stays tiny and exports are crisp at any
resolution.

**QR codes render black-on-white even in the dark theme.** Inverted or low-contrast codes
are unreliable for other scanners, and these images are meant to be scanned off the
screen or shared as files.

**Positions stay dense.** Reordering rewrites every affected row in a single transaction,
and deleting compacts the remaining positions, so ordering can't drift.

**R8 rules are explicit.** ML Kit, ZXing, Room and CameraX all resolve classes
reflectively; `app/proguard-rules.pro` keeps them so minified builds don't fail only at
runtime.

---

## Tech stack

Kotlin 2.0.21 · Jetpack Compose (BOM 2024.12.01) · Material 3 · Room 2.6.1 ·
CameraX 1.4.1 · ML Kit Barcode Scanning 17.3.0 · ZXing Core 3.5.3 ·
Navigation Compose 2.8.5 · AGP 8.7.3

## Permissions

| Permission | Why |
| --- | --- |
| `CAMERA` | Scanning QR codes. Requested at runtime; the rest of the app works if you decline. |

`INTERNET` and `ACCESS_NETWORK_STATE` appear in the merged manifest because ML Kit's
library declares them. QrMark itself makes no network requests — the barcode model is
bundled in the APK and runs on-device.

## Known Issues and Possible Features to Add

- The behavior during reordering is a little wonky, once the item has been dragged above or below another one, 
the item becomes offset by about the height of an item from your finger location (but it keeps moving). This is 
far worse when you expand the QR Code image in any of the items and then try to move them around, it becomes 
awkward but still kinda works.
- When you expand more than one QR Code image, they all stay expanded and showing, which may or may not be 
expected behavior. Having multiple QR Codes open at once could make someone else attempting to scan one of them 
challenging. Might change this behavior for that reason.
- The camera screen when it opens to scan a QR Code is just a full screen camera view, no target lines or anything 
for the QR Code. It works just fine and grabs a code when it sees it, but people may be more familiar with seeing 
target lines like in the official Google QR Code reader, so while not necessary it could through people off and 
if there are multiple QR Codes close together there isn't a good way to isolate the "correct" one just from the 
camera view, you'd have to cover unwanted ones in the physical space.
- When "downloading" (saving a QR Code as image locally to a folder), the QR Code is saved as a PNG, and you can 
specify the name of the file, but as an image it is just a QR Code without any identifiable information, consider 
adding the custom name and/or part of the data in the code to the bottom of the image. This would mean it wouldn't 
be a square image anymore, but the immediate identification for many images might be needed.
- Currently when a QR Code is saved or created, just the data is saved. There are no options for what levels 
of redundancy to choose from for the QR Code or any other options. Most users don't know enough about QR Codes 
for that to matter and would just be confused, but for power users, options to control and save those 
attributes might be desired.
- A good addition would be the ability to search (filter) via a text box at the top as saved codes get large.
- Might be a good idea to allow editing, at least of the custom name, maybe also the text/actual QR Code (but 
maybe not of the code/text?), as the reason might change (i.e. might be a onion address that you change the 
server to something else). Other options could be to duplicate a code or something like that, especially if 
we add different redundancy levels or ability to customize style of code.
