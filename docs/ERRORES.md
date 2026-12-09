# Bitácora de Errores y Soluciones

- **Blindaje Total Anti-carrera (Ráfaga y Doble Clic):** Arquitectura de 3 filtros en `HomeGuardService.onKeyEvent`:
  1. **Cooldown de 600ms (`HOME_COOLDOWN_MS`):** Ignora lanzamientos redundantes en ráfagas rápidas consumiendo el evento.
  2. **Verificación de Ventana Activa:** Si el paquete activo actual ya es `poc-launcher`, no se ejecuta `startActivity()` redundante, eliminando el parpadeo.
  3. **Absorción Estricta:** Se devuelve `true` tanto en `ACTION_DOWN` como en `ACTION_UP` para neutralizar por completo los eventos HOME duplicados.

