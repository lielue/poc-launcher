# Reglas del Proyecto (`poc-launcher`)

## 1. Flujo de Memoria Obligatorio
- **Antes de escribir o modificar código**, lee siempre `docs/PLAN.md`, `docs/ESTADO.md` y `docs/ERRORES.md`.
- **Al terminar cada tarea**, actualiza `docs/ESTADO.md` marcando con `[x]` lo completado y documenta cualquier fallo resuelto en `docs/ERRORES.md`.
- **Control de Git:** NO ejecutes `git commit` ni `git push` de forma automática. Al terminar una tarea, propón un mensaje de commit corto en español para que el desarrollador lo ejecute manualmente.

## 2. Generacion de codigo
- No abras los archivos en programas externos ni use comandos de terminal para editar texto.
- Utiliza únicamente la herramienta nativa de escritura de archivos (write_to_file o similar) y confirmame qué archivos exactos va a crear antes de ejecutarlo.

## 3. Restricciones Técnicas Estrictas (Del Proyecto)
- **Lenguaje y SDK:** Java 17 puro, `compileSdk 34`, `minSdk 23`, `targetSdk 34`.
- **Cero dependencias externas:** Prohibido usar Kotlin, Jetpack Compose, AndroidX, AppCompat, Material Design o librerías de terceros. Usa únicamente el SDK nativo de Android (`android.app.Activity`, `android.widget.*`, `android.accessibilityservice.*`).
- **Manifiesto:** Prohibido declarar `CATEGORY_HOME` en `AndroidManifest.xml`.
- **Detección dinámica:** No hardcodear nombres de paquetes de launchers por modelo de TV; consultar dinámicamente los paquetes con `CATEGORY_HOME` mediante `PackageManager`.
