# Obtener el APK sin usar una PC

Este paquete incluye un flujo de compilación en la nube con GitHub Actions. No compila en el teléfono: GitHub compila el proyecto en sus servidores y luego podés descargar el APK desde el navegador del teléfono.

## Pasos
1. Desde el navegador del teléfono, inicia sesión o crea una cuenta en https://github.com.
2. Crea un repositorio nuevo (por ejemplo, `espectro-android`). Si aparece la opción, puede ser privado.
3. Descomprime este ZIP con el administrador de archivos del teléfono.
4. Sube el contenido de la carpeta `ESPECTRO_Mobile` al repositorio, conservando la carpeta oculta `.github/workflows`. Si el sitio móvil no permite subir carpetas, usa la opción de subir archivos y selecciona también `.github/workflows/build-apk.yml`.
5. En el repositorio, abre la pestaña **Actions** → **Build ESPECTRO APK** → **Run workflow**.
6. Cuando termine en verde, abre esa ejecución y baja el artefacto **ESPECTRO-debug-apk**.
7. Extrae el APK del ZIP descargado, tócalo y autoriza a tu navegador/gestor de archivos a instalar aplicaciones desconocidas si Android lo solicita.

Si GitHub muestra un error, abre la ejecución y comparte una captura o el texto del error; no compartas claves API.

## Qué significa “independiente” en esta versión
- Una vez instalado, ESPECTRO funciona en el teléfono sin una PC.
- La interfaz, voz del sistema y burbuja flotante se ejecutan en Android.
- Para respuestas de IA, requiere Internet y una clave de API de OpenAI; el uso de API se factura aparte de ChatGPT.
- No tiene todavía memoria persistente ni sincronización con Windows.
- La burbuja es un control flotante sencillo, no el modelo 3D final.

Este flujo genera un APK de depuración para uso personal. No es una versión firmada para publicar en Play Store.
