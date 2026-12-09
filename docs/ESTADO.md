# Estado del Proyecto

## Fase 1: Chasis de Prueba (PoC)
- [x] Inicializar repositorio Git (`main` y rama `feat/chasis-4capas`)
- [x] Crear árbol de archivos base y documentación inicial (`AGENTS.md`, `docs/`)
- [ ] Configurar Gradle (`settings.gradle`, `build.gradle`, `app/build.gradle`) sin librerías externas
- [ ] Implementar Capa 1 (`styles.xml`) y Manifiesto (`AndroidManifest.xml`, `accessibility_config.xml`)
- [ ] Implementar Capas 2, 3 y 4 (`BootReceiver`, `HomeGuardService`, `GuardWatchdog`)
- [ ] Implementar pantalla de diagnóstico (`MainActivity.java`)
- [ ] Configurar GitHub Actions (`.github/workflows/build.yml`)
- [ ] Compilar APK y validar en TV (Android 6 AOSP, Onn 4K, TiVo Stream 4K)
