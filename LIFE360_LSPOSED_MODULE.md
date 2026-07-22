# Life360 Debug Unlocker — LSPosed Module

> Full documentation of the LSPosed module that unlocks the hidden "Debug Options"
> menu in Life360 v26.26.0. Covers the reverse-engineering analysis, the visibility
> gate mechanism, the SharedPreferences flag, the complete list of debug screens
> you unlock, and build/install instructions.

---

## 1. Why the SharedPreferences Flag Alone Didn't Work

Two independent mechanisms control debug access:

| Gate | Location | What It Controls |
|---|---|---|
| **Visibility Gate** | `wr1.x.b()` | Whether "Debug Options" appears in Settings at all |
| **Behavior Gate** | `UserDefaultPreferenceImpl` SharedPreferences | Whether per-feature overrides are editable within debug screens |

The visibility gate in `wr1.x.b()`:

```java
// Decompiled from wr1/x.java, method b()
public final Serializable b() {
    if (!eq0.d.f51758a          // BuildConfig.DEBUG  → false in release
        || eq0.d.f51760c        // dev-only flag      → false in release
        || version.contains(".21"))  // internal marker → false
    {
        return Boolean.TRUE;    // ← only reached in debug builds
    }
    return Boolean.FALSE;       // ← always reached in production
}
```

| Field | Type | Release Value | Meaning |
|---|---|---|---|
| `eq0.d.f51758a` | `static boolean` | `false` | `BuildConfig.DEBUG` — always `false` in signed APKs |
| `eq0.d.f51760c` | `static boolean` | `false` | Dev-only feature flag, never set in production |
| `eq0.d.f51759b` | `static String` | `"26.26.0"` | Version name — no `.21` or `.42` substring |

The SharedPreferences flag you set controls the **behavior gate** only. Without
the visibility gate unlocked, the "Debug Options" menu item never appears in
Settings, so you never reach any debug screen.

### How isDebugOptionsVisible Flows Through the App

```
wr1.x.b()
    │
    ▼
si1/b0.y()  ──  SettingsHomeInteractor builds the screen model
    │  Boolean bool = (Boolean) serializableB;
    │  new h0(..., bool, ...)
    ▼
si1/h0     ──  StaticSettingsData
    │  Boolean isDebugOptionsVisible = this.f122555i
    ▼
si1/f0     ──  SettingsHomeView renders the menu
    │  if (isDebugOptionsVisible) show "Debug Options" item
    ▼
User taps "Debug Options" → si1/b0.z(case 19) → zb1.i.a()
    │
    ▼
debug_v2_settings_graph → DebugSettingsFragment (11 categories)
    │
    ▼
Developer Tools → openDevToolsDebugger → DeveloperToolsFragment (30+ screens)
```

---

## 2. What the LSPosed Module Does

### Hook 1: Force `wr1.x.b()` → `Boolean.TRUE`

```java
XposedHelpers.findAndHookMethod(
    "wr1.x", lpparam.classLoader, "b",
    new XC_MethodReplacement() {
        @Override
        protected Object replaceHookedMethod(MethodHookParam param) {
            return Boolean.TRUE;
        }
    }
);
```

This makes the "Debug Options" item visible in Settings. The hook runs before
the Settings screen model is built, so `isDebugOptionsVisible` is always `true`.

### Hook 2: Set `UserDefaultPreferenceImpl` SharedPreferences

```java
// Hooks Application.onCreate() → sets the flag before any UI loads
SharedPreferences prefs = app.getSharedPreferences(
    "UserDefaultPreferenceImpl", Context.MODE_PRIVATE
);
prefs.edit().putBoolean("UserDefaultPreferenceImpl", true).apply();
```

This ensures per-feature overrides within debug screens are editable. Without
it, debug items display as "Disabled" and cannot be changed. The hook fires once
on app cold start, before any Activity or Fragment loads.

---

## 3. Complete File Listing

```
lsposed_module/
├── build.gradle                          # Root build file
├── settings.gradle                       # Gradle settings
└── app/
    ├── build.gradle                      # App module build
    └── src/main/
        ├── AndroidManifest.xml           # Xposed module metadata + scope
        ├── assets/
        │   └── xposed_init              # Entry point class name
        ├── res/values/
        │   └── arrays.xml               # Scope restriction array
        └── java/com/example/life360debug/
            └── HookEntry.java           # All hook logic
```

---

## 4. Build & Install

### Prerequisites

- Android Studio (or `gradlew` command line)
- LSPosed installed (Magisk/KernelSU/APatch module)
- Life360 v26.26.0 installed

### Build

```bash
cd lsposed_module
./gradlew assembleRelease
# APK at: app/build/outputs/apk/release/app-release-unsigned.apk

# Sign it (required for LSPosed to load it):
java -jar uber-apk-signer.jar --apks app/build/outputs/apk/release/app-release-unsigned.apk
# Or with apksigner:
apksigner sign --ks your-keystore.jks app/build/outputs/apk/release/app-release-unsigned.apk
```

If you don't have a keystore, create one:

```bash
keytool -genkey -v -keystore debug.keystore -alias debug -keyalg RSA \
  -keysize 2048 -validity 10000 -storepass android -keypass android

apksigner sign --ks debug.keystore --ks-pass pass:android \
  app/build/outputs/apk/release/app-release-unsigned.apk
```

### Alternative: Quick Build Without Android Studio

If you don't have Android Studio set up, you can also compile and push the hook
as a standalone `.java` file using LSPosed's built-in hook loading (if your
LSPosed version supports it), or use the following minimal approach:

```bash
# 1. Create a minimal project
mkdir quickbuild && cd quickbuild

# 2. Compile against android.jar + Xposed API
javac -cp android.jar:xposed-api-82.jar \
  -d out/ \
  HookEntry.java

# 3. Package as DEX
d8 --lib android.jar \
  --classpath xposed-api-82.jar \
  --output classes.dex \
  out/com/example/life360debug/HookEntry.class

# 4. Package as APK (minimal)
aapt package -f -M AndroidManifest.xml \
  -S res/ -I android.jar \
  -F life360-debug-unlocker.apk

# 5. Add DEX and xposed_init
aapt add life360-debug-unlocker.apk classes.dex
aapt add life360-debug-unlocker.apk assets/xposed_init

# 6. Sign and install
apksigner sign --ks debug.keystore life360-debug-unlocker.apk
adb install life360-debug-unlocker.apk
```

### Install

```bash
adb install life360-debug-unlocker.apk
```

### Enable in LSPosed

1. Open **LSPosed Manager**
2. Go to **Modules** tab
3. Find **"Life360 Debug Unlocker"**
4. Enable it
5. Set scope to **com.life360.android.safetymapd** only (already set in the manifest)
6. **Force stop** Life360
7. Reopen Life360

---

## 5. What You Unlock

### Settings → Debug Options (11 categories)

| Menu | What It Does |
|---|---|
| **Platform Environment** | Switch between Prod / Dev / Staging / MockServer servers |
| **Unique Identifiers** | Display User ID, Circle ID, Device ID, Access Token, FCM Token |
| **Developer Tools** | 30+ sub-screens (see below) |
| **Launch Control** | Toggle individual feature flags at runtime |
| **Exposure Tracker** | View/export Statsig flag evaluation history |
| **Deep Link Tester** | Fire any `life360://` deep link |
| **Braze Events** | Fire test marketing push/event payloads |
| **Event Viewer** | Internal event stream viewer |
| **User Defaults** | View/edit every user preference directly |
| **App Locale** | View/override locale, language, country |
| **Design Kit** | UI component playground / design system tester |

### Developer Tools Sub-Screens (30+)

**Driving & Collision:**
- Mock Collision — sends real emergency dispatch events (⚠️ with warning dialog)
- Drive Blade Debugger — view/sort/filter/wipe drive data, copy JSON
- Mock Drive Start/End — simulate driving sessions
- Destination Prediction Debug
- Parking Debug
- Train Trip Controls
- Drive Reports Debug
- Roadside Assistance Debug Options

**Location:**
- Location Data — raw location info viewer
- Location State Debugger
- Location Logs — detailed location log viewer with file detail
- P2P Location Messages
- Movement Status Debugger
- Dwell Status Debugger
- Pop Dwells Debugger

**Tile / Hardware Devices:**
- Tile Device Debug — connection state, battery, signal, BLE
- Tile Firmware Update Debug
- Tile BLE Low Battery Debug Support
- Watch Over Me Debug
- Watch Onboarding Debug
- Watch QR Auth Debug

**Pet GPS:**
- Pet Safety Debug Settings — toggle mock endpoints, view last location/live mode

**Events & History:**
- Event History Debugger
- Event Viewer
- History Session Events
- Structured Logs Info
- Sensor Recording / Sessions / Tagging

**Membership & Social:**
- Membership Tool Debugger
- Circle Challenges Debugger
- Joiner Flow V2 Debug
- Solo Circle Reminder Options
- Invite Expiry Reminder
- Good Morning Debugger
- Back on Grid Push Notifications Debug

**Premium & Purchases:**
- Premium Purchase Tool
- Microtransaction Sandbox
- Mondia Partner Debug
- Intro Offer Debugger

**Ads & Marketing:**
- Ads Debug Tool
- Ad Carousel Placement Debug
- Ads Contextual Notification Debug
- Ads POI Map Debug
- Place Ad Debug
- Rewarded Ads Debug
- Nift Partner Debug
- Auxia IAM Debug
- Debug Push Sender
- Flight Push Notifications Debug
- Lost Pet Alert Notification Debug
- Emergency Call Incidents Debugger

**UI / Design:**
- Tier Theme UI Debugger
- Animation Utilities Debug
- Static Map Debug
- UME (Unified Maps Engine) Debug

**Misc:**
- Age Gating Debug
- Intl Debug Settings — locale, MCC override
- Battery Optimization Demo
- Fake Door Test Debugger
- Metric Events Viewer
- Network Aggregate Info / Anomalies
- Rate the App Data Reset
- Clear Ad/Place/PSOS Storage Data
- Attribution Data Mock/Reset
- Proximity Geofence Debug
- Force One Minute Circle Expiry
- Force App Crash (test button)

### UserDefaultPreference Overrides

From the "User Defaults" screen, you can override any user preference at
runtime. The system uses three-tier keys:

```
SharedPreferences: "UserDefaultPreferenceImpl"

Master key:    "UserDefaultPreferenceImpl"          = true/false
Feature key:   "UserDefaultPreferenceImpl_<NAME>"   = true/false
Value key:     "<NAME>"                              = "override value"
```

When a feature override is enabled, the app reads the overridden value instead
of the computed default. This lets you test alternative behavior without
touching the real user preferences.

---

## 6. How To Verify It's Working

1. After enabling the module and restarting Life360:

2. Open **Settings** (gear icon in the app, or bottom-right tab on some layouts)

3. Look for **"Debug Options"** — it'll appear between "ADA Chat Bot" (or
   "Support") and "Labs" if Labs is visible, otherwise near the bottom of the
   settings list.

4. Open **Debug Options** → you'll see the 11 categories listed above.

5. Open **Developer Tools** → you'll see a long list of debug screens.

6. Check LSPosed logs:
   ```bash
   adb logcat | grep L360Debug
   ```
   You should see:
   ```
   [L360Debug] Hooking into Life360 v26.26.0
   [L360Debug] ✓ Hooked wr1.x.b()
   [L360Debug] ✓ UserDefaultPreferenceImpl = true
   ```

---

## 7. Troubleshooting

### "Debug Options" still not visible

1. Check LSPosed Manager → make sure the module is **enabled** and **scoped** to `com.life360.android.safetymapd`
2. Force stop Life360: `adb shell am force-stop com.life360.android.safetymapd`
3. Check logs: `adb logcat -s L360Debug`
4. Make sure you installed the APK (not just the DEX)

### "Method not found" in logs

This module targets Life360 v26.26.0. If you're on a different version, the
obfuscated class and method names might have changed. Check the actual
decompiled code for your version.

### Some debug items show "Disabled"

The `UserDefaultPreferenceImpl` flag wasn't set before the view model loaded.
Force stop and reopen the app. If it persists, manually set the flag:

```bash
adb shell
su
cat > /data/data/com.life360.android.safetymapd/shared_prefs/UserDefaultPreferenceImpl.xml << 'EOF'
<?xml version='1.0' encoding='utf-8' standalone='yes' ?>
<map>
    <boolean name="UserDefaultPreferenceImpl" value="true" />
</map>
EOF
chown $(stat -c %u:%g /data/data/com.life360.android.safetymapd) /data/data/com.life360.android.safetymapd/shared_prefs/UserDefaultPreferenceImpl.xml
chmod 660 /data/data/com.life360.android.safetymapd/shared_prefs/UserDefaultPreferenceImpl.xml
```

### Module not loading

- Make sure the APK is signed. LSPosed rejects unsigned modules.
- Check that `xposed_init` is in `assets/` (not `res/raw/` or elsewhere).
- The `xposed_init` file must contain exactly one line: the fully qualified class name.

---

## 8. ⚠️ Important Warnings

- **Platform Environment switching**: If you switch to Dev or Staging, sign out
  first. Production credentials won't work on dev/staging endpoints and you'll
  get 404s.

- **Mock Collision**: This sends a **real emergency dispatch event** to the
  cloud if "Send to Cloud" is checked. The UI shows a "WARNING !!!" dialog
  before firing, but take it seriously.

- **Tile device debug actions** (activate, hide, unhide, deactivate, firmware
  update) affect your actual connected devices if you have any paired with
  your account.

- **Force App Crash** button: It'll crash the app. Only use for testing crash
  reporting.

- **Unauthorize Access Token** (in Developer Tools): Corrupts your access token,
  forcing you to sign in again.

---

## 9. Reverse Engineering Notes

### How the visibility gate was found

1. Found `SettingsHomeItemType` enum (`si1/c0.java`) — `DEBUG_OPTIONS` at index 19
2. Traced `DEBUG_OPTIONS` handler to `si1/b0.z(case 19)` → `zb1.i.a()` → navigates to `debug_v2_settings_graph`
3. Found the settings model builder `si1/b0.y()` → creates `h0` with `isDebugOptionsVisible` field
4. Traced `isDebugOptionsVisible` to `wr1.x.b()` → the visibility gate method
5. Confirmed `eq0.d.f51758a` / `f51760c` / `f51759b` are all false/empty in the release APK

### Obfuscation Notes

Life360 uses R8/ProGuard with obfuscation. Key mappings:

| Obfuscated Name | Actual Purpose |
|---|---|
| `eq0.d` | BuildConfig constants holder |
| `wr1.x` | User repository / settings provider |
| `wr1.x.b()` | `isDebugOptionsVisible` check |
| `si1/c0` | `SettingsHomeItemType` enum |
| `si1/b0` | `SettingsHomeInteractor` |
| `si1/h0` | `StaticSettingsData` model |
| `zb1.i` | Debug navigation helper |
| `mi1/x0` | `DeveloperToolsViewModel` |
| `mi1/w0` | Developer tools delegate functions |
| `ni1/b` | Debug settings category enum |
| `ac1/a` | `UserDefaultPreferenceImpl` SharedPreferences wrapper |
| `ki1/n` | `DebugSettingsViewModel` |

### Class file locations within the DEX

The debug-related classes are spread across:
- `classes3.dex` — `eq0.d`, `wr1.x`, platform infrastructure
- `classes5.dex` — `si1.*`, `mi1.*`, `ni1.*`, `ki1.*`, `ji1.*`, `ac1.*`, `zb1.*` (all UI/settings code)
