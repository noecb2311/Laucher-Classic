# Launcher Classic

Lanzador de aplicaciones Android con cuadrícula, búsqueda y navegación por foco, pensado para la pantalla cuadrada y el teclado/trackpad del BlackBerry Classic.

El launcher lista las aplicaciones instaladas que tienen una actividad de inicio, filtra por nombre y conserva el icono original que cada aplicación proporciona, sin recortarlo. La pantalla principal deja elegir las apps visibles en una lista desplazable; la barra de búsqueda acepta texto y abre Google al tocar la G o pulsar Buscar. También usa el dictado si el dispositivo dispone de reconocimiento de voz. Incluye temas de color con mosaicos redondeados y un ajuste para abrir cada app en una tarea separada, de modo que al salir de ella el sistema pueda volver al launcher. El botón Atrás sigue respetando la navegación interna de cada aplicación.

## Compatibilidad y límites

- El APK compila contra Android API 18 y usa API mínima 17 y objetivo 27, como el APK de Google Translate probado en el BlackBerry Classic.
- La app usa solo widgets Android nativos, sin Kotlin ni dependencias AndroidX.
- El workflow de Actions genera una variante release no depurable, firmada con esquema v1 para runtimes Android antiguos, y publica el artefacto `app-release`.
- Es una aplicación Android con aspecto de lanzador; no reemplaza la pantalla de inicio nativa de BB10.
- La instalación directa de APK no está confirmada en todos los firmwares de BB10.3.3. Un build correcto y una firma v1 válida no garantizan que el instalador del BlackBerry Classic acepte el paquete.

## Compilar

Con Gradle 8.2 y JDK 17:

```sh
gradle assembleRelease
```

El APK se genera en `app/build/outputs/apk/release/app-release.apk`. El workflow de GitHub Actions también publica ese archivo como artefacto `app-release`.

## Instalar en el BlackBerry Classic

1. Si ya instalaste una versión anterior, desinstálala primero: los builds de Actions usan una firma de depuración que puede cambiar entre builds.
2. Copia `app-release.apk` al teléfono por USB o microSD.
3. En **Configuración > Administrador de aplicaciones > Instalación de aplicaciones**, activa **Permitir que se instalen aplicaciones de otros orígenes** (el nombre puede variar según el firmware).
4. Abre el APK desde el Administrador de archivos. Si el instalador se cierra, este artefacto no ha sido validado para ese firmware; la verificación de Actions solo comprueba la compilación y la firma.

Esto instala el lanzador dentro del Android Runtime; no reemplaza la pantalla de inicio nativa de BB10.
