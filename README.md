# Launcher Classic

Lanzador de aplicaciones Android con cuadrícula, búsqueda y navegación por foco, pensado para la pantalla cuadrada y el teclado/trackpad del BlackBerry Classic.

## Compatibilidad y límites

- El APK usa API mínima/objetivo 18 y bytecode Java 8 para el Android Runtime de BB10.
- La app usa solo widgets Android nativos, sin Kotlin ni dependencias AndroidX.
- El workflow de Actions firma el APK con esquema v1, compatible con runtimes Android antiguos.
- Es una aplicación Android con aspecto de lanzador; no reemplaza la pantalla de inicio nativa de BB10.
- En BB10.3, el APK se puede instalar desde el Administrador de archivos al permitir la instalación desde otros orígenes; no hace falta convertirlo a BAR ni activar el modo desarrollador.

## Compilar

Con Gradle 8.2 y JDK 17:

```sh
gradle assembleDebug
```

El APK se genera en `app/build/outputs/apk/debug/app-debug.apk`. El workflow de GitHub Actions también publica ese archivo como artefacto `app-debug`.

## Instalar en el BlackBerry Classic

1. Copia `app-debug.apk` al teléfono por USB o microSD.
2. En **Configuración > Administrador de aplicaciones > Instalación de aplicaciones**, activa **Permitir que se instalen aplicaciones de otros orígenes** (el nombre puede variar según el firmware).
3. Abre el APK desde el Administrador de archivos y confirma la instalación.
4. Inicia **Classic Launcher** desde la pantalla de aplicaciones de BB10.

Esto instala el lanzador dentro del Android Runtime; no reemplaza la pantalla de inicio nativa de BB10.
