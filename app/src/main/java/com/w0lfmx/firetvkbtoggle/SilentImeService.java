package com.w0lfmx.firetvkbtoggle;

import android.inputmethodservice.InputMethodService;
import android.view.View;
import android.view.inputmethod.EditorInfo;

/**
 * IME "fantasma": sustituye al teclado virtual de Amazon sin mostrar ninguna UI.
 * El teclado físico sigue enviando eventos de teclado directamente a las apps.
 */
public class SilentImeService extends InputMethodService {

    @Override
    public View onCreateInputView() {
        // Vista vacía: nunca dibuja un teclado en pantalla.
        return new View(this);
    }

    @Override
    public boolean onEvaluateInputViewShown() {
        return false;
    }

    @Override
    public void onStartInputView(EditorInfo info, boolean restarting) {
        super.onStartInputView(info, restarting);
        requestHideSelf(0);
    }
}
