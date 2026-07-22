# Life360 Debug Unlocker

LSPosed module that unlocks the hidden **Debug Options** menu in Life360
(v26.26.0). Also includes a complete reverse-engineered API reference and
catalog of all 60+ hidden debug screens.

## Quick Start

1. Download `life360-debug-unlocker.apk` from
   [Releases](https://github.com/.../releases)
2. Install: `adb install life360-debug-unlocker.apk`
3. Open **LSPosed Manager** → Modules → enable **Life360 Debug Unlocker**
4. Scope it to `com.life360.android.safetymapd`
5. Force stop Life360 and reopen
6. Go to **Settings** → scroll down → **Debug Options**

## What You Get

Once enabled, the Settings menu gains a **Debug Options** entry with 11
categories and 60+ individual debug screens:

| Category | What It Does |
|---|---|
| **Platform Environment** | Switch between Prod / Dev / Staging / MockServer servers |
| **Unique Identifiers** | View User ID, Circle ID, Device ID, Access Token, FCM Token |
| **Developer Tools** | Mock collision, mock drives, location debugger, drive blade, tile debug, structured logs, sensor recording, and 30+ more screens |
| **Launch Control** | Toggle individual feature flags at runtime |
| **Exposure Tracker** | View/export Statsig flag evaluation history |
| **Deep Link Tester** | Fire any `life360://` deep link |
| **Braze Events** | Fire test marketing event payloads |
| **Event Viewer** | Internal event stream viewer |
| **User Defaults** | Live-edit every user preference |
| **App Locale** | Override locale, language, country |
| **Design Kit** | UI component playground |

## How It Works

Life360 has **two independent gates** controlling debug access:

| Gate | Location | What It Controls |
|---|---|---|
| **Visibility** | `wr1.x.b()` | Whether "Debug Options" appears in Settings |
| **Behavior** | `UserDefaultPreferenceImpl` SharedPreferences | Whether per-feature overrides are editable |

This module hooks both: it replaces `wr1.x.b()` to always return `true` (making
the menu visible), and sets the SharedPreferences flag on app startup (making
all debug controls interactive).

Full analysis in [`LIFE360_LSPOSED_MODULE.md`](LIFE360_LSPOSED_MODULE.md).

## Build From Source

```bash
git clone https://github.com/.../life360-debug-unlocker.git
cd life360-debug-unlocker

# You need the Android SDK and Xposed API stubs.
# Option 1: Open in Android Studio and build
# Option 2: Command line

# Generate a debug keystore
keytool -genkey -v -keystore debug.keystore -alias debug \
  -keyalg RSA -keysize 2048 -validity 10000 \
  -storepass android -keypass android \
  -dname "CN=Debug, OU=Dev, O=Dev, L=SF, ST=CA, C=US"

# Build (requires Android SDK with build-tools and platform 34)
export ANDROID_HOME=/path/to/sdk
./gradlew assembleRelease

# Sign
$ANDROID_HOME/build-tools/34.0.0/apksigner sign \
  --ks debug.keystore --ks-pass pass:android \
  --out life360-debug-unlocker.apk \
  app/build/outputs/apk/release/app-release-unsigned.apk
```

## Documentation

| File | Content |
|---|---|
| [`LIFE360_API_DOCUMENTATION.md`](LIFE360_API_DOCUMENTATION.md) | Complete REST API reference — all 100+ endpoints across v1–v6, authentication flows, gRPC services, and a Home Assistant integration guide |
| [`LIFE360_HIDDEN_SETTINGS.md`](LIFE360_HIDDEN_SETTINGS.md) | Full catalog of all 60+ debug screens with descriptions of each |
| [`LIFE360_LSPOSED_MODULE.md`](LIFE360_LSPOSED_MODULE.md) | Deep dive into how the module works, the two-gate system, obfuscation mappings, and troubleshooting |
| [`LIFE360_ROOT_DEBUG_ENABLE.md`](LIFE360_ROOT_DEBUG_ENABLE.md) | The SharedPreferences-only approach (kept for reference — does not work on its own) |

## Requirements

- **Life360 v26.26.0** (`com.life360.android.safetymapd`)
- **LSPosed** (Magisk / KernelSU / APatch)
- **Android 8+** (API 26+)
- **Root**

## Warnings

- **Platform Environment switching** requires matching credentials. Production
  accounts won't work on dev/staging servers. Sign out before switching.
- **Mock Collision** sends real emergency dispatch events to the cloud. The UI
  shows a warning dialog — take it seriously.
- **Tile device debug actions** affect your actual connected devices.
- **Force App Crash** and **Unauthorize Access Token** do exactly what they say.

## License

This project is reverse-engineering research. Use at your own risk. Not
affiliated with or endorsed by Life360, Inc.
