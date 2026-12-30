package com.w0lfmx.firetvkbtoggle;

import android.content.ComponentName;
import android.content.Context;
import android.content.pm.PackageManager;
import android.provider.Settings;
import android.view.inputmethod.InputMethodInfo;
import android.view.inputmethod.InputMethodManager;

import java.util.List;

/**
 * Cambia el IME activo escribiendo los ajustes seguros de Android.
 * Requiere android.permission.WRITE_SECURE_SETTINGS (concedido una vez por ADB).
 */
public final class KeyboardController {

    public static final String FIRE_IME_PACKAGE = "com.amazon.tv.ime";
    public static final String FALLBACK_FIRE_IME_ID = "com.amazon.tv.ime/.FireTVIME";

    public static final String PREFS_NAME = "keyboard_prefs";
    public static final String PREF_VIRTUAL_KEYBOARD_ENABLED = "virtual_keyboard_enabled";

    private KeyboardController() {
    }

    /** Id del IME silencioso propio (sin interfaz) usado como "teclado virtual desactivado". */
    public static String silentImeId(Context context) {
        InputMethodManager imm =
                (InputMethodManager) context.getSystemService(Context.INPUT_METHOD_SERVICE);
        if (imm != null) {
            String id = findImeIdForPackage(imm, context.getPackageName());
            if (id != null) {
                return id;
            }
        }
        return new ComponentName(context, SilentImeService.class).flattenToShortString();
    }

    /** Id del IME nativo de Amazon (el teclado virtual de Fire TV). */
    public static String fireImeId(Context context) {
        InputMethodManager imm =
                (InputMethodManager) context.getSystemService(Context.INPUT_METHOD_SERVICE);
        if (imm != null) {
            String id = findImeIdForPackage(imm, FIRE_IME_PACKAGE);
            if (id != null) {
                return id;
            }
        }
        return FALLBACK_FIRE_IME_ID;
    }

    private static String findImeIdForPackage(InputMethodManager imm, String packageName) {
        List<InputMethodInfo> list = imm.getInputMethodList();
        if (list == null) {
            return null;
        }
        for (InputMethodInfo info : list) {
            if (packageName.equals(info.getPackageName())) {
                return info.getId();
            }
        }
        return null;
    }

    public static boolean hasPermission(Context context) {
        return context.checkSelfPermission(android.Manifest.permission.WRITE_SECURE_SETTINGS)
                == PackageManager.PERMISSION_GRANTED;
    }

    public static String getDefaultIme(Context context) {
        return Settings.Secure.getString(
                context.getContentResolver(), Settings.Secure.DEFAULT_INPUT_METHOD);
    }

    public static String getEnabledImes(Context context) {
        return Settings.Secure.getString(
                context.getContentResolver(), Settings.Secure.ENABLED_INPUT_METHODS);
    }

    /**
     * true si hay un teclado virtual activo (el IME de Amazon u otro distinto
     * de nuestro IME silencioso). false si está desactivado.
     */
    public static boolean isVirtualKeyboardEnabled(Context context) {
        String current = getDefaultIme(context);
        if (current == null || current.trim().isEmpty()) {
            return false;
        }
        return !current.equals(silentImeId(context));
    }

    /**
     * Activa el IME de Amazon (true) o lo sustituye por el IME silencioso (false).
     * Devuelve true si se escribieron los ajustes.
     */
    public static boolean setVirtualKeyboardEnabled(Context context, boolean enabled) {
        if (!hasPermission(context)) {
            return false;
        }
        String target = enabled ? fireImeId(context) : silentImeId(context);
        // Primero habilitamos el IME destino, luego lo marcamos como predeterminado.
        boolean okEnabled = Settings.Secure.putString(
                context.getContentResolver(),
                Settings.Secure.ENABLED_INPUT_METHODS,
                target);
        boolean okDefault = Settings.Secure.putString(
                context.getContentResolver(),
                Settings.Secure.DEFAULT_INPUT_METHOD,
                target);
        boolean ok = okEnabled && okDefault;
        if (ok) {
            context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
                    .edit()
                    .putBoolean(PREF_VIRTUAL_KEYBOARD_ENABLED, enabled)
                    .apply();
        }
        return ok;
    }
}
