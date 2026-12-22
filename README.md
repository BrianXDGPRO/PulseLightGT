# PulseControl GT3

Aplicación en español para controlar la luz trasera (*Awakening Halo*) del **realme GT 3 (`RMX3709`)** sin root.

Basada en [ha1tek/PulseLightHub](https://github.com/ha1tek/PulseLightHub) bajo licencia MIT (se conserva el archivo `LICENSE` original).

## Características principales
- **Controlador nativo directo por Binder (`IPowerManager.setFlashing`)** sin root y con soporte real de **colores sólidos y 5 degradados multicolor de hardware** (`0x8BFFFFF0..4`).
- **Ajustado para realme GT 3 Android 16 (`RMX3709_16.0.5.1320`)**:
  - Modelo predeterminado de zona única (`GT 3 / GT Neo 5`).
  - Detección automática de `IPowerManager$Stub.TRANSACTION_setFlashing` con respaldo en **`75`** (opción de modo legado `70` disponible para firmware antiguo Android 13/14).
  - Las 3 filas de colores (10 sólidos + 5 degradados multicolor) siempre visibles.
- **Motor de audio en tiempo real** mediante `AudioPlaybackCapture` (audio digital del sistema, sin micrófono).
- **Espectro FFT (4 y 12 bandas)**, **Autocalibración**, **Presets por género** (importar/exportar JSON) y **Sincronización Bluetooth**.
- **Espejo en pantalla** (bordes iluminados al ritmo del LED, doble toque para salir).
- **3 accesos rápidos** para la barra de estado (*Motor de audio*, *Brillo fijo*, *Pulsación*).
- **Estética Hardware Studio** original con 6 superficies oscuras y 8 colores de acento con icono dinámico.

## Compilación
```bash
chmod +x build.sh
./build.sh
```

## Instalación recomendada en ColorOS / Android 16
En ColorOS 16, `pm grant` suele estar restringido por shell, por lo que se recomienda instalar con `-g`:
```bash
adb install -r -g build/PulseControlGT3.apk
adb shell settings put global customize_breath_light_time 00002359
adb shell settings put global customize_breath_light_master_switch 1
adb shell settings put global oplus_breath_light_master_switch 1
adb shell settings put global customize_breath_light_flip_switch 0
```
