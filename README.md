# PulseLightGT

Aplicación en español para controlar la luz trasera (*Awakening Halo*) del **realme GT 3 (`RMX3709`)** sin root, con colores sólidos, degradados multicolor de hardware y reactividad musical en tiempo real.

Fork de [ha1tek/PulseLightHub](https://github.com/ha1tek/PulseLightHub) bajo licencia MIT (se conserva el archivo [LICENSE](LICENSE) original).

## Descarga
Puedes descargar el APK más reciente (`PulseLightGT.apk`) desde la sección de [Releases](https://github.com/BrianXDGPRO/PulseLightGT/releases/latest).

## Novedades y mejoras de este fork
- **Interfaz 100% en español** conservando la estética original *Hardware Studio* (6 superficies oscuras y 8 colores de acento con icono dinámico).
- **Optimizado para realme GT 3 (`RMX3709`, Android 16 / ColorOS 16)**:
  - Modelo predeterminado de zona única (`GT 3 / GT Neo 5`).
  - Detección automática de `IPowerManager$Stub.TRANSACTION_setFlashing` con respaldo en **`75`** (incluye interruptor de *Modo legado GT 3 (Android 13/14)* para usar `70` en firmware antiguo).
  - Las **3 filas completas de colores** siempre visibles (10 colores sólidos + **5 degradados multicolor de hardware**: `0x8BFFFFF0..4`).
- **Controles de banda mejorados**:
  - **Combinaciones rápidas** (de 4 zonas) ocultas automáticamente en modo `GT 3 / GT Neo 5`.
  - **Editor de banda e interruptor «Banda activa» siempre visibles** tanto en **Estrecho (4 bandas)** como en **Amplio (12 bandas)** para desactivar cualquier frecuencia desde el motor.
  - **Color personalizado por cada barra de frecuencia**: asigna un color sólido, un degradado multicolor o `Global` a cada banda; las barras y etiquetas del espectro se pintan en vivo con su color asignado y el ajuste se guarda/exporta dentro de los presets JSON.

## Funciones principales
- **Controlador nativo directo por Binder (`IPowerManager.setFlashing`)** sin root.
- **Motor de audio en tiempo real** mediante `AudioPlaybackCapture` (audio digital interno del sistema, sin micrófono).
- **Espectro FFT (4 y 12 bandas)**, **Autocalibración** (simple 10 s y profunda 30/60 s), **Presets por género** (importar/exportar JSON) y **Sincronización Bluetooth**.
- **Espejo en pantalla** (los bordes de la pantalla negra brillan al ritmo del LED; doble toque para salir).
- **3 accesos rápidos** para el panel de notificaciones (*Motor de audio*, *Brillo fijo*, *Pulsación*).

## Instalación recomendada en ColorOS / Android 16
En ColorOS 16, `pm grant` suele estar restringido por shell, por lo que se recomienda instalar con `-g`:
```bash
adb install -r -g PulseLightGT.apk
adb shell settings put global customize_breath_light_time 00002359
adb shell settings put global customize_breath_light_master_switch 1
adb shell settings put global oplus_breath_light_master_switch 1
adb shell settings put global customize_breath_light_flip_switch 0
```
La primera vez que actives **Motor de audio local**, Android pedirá permiso de *Compartir/grabar pantalla* (elige **«Toda la pantalla»**): la app no graba ni lee tu pantalla, solo usa `AudioPlaybackCapture` para capturar el audio digital localmente.

## Compilación desde código fuente
Requiere Android SDK (`build-tools/36.0.0`, `platforms/android-35`) y JDK:
```bash
chmod +x build.sh
./build.sh
```
El APK firmado se genera en `build/PulseLightGT.apk`.

## Licencia
MIT — Copyright (c) 2026 ha1tek (proyecto original `PulseLightHub`) y modificaciones en este fork.
