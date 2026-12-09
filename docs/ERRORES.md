# Bitácora de Errores y Soluciones

- **Blindaje Definitivo Anti-fuga (3 Frentes):** 
  1. `MainActivity.dispatchKeyEvent`: Absorción total de `KEYCODE_HOME` a nivel de Activity.
  2. **Cero Animaciones:** Uso de `FLAG_ACTIVITY_REORDER_TO_FRONT | FLAG_ACTIVITY_NO_ANIMATION` y `android:windowAnimationStyle="@null"` en `styles.xml` para transacciones instantáneas (0 ms).
  3. **Rescate Inmediato en `onAccessibilityEvent`:** Removido el cooldown en detección de ventana para que el rescate ante intrusión del stock launcher sea instantáneo y sin retrasos.

