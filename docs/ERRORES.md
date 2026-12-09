# Bitácora de Errores y Soluciones

- **Bug:** Parpadeo del launcher stock al presionar Home una vez o escape al launcher stock al presionar Home repetidamente.
- **Solución:** Agregar `flagRequestFilterKeyEvents` en `accessibility_config.xml` e implementar `onKeyEvent` en `HomeGuardService.java` para interceptar `KEYCODE_HOME` de forma síncrona y consumir el evento (`return true`), evitando que el launcher stock reciba el foco o se muestre.

