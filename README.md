# ESPECTRO Mobile — Android 0.1.0

Primera base nativa para Android: chat, entrada por voz mediante el reconocedor del dispositivo, lectura de respuestas con TextToSpeech, configuración de API y burbuja flotante opcional.

## Requisitos
- Android Studio (versión estable reciente).
- JDK 17 (Android Studio incluye uno).
- SDK Android 35 instalado desde SDK Manager.
- Android 8.0 o posterior (API 26+). Para probar la burbuja, conceder permiso "Mostrar sobre otras aplicaciones".
- Conexión a Internet y clave API para respuestas inteligentes.

## Abrir y compilar
1. Descomprimí `ESPECTRO_Mobile.zip`.
2. Abrí Android Studio → Open → elegí la carpeta `ESPECTRO_Mobile`.
3. Esperá a que Gradle termine la sincronización. Si pide instalar Android SDK 35 o Build Tools, aceptá.
4. Conectá el teléfono por USB con Depuración USB activada, o iniciá un emulador.
5. Presioná Run para instalar la app.

## Crear APK
En Android Studio: Build → Build Bundle(s) / APK(s) → Build APK(s).
El APK de depuración queda normalmente en:
`app/build/outputs/apk/debug/app-debug.apk`

Para instalarlo en el teléfono, copiá ese APK al dispositivo y abrilo. Android puede pedir permiso para instalar aplicaciones de esa fuente.

## Configurar IA
1. Abrí ESPECTRO → engranaje de Ajustes.
2. Pegá tu clave API de OpenAI y guardá.
3. Dejá el modelo `gpt-4.1-mini` o ingresá uno disponible en tu cuenta.
4. Enviá un mensaje.

La API se factura por separado de ChatGPT. La clave queda guardada en preferencias privadas de la app en este prototipo, pero esto no es almacenamiento de nivel servidor ni una arquitectura adecuada para distribuir públicamente la app. Para publicar o compartir ampliamente el APK, hay que crear un backend propio que proteja la clave.

## Voz
- El micrófono usa el reconocedor de voz disponible en Android/Google; puede requerir conexión y permisos.
- La lectura en voz alta usa el motor TextToSpeech instalado. En Ajustes de Android → Accesibilidad / Salida de texto a voz, descargá una voz española si no hay una disponible.
- El idioma solicitado es español de Argentina; el motor puede elegir una voz regional aproximada según el dispositivo.

## Burbuja flotante
1. En la app, tocá "Activar burbuja".
2. Android abrirá el permiso especial "Mostrar sobre otras aplicaciones".
3. Permitilo y volvé a ESPECTRO.
4. Tocá nuevamente "Activar burbuja". La burbuja abre la app al tocarla.
5. Para apagarla, cerrá la notificación persistente de ESPECTRO o forzá la detención de la app desde Ajustes.

La burbuja de esta versión es un botón flotante simple; todavía no es el modelo 3D animado del Espectro.

## Sincronización futura con Windows
La versión 0.1 es independiente. La sincronización no está activada todavía. Para implementarla de forma segura, la siguiente fase debe incorporar autenticación y un backend HTTPS que sincronice memoria/configuración sin compartir directamente la clave API.

## Limitaciones de este prototipo
- No escucha permanentemente en segundo plano.
- No controla otras aplicaciones ni lee notificaciones.
- La memoria de chat solo vive durante la sesión abierta.
- No se entrega un APK precompilado desde este entorno: el proyecto contiene el código fuente y debe compilarse con Android Studio.
