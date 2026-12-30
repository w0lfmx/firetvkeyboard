# Teclado Fire TV

App Android para Fire TV Cube (Fire OS 7.7.1.9, Android 9) que activa o
desactiva el teclado virtual de Amazon mediante un interruptor deslizante.

- **Interruptor ACTIVADO**: IME nativo `com.amazon.tv.ime/.FireTVIME` (teclado virtual normal).
- **Interruptor DESACTIVADO**: IME silencioso propio `com.w0lfmx.firetvkbtoggle/.SilentImeService`
  (sin interfaz). El teclado físico USB y el ratón siguen funcionando en Edge/Excel Online.

Repositorio: <https://github.com/w0lfmx/firetvkeyboard>

## Permisos

La app declara en el manifiesto:

- `android.permission.WRITE_SECURE_SETTINGS` — escribe `ENABLED_INPUT_METHODS` y
  `DEFAULT_INPUT_METHOD` en `Settings.Secure`. Al ser un permiso de
  desarrollo/firma, hay que concederlo una vez por ADB.
- `android.permission.RECEIVE_BOOT_COMPLETED` — reaplica el estado desactivado al
  arrancar si Fire OS vuelve a activar su IME.

Concesión única por ADB:

```bash
adb shell pm grant com.w0lfmx.firetvkbtoggle android.permission.WRITE_SECURE_SETTINGS
```

La propia app muestra el comando exacto y avisa si el permiso no está concedido.

## Compilar

Requisitos: Android Studio instalado en `/opt/android-studio`, SDK en
`/home/w0lfmx/Android/Sdk` (configurado en `local.properties`) y JDK de Android
Studio (`/opt/android-studio/jbr`, configurado en `gradle.properties`).

### Debug

```bash
cd /home/w0lfmx/proyectos/firetvkeyboard
./gradlew assembleDebug
```

APK: `app/build/outputs/apk/debug/app-debug.apk`

### Release (firmado)

La firma release usa `keystore.properties` (ignorado por git) con el keystore
`/home/w0lfmx/hatiplayer-release.keystore` y alias `hatiplayer`. Plantilla:
`keystore.properties.example`.

```bash
./gradlew assembleRelease
```

APK: `app/build/outputs/apk/release/app-release.apk`

## Instalar y probar

```bash
adb connect 192.168.1.100:5555
adb install -r app/build/outputs/apk/release/app-release.apk
adb shell pm grant com.w0lfmx.firetvkbtoggle android.permission.WRITE_SECURE_SETTINGS
adb shell am start -n com.w0lfmx.firetvkbtoggle/.MainActivity
```

> Si tienes instalada una versión debug firmada con otra clave, desinstálala
> antes (`adb uninstall com.w0lfmx.firetvkbtoggle`). No la desinstales con el
> interruptor en DESACTIVADO (ver más abajo).

## Estructura

- `MainActivity.java` — pantalla con el interruptor deslizante y estado actual.
- `KeyboardController.java` — detecta los IME y escribe los ajustes seguros.
- `SilentImeService.java` — IME sin vista que sustituye al teclado virtual.
- `BootReceiver.java` — reaplica el estado desactivado tras `BOOT_COMPLETED`.
- `res/xml/method.xml` — declaración del subtipo del IME silencioso.
- `docs/FUNCIONAMIENTO.md` — detalles técnicos, pruebas y limitaciones.
- `CHANGELOG.md` — historial de versiones.

## Cómo funciona

1. Desactivar escribe `com.w0lfmx.firetvkbtoggle/.SilentImeService` en
   `Settings.Secure.ENABLED_INPUT_METHODS` y `Settings.Secure.DEFAULT_INPUT_METHOD`.
2. Activar escribe `com.amazon.tv.ime/.FireTVIME` en ambos ajustes.
3. Al ser un IME válido y quedar como predeterminado, el estado desactivado
   sobrevive a reinicios del Fire TV; `BootReceiver` lo refuerza por si acaso.

## Importante antes de desinstalar

Si la app se desinstala con el interruptor en **DESACTIVADO**, el IME silencioso
desaparece y el sistema puede quedarse sin teclado. Antes de desinstalar, activa
el interruptor (o ejecuta por ADB):

```bash
adb shell settings put secure enabled_input_methods com.amazon.tv.ime/.FireTVIME
adb shell settings put secure default_input_method com.amazon.tv.ime/.FireTVIME
```
