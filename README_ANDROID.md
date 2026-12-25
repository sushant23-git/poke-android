# POKEKILLER — Android APK Build

This is a **standalone copy** of the **POKEKILLER** project packaged into a native, offline-playable Android APK (`pokekiller.apk`) using a hardware-accelerated immersive landscape `WebView` + embedded loopback HTTP server (`127.0.0.1`) so **WebGPU**, ES modules, and all local `.glb` 3D Pokémon models & JaegerDark textures work directly inside the app.

## Install on Your Android Phone
1. Copy **`pokekiller.apk`** to your Android phone (via USB cable, Google Drive, Telegram, WhatsApp, etc.).
2. Tap **`pokekiller.apk`** on your phone.
3. If prompted, allow **Install unknown apps** for your file manager/browser.
4. Launch **POKEKILLER** from your home screen!

### Or install via USB (`adb`)
```powershell
adb install -r pokekiller.apk
```

## Features Inside the APK
- **100% Offline:** All HTML, CSS, JS, `.glb` models (Charizard, Lucario, Blastoise, Venusaur + shinies), and JaegerDark City textures are bundled right inside `assets/www/`.
- **True Fullscreen Landscape:** Locked `sensorLandscape` with hidden status & navigation bars and display-cutout edge-to-edge rendering.
- **Dual-Disc Gamepad Controls:** Automatically forces the symmetrical mobile layout (left joystick disc, right `JUMP / RLD / DASH / FIRE` diamond, top-center `✕` pause, bottom `ORB / ADS / NOVA` pills, tappable `ORB / VOLT / CRYO / PYRO` weapon bar).
- **WebGPU Requirements:** Requires an Android phone with **Android System WebView 121+** (Chrome/WebView updated via Play Store) and a GPU supporting WebGPU (Vulkan).

## Rebuild the APK After Editing `www/`
Run in PowerShell inside this folder:
```powershell
powershell -ExecutionPolicy Bypass -File .\build_apk.ps1
```
