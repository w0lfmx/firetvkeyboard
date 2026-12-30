# Funcionamiento técnico

## Problema

En Fire TV Cube (Fire OS 7.7.1.9) con teclado y ratón USB conectados, al
escribir en campos de texto de Edge (por ejemplo Excel Online) Fire OS muestra
su teclado virtual (`com.amazon.tv.ime/.FireTVIME`) y tapa la pantalla. No hay
ajuste de usuario para desactivarlo manteniendo el teclado físico.

## Solución

La app sustituye el IME activo por un IME propio sin interfaz:

- `SilentImeService` extiende `InputMethodService`, no crea vista visible
  (`onEvaluateInputViewShown()` devuelve `false` y oculta la ventana al iniciar).
- `KeyboardController` escribe en `Settings.Secure`:
  - `ENABLED_INPUT_METHODS`
  - `DEFAULT_INPUT_METHOD`

| Estado del interruptor | Valores escritos |
| --- | --- |
| ACTIVADO | `com.amazon.tv.ime/.FireTVIME` |
| DESACTIVADO | `com.w0lfmx.firetvkbtoggle/.SilentImeService` |

Los IDs de los IME se detectan con `InputMethodManager.getInputMethodList()` y
se usan como respaldo las constantes conocidas.

## Permisos

- `WRITE_SECURE_SETTINGS`: necesario para modificar `Settings.Secure`; se concede
  una vez por ADB (`pm grant`).
- `RECEIVE_BOOT_COMPLETED`: `BootReceiver` lee la preferencia
  `virtual_keyboard_enabled` y reaplica el IME silencioso al arrancar si quedó
  desactivado.

## Persistencia

Al quedar el IME silencioso como `DEFAULT_INPUT_METHOD`, Fire OS lo conserva al
reiniciar (es un IME válido y habilitado), por lo que no vuelve a activar su
teclado virtual. El receptor de arranque actúa como respaldo.

## Pruebas realizadas (2026-12-29)

Dispositivo: Fire TV Cube `AFTGAZL`, Fire OS 7.7.1.9 (Android 9), Edge
`com.microsoft.emmx` 138.0.3351.121.

- Permiso `WRITE_SECURE_SETTINGS` concedido con `adb shell pm grant`.
- Interruptor ACTIVADO: vuelve `com.amazon.tv.ime/.FireTVIME` y aparece el
  teclado virtual al enfocar un campo.
- Interruptor DESACTIVADO: queda activo `SilentImeService`; al escribir en un
  campo de Edge el texto entra y el teclado virtual no se muestra
  (`mIsInputViewShown=false`).
- La interfaz responde a toque/ratón y a `DPAD_CENTER` del mando.
- Tras `adb reboot` el estado DESACTIVADO se mantiene y Edge sigue aceptando
  escritura sin teclado virtual.
- APK release firmado con el keystore `hatiplayer` (SHA-256 del certificado:
  `2F:5F:B8:7B:36:CD:BD:A0:2B:6E:49:7D:01:54:A3:8F:A8:1C:18:2F:AA:BC:1D:E5:EF:C6:7A:73:31:27:7A:A1`).

## Limitaciones

- Desactivar el IME de Amazon afecta a todo el sistema: las apps que dependan
  del teclado virtual de Amazon (búsqueda global del launcher, dictado por voz,
  algunas apps de TV) no tendrán teclado en pantalla mientras esté desactivado.
  El teclado físico sigue enviando eventos de teclado en apps que los procesen.
- No se deshabilita el paquete `com.amazon.tv.ime`; solo se cambia el IME activo,
  por lo que la operación es reversible al instante desde la app.
- Si se desinstala la app estando en DESACTIVADO, el IME activo desaparece: hay
  que reactivar el interruptor o restaurar por ADB antes de desinstalar.
