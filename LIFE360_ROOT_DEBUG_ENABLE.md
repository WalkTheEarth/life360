# Enabling Life360 Debug Settings on a Rooted Phone

> **UPDATED**: The SharedPreferences flag alone is NOT sufficient. See `LIFE360_LSPOSED_MODULE.md` for the complete LSPosed module that actually works.

---

## ⚠️ Why This Document Was Wrong

The original version of this document told you to set the `UserDefaultPreferenceImpl` SharedPreferences flag and claimed the debug menu would appear. **That's incorrect.** There are TWO independent gates:

| Gate | Where | What It Does |
|---|---|---|
| **Visibility Gate** | `wr1.x.b()` → checks `BuildConfig.DEBUG` + dev flag + version | Controls whether "Debug Options" appears in Settings |
| **Behavior Gate** | `SharedPreferences("UserDefaultPreferenceImpl")` | Controls whether per-feature overrides *within* debug screens are editable |

Setting the SharedPreferences flag only opens gate 2. Gate 1 remains closed in the production APK because `wr1.x.b()` always returns `Boolean.FALSE` when `BuildConfig.DEBUG` is false (which it is in every signed release).

## The Actual Solution

Use the **LSPosed module** documented in `LIFE360_LSPOSED_MODULE.md`. It hooks `wr1.x.b()` to always return `Boolean.TRUE` and also sets the SharedPreferences flag.

Short version: build the module → install → enable in LSPosed → scope to Life360 → force stop → reopen.

## The SharedPreferences File (Still Needed)

Once the visibility gate is patched via LSPosed, the `UserDefaultPreferenceImpl` file still needs to exist. The LSPosed module handles this automatically, but if you need to create it manually for any reason:

```bash
su
cat > /data/data/com.life360.android.safetymapd/shared_prefs/UserDefaultPreferenceImpl.xml << 'EOF'
<?xml version='1.0' encoding='utf-8' standalone='yes' ?>
<map>
    <boolean name="UserDefaultPreferenceImpl" value="true" />
</map>
EOF
chown $(stat -c %u:%g /data/data/com.life360.android.safetymapd) /data/data/com.life360.android.safetymapd/shared_prefs/UserDefaultPreferenceImpl.xml
chmod 660 /data/data/com.life360.android.safetymapd/shared_prefs/UserDefaultPreferenceImpl.xml
am force-stop com.life360.android.safetymapd
```

---

## Recap of All Files in This Project

| File | Content |
|---|---|
| `LIFE360_API_DOCUMENTATION.md` | Full REST API reference + Home Assistant guide |
| `LIFE360_HIDDEN_SETTINGS.md` | Complete list of 60+ debug screens |
| `LIFE360_ROOT_DEBUG_ENABLE.md` | This file — corrected explanation |
| `LIFE360_LSPOSED_MODULE.md` | The LSPosed module: how it works, build, install |
| `lsposed_module/` | Working LSPosed module source code |
