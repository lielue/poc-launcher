# Bitácora de Errores y Soluciones

- **Optimización Anti-ráfaga (Doble clic):** Añadido `HOME_COOLDOWN_MS = 300L` en `HomeGuardService.onKeyEvent` para ignorar lanzamientos duplicados superpuestos en menos de 300ms al hacer doble clic rápido, consumiendo el evento de forma síncrona y evitando saturar el `ActivityManager` con llamadas concurrentes que causaban un parpadeo fugaz.

