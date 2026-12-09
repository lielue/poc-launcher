# Bitácora de Errores y Soluciones

- **Mejora Anti-escape:** Interceptar `KEYCODE_HOME` exclusivamente en `ACTION_DOWN` (consumiendo `ACTION_DOWN` y `ACTION_UP`) para cortar de raíz la transición al stock launcher. Además, implementar `onPause()` defensivo en `MainActivity` para forzar `bringToFront()` instantáneo si alguna ráfaga de HOME lograra desbancar el foco.

