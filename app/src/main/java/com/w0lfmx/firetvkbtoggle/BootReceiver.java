package com.w0lfmx.firetvkbtoggle;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;

/**
 * Reaplica el estado "teclado virtual desactivado" tras reiniciar el Fire TV,
 * por si Fire OS vuelve a activar su IME al arrancar.
 */
public class BootReceiver extends BroadcastReceiver {

    @Override
    public void onReceive(Context context, Intent intent) {
        if (intent == null || !Intent.ACTION_BOOT_COMPLETED.equals(intent.getAction())) {
            return;
        }
        boolean desiredEnabled = context.getSharedPreferences(
                        KeyboardController.PREFS_NAME, Context.MODE_PRIVATE)
                .getBoolean(KeyboardController.PREF_VIRTUAL_KEYBOARD_ENABLED, true);
        if (!desiredEnabled && KeyboardController.hasPermission(context)) {
            KeyboardController.setVirtualKeyboardEnabled(context, false);
        }
    }
}
