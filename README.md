<div align="center">

<img src="docs/screenshots/app_icon.png" width="96" alt="POKEKILLER Icon" />

# POKEKILLER — Android APK

**A gritty, offline-playable, first-person WebGPU arena shooter packaged as a native Android APK.**  
Hunt or trap full-color 3D **Charizard**, **Lucario**, **Blastoise**, and **Venusaur** across two selectable maps with custom dual-disc touch gamepad controls.

[![Download APK](https://img.shields.io/badge/DOWNLOAD-pokekiller.apk%20(18.2%20MB)-ff1f3d?style=for-the-badge&logo=android&logoColor=white)](./pokekiller.apk)
[![Web Version](https://img.shields.io/badge/PLAY%20WEB-pokekiller.vercel.app-ff6a00?style=for-the-badge&logo=vercel&logoColor=white)](https://pokekiller.vercel.app)

![Android](https://img.shields.io/badge/Android-8.0%2B%20(API%2026–35)-3DDC84?style=flat-square&logo=android&logoColor=white)
![Engine](https://img.shields.io/badge/Engine-Custom%20WebGPU%20%2B%20WGSL-ffe033?style=flat-square)
![Offline](https://img.shields.io/badge/Mode-100%25%20Offline%20Bundled-ff1f3d?style=flat-square)
![Package](https://img.shields.io/badge/Package-com.pokekiller.app-222?style=flat-square)

</div>

---

## Screenshots

### Killzone Alpha — Original 5-Biome Arena
*Crimson-ember dusk containment compound with glowing archways, waterfall forest, crystal cavern, ruined arena, and magma/ice sanctum.*
![Killzone Alpha Gameplay](docs/screenshots/killzone_alpha.png)

### JaegerDark City — Urban Wreckage Boulevard
*Wide photo-textured asphalt boulevard, crashed military cargo plane, red-and-white Czech hedgehog barricades, brick/slate apartment towers, iron streetlamps, and full-color Venusaur & Blastoise.*
![JaegerDark City Gameplay](docs/screenshots/jaegerdark_city.png)

| Map Picker Reference (JaegerDark `.c4d` Preview) | Mobile Gamepad Layout Style |
| :---: | :---: |
| <img src="docs/screenshots/jaegerdark_reference.jpg" width="380" alt="JaegerDark Reference" /> | <img src="docs/screenshots/gamepad_layout_ref.png" width="380" alt="Gamepad Layout Reference" /> |

*(Note: Screenshots above were captured in desktop WebGPU rendering; on Android, the APK automatically enables the symmetrical dual-disc mobile gamepad overlay.)*

---

## Download & Install on Android

### Option 1: Direct APK Install
1. Download **[`pokekiller.apk`](./pokekiller.apk)** (`18.2 MB`, signed `v1.0.0`) onto your Android phone.
2. Tap the downloaded APK file.
3. If prompted, enable **Install unknown apps** for your browser or file manager.
4. Launch **POKEKILLER** — runs **fullscreen in landscape** and **100% offline**!

### Option 2: Install via USB (`adb`)
```bash
adb install -r pokekiller.apk
```

### APK Details
| Field | Value |
| --- | --- |
| **Package ID** | `com.pokekiller.app` |
| **Version** | `1.0.0` (`versionCode 1`) |
| **Size** | `18.2 MB` (includes all 8 `.glb` 3D models & JaegerDark textures) |
| **Min / Target SDK** | Android 8.0 (`API 26`) / Android 15 (`API 35`) |
| **Orientation** | Locked `sensorLandscape` + `IMMERSIVE_STICKY` cutout fullscreen |
| **Signature** | Self-signed release-test APK (`apksigner` verified) |

### Requirements
- Android **8.0+** phone with touchscreen.
- **Android System WebView 121+** (keep updated via Google Play Store).
- **WebGPU-capable mobile GPU** (Vulkan support).

---

## Dual-Disc Mobile Controls

The APK automatically activates the **symmetrical dual-disc touch gamepad** (`body.is-mobile`) with multi-touch support so you can move, aim, and shoot simultaneously:

| Control | Position | Action |
| --- | --- | --- |
| **Virtual Joystick** | Left concentric disc | Move (`WASD` analog; push past 82% forward to auto-sprint) |
| **Touch Look Area** | Open screen drag | Smooth camera aiming (yaw & pitch) |
| **`JUMP`** | Right disc — Top | Jump |
| **`RLD`** | Right disc — Left | Reload active weapon *(also tap the ammo readout!)* |
| **`DASH`** | Right disc — Right | Tactical dash / slide |
| **`FIRE`** | Right disc — Bottom | Fire / hold auto-fire / launch Trap Orb |
| **`ORB`** | Bottom-center pill | Quick-throw selected Trap Orb |
| **`ADS`** | Bottom-center pill | Toggle Aim Down Sights zoom |
| **`NOVA`** | Bottom-center pill | Trigger **Nova Blast** ultimate at 100% |
| **`USE`** | Pops up near crates | Resupply ammo, armor, HP & orbs |
| **`ORB` / `VOLT` / `CRYO` / `PYRO`** | Bottom-center strip | Switch weapons directly |
| **`STD` / `GRT` / `ULT` / `MST`** | Top-right ammo box | Switch Trap Orb tier |
| **`✕`** | Top center | Pause / open menu |

---

## Playable Targets & Weapons

### 3D Pokémon Roster (`assets/models/`, offline uncompressed `.glb`)
| Pokémon | Pokédex | Type | Weak To | Variant |
| --- | --- | --- | --- | --- |
| **Charizard** | `#006` | Fire / Flying | Electric · Water · Rock | Regular + Shiny |
| **Lucario** | `#448` | Fighting / Steel | Fire · Fighting · Ground | Regular + Shiny |
| **Blastoise** | `#009` | Water | Electric · Grass | Regular + Shiny |
| **Venusaur** | `#003` | Grass / Poison | Fire · Ice · Flying | Regular + Shiny |

*(3D model sources from [Pokemon-3D-api/assets](https://github.com/Pokemon-3D-api/assets), offline-decompressed with embedded WebP textures — zero runtime Draco decoder or CDN needed.)*

### Arsenal
1. **MK-IX Trap Cannon (`ORB`)** — Launches Poké / Great / Ultra / Master orbs with soft lock-on assist and 3-shake capture physics.
2. **Arc-Volt Disruptor (`VOLT`)** — Rapid electric hitscan beam with chain lightning.
3. **Cryo-Hydro Lance (`CRYO`)** — Pressurized ice/water bolts that slow and chill targets.
4. **Pyro-Flare Cannon (`PYRO`)** — Heavy explosive plasma shells with area burn damage.

---

## Architecture (Zero-Gradle Native Build)

```text
poke-android/
├── pokekiller.apk                      # Pre-built signed installable APK (18.2 MB)
├── build_apk.ps1                       # One-command Windows SDK build script
├── android/
│   ├── AndroidManifest.xml             # Fullscreen landscape, HW accel, minSdk 26 / targetSdk 35
│   ├── res/                            # Launcher icons (hdpi/xhdpi/xxhdpi), theme & network config
│   └── src/com/pokekiller/app/
│       ├── LocalAssetServer.java       # Embedded 127.0.0.1 loopback HTTP server (WebGPU secure context!)
│       └── MainActivity.java           # Immersive sticky hardware-accelerated WebView host
├── www/                                # Complete offline copy of the POKEKILLER WebGPU game
│   ├── index.html
│   ├── css/style.css
│   ├── src/                            # Custom WGSL PBR engine, GLB loader, AI, weapons, touch UI, audio
│   └── assets/                         # 8 Pokémon .glb models + JaegerDark city textures
└── docs/screenshots/                   # README screenshots & icon
```

### Why `LocalAssetServer.java`?
WebGPU (`navigator.gpu`), ES `<script type="module">`, and `fetch('./assets/models/*.glb')` require a secure origin. Serving the bundled `assets/www/` folder over `http://127.0.0.1:<port>/` inside the app satisfies W3C secure-context rules **100% offline** with zero SSL warnings and proper `model/gltf-binary` MIME types.

---

## Build From Source (Windows)

No Gradle or Android Studio sync needed — `build_apk.ps1` compiles straight with Android SDK Build-Tools + JDK:

- **Prerequisites:**
  - Android SDK `platforms\android-35` and `build-tools\35.0.0` at `%LOCALAPPDATA%\Android\Sdk`
  - JDK 23 (or adjust `$jdk` in `build_apk.ps1`)
- **Run:**
  ```powershell
  powershell -ExecutionPolicy Bypass -File .\build_apk.ps1
  ```
- Pipeline: `aapt2 compile` → `aapt2 link` → `javac --release 11` → `d8` → ZIP package (`www/` assets stored uncompressed for `.glb`/images) → `zipalign` → `apksigner` (auto-generates local `pokekiller_debug.keystore`, ignored by git).

---

## Related Links
- **Web App Repo:** [sushant23-git/pokekiller](https://github.com/sushant23-git/pokekiller)
- **Live Web Deployment:** [pokekiller.vercel.app](https://pokekiller.vercel.app)
- **3D Model Source:** [Pokemon-3D-api/assets](https://github.com/Pokemon-3D-api/assets)
