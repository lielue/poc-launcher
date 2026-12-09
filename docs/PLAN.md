# Plan Técnico: `poc-launcher` (Chasis de 4 Capas)

## Objetivo
Construir un APK minimalista (Prueba de Concepto) en Java puro para validar persistencia como launcher desde Android 6.0 (API 23) hasta Android 14+ (API 34) sin declarar `CATEGORY_HOME` y sin deshabilitar el launcher de fábrica.

## Arquitectura de 4 Capas (Unificada API 23–34+)
1. **Capa 1 — Cortina Instantánea (`styles.xml`):** `android:windowBackground` en amarillo brillante (`#FFD600`) para cubrir el arranque en frío desde el milisegundo cero.
2. **Capa 2 — Arranque Temprano (`BootReceiver.java`):** Escucha `BOOT_COMPLETED` (y `LOCKED_BOOT_COMPLETED` en API 24+ con `directBootAware="true"`), ejecuta `GuardWatchdog.ensureAlive()` y abre `MainActivity`.
3. **Capa 3 — Vigilante en Vivo (`HomeGuardService.java`):** `AccessibilityService` que detecta dinámicamente vía `PackageManager` las apps con `CATEGORY_HOME` (más `com.tivo.hydra.app` como respaldo), intercepta `KEYCODE_HOME` en `onKeyEvent` y cubre los launchers de fábrica en `onAccessibilityEvent`.
4. **Capa 4 — Auto-reparación (`GuardWatchdog.java`):** Verifica si `HomeGuardService` está activo en `Settings.Secure.ENABLED_ACCESSIBILITY_SERVICES`; si no lo está y cuenta con `WRITE_SECURE_SETTINGS`, lo reactiva automáticamente.

## Interfaz Visual del PoC (`MainActivity.java`)
- Cambia el fondo de la ventana a negro puro (`#000000`) al iniciar.
- Muestra centrado: `🏆😎`, título `"CHASIS 4 CAPAS ACTIVO"`, estado en vivo (Verde/Rojo) de `HomeGuardService`, y un botón enfocable con D-Pad para abrir `Settings.ACTION_ACCESSIBILITY_SETTINGS`.
