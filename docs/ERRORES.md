# Bitácora de Errores y Soluciones

- **Corrección Botón Ajustes:** Se robusteció el `setOnClickListener` del botón de ajustes en `MainActivity` probando primero `ACTION_ACCESSIBILITY_SETTINGS` con `FLAG_ACTIVITY_NEW_TASK` y como respaldo `ACTION_SETTINGS`, garantizando que abra los ajustes correctamente en cualquier modelo de Android TV Box.

