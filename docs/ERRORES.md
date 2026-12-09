# Bitácora de Errores y Soluciones

- **Mejora:** Interceptar tanto `ACTION_DOWN` como `ACTION_UP` de `KEYCODE_HOME` en `onKeyEvent` y precargar lista masiva de launchers conocidos en `onServiceConnected()` para eliminar el parpadeo inicial en frío del launcher stock.

