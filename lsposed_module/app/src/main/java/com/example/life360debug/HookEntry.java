package com.example.life360debug;

import android.content.SharedPreferences;
import android.content.Context;
import android.app.Application;

import de.robv.android.xposed.IXposedHookLoadPackage;
import de.robv.android.xposed.XC_MethodHook;
import de.robv.android.xposed.XC_MethodReplacement;
import de.robv.android.xposed.XposedBridge;
import de.robv.android.xposed.XposedHelpers;
import de.robv.android.xposed.callbacks.XC_LoadPackage;

/**
 * Life360 Debug Unlocker — LSPosed Module
 *
 * Unlocks the hidden "Debug Options" menu in Life360 Settings.
 * Hooks wr1.x.b() to always return Boolean.TRUE (visibility gate)
 * and sets UserDefaultPreferenceImpl SharedPreferences flag (behavior gate).
 */

public class HookEntry implements IXposedHookLoadPackage {

    private static final String PKG = "com.life360.android.safetymapd";
    private static final String PREFS_NAME = "UserDefaultPreferenceImpl";
    private static final String PREFS_KEY  = "UserDefaultPreferenceImpl";

    @Override
    public void handleLoadPackage(XC_LoadPackage.LoadPackageParam lpparam) {
        if (!PKG.equals(lpparam.packageName)) return;
        XposedBridge.log("[L360Debug] Hooking Life360");

        try {
            // Hook 1: Force wr1.x.b() -> Boolean.TRUE
            Class<?> wr1x = XposedHelpers.findClass("wr1.x", lpparam.classLoader);
            XposedHelpers.findAndHookMethod(wr1x, "b", new AlwaysReturnTrue());
            XposedBridge.log("[L360Debug] Hooked wr1.x.b()");
        } catch (Throwable t) {
            XposedBridge.log("[L360Debug] Failed wr1.x.b(): " + t.getMessage());
        }

        try {
            // Hook 2: Set UserDefaultPreferenceImpl flag on app start
            XposedHelpers.findAndHookMethod(
                Application.class, "onCreate",
                new SetupDebugPrefs()
            );
            XposedBridge.log("[L360Debug] Hooked Application.onCreate()");
        } catch (Throwable t) {
            XposedBridge.log("[L360Debug] Failed App.onCreate(): " + t.getMessage());
        }
    }

    // ── Named inner class: replaces wr1.x.b() ────────────────────────

    public static class AlwaysReturnTrue extends XC_MethodReplacement {
        @Override
        protected Object replaceHookedMethod(MethodHookParam param) {
            return Boolean.TRUE;
        }
    }

    // ── Named inner class: sets up debug SharedPreferences ───────────

    public static class SetupDebugPrefs extends XC_MethodHook {
        @Override
        protected void afterHookedMethod(MethodHookParam param) {
            Application app = (Application) param.thisObject;
            if (!PKG.equals(app.getPackageName())) return;

            try {
                SharedPreferences prefs = app.getSharedPreferences(
                    PREFS_NAME, Context.MODE_PRIVATE
                );
                if (!prefs.getBoolean(PREFS_KEY, false)) {
                    prefs.edit().putBoolean(PREFS_KEY, true).apply();
                }
            } catch (Throwable ignored) {}
        }
    }
}
