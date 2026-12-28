# Taller de Gemini Nano 🚀

Aplicación Android de demostración para explorar capacidades de IA en el dispositivo con **ML Kit**. Las tareas generativas usan **Gemini Nano** mediante AI Core; el dictado usa el modo Basic de reconocimiento de voz local. La interfaz está en español y permite probar tareas de texto, imagen y voz sin enviar el contenido a un servicio de generación en la nube.

> El modelo o las funciones de ML Kit pueden requerir una descarga inicial desde el dispositivo compatible. La app muestra el estado de disponibilidad y el progreso de descarga antes de habilitar cada función.

## Funcionalidades

- **Resumen:** convierte un artículo o conversación en un resumen de tres viñetas.
- **Corrección:** detecta y corrige errores en mensajes cortos.
- **Reescritura:** transforma un texto para reformularlo, acortarlo, ampliarlo o darle un tono amigable o profesional.
- **Descripción de imágenes:** selecciona una imagen del dispositivo y genera una descripción breve y objetiva.
- **Prompt:** acepta texto o una imagen con una pregunta. Las respuestas a texto llegan progresivamente; las respuestas a imágenes aparecen al completarse.
- **Flujos agénticos:** mantiene una conversación con `AgentRunner`; en Android 16 o posterior puede consultar una AppFunction local de solo lectura sobre las capacidades de la app.
- **Embeddings:** genera vectores locales de dos textos y calcula su similitud coseno.
- **Reconocimiento de voz:** transcribe el micrófono en español, muestra resultados parciales y las marcas de tiempo por palabra cuando estén disponibles.
- **Texto a voz:** sintetiza y reproduce texto en español o inglés con la nueva API GenAI Text to Speech.
- **Traducción de voz:** traduce voz en vivo entre inglés y español con la nueva API GenAI Speech Translation en equipos compatibles.
- **Información del dispositivo:** muestra la versión de la app, AI Core y el estado de los modelos en una pantalla independiente accesible desde Inicio.

## Tecnologías

- Kotlin y Jetpack Compose con Material 3
- Navigation Compose para la navegación entre pantallas
- Hilt para inyección de dependencias
- Kotlin Coroutines y Flow para operaciones asíncronas y respuestas en streaming
- ML Kit GenAI: Prompt, Agent, Embeddings, Summarization, Proofreading, Rewriting, Image Description, Speech Recognition, Text to Speech y Speech Translation
- Gemini Nano a través de AI Core para las tareas generativas; Speech Recognition en modo Basic para dictado local

## Arquitectura de la app

La aplicación emplea una arquitectura **MVVM** orientada a estado. Cada funcionalidad mantiene su propia pantalla, `ViewModel`, estado de UI y repositorio; la navegación conecta esas pantallas desde un único `NavHost`.

```text
Usuario
   │
   ▼
Pantallas Compose ──► ViewModel ──► Repositorio ──► ML Kit GenAI ──► AICore ──► Gemini Nano
   ▲                     │                │                              │
   └──── StateFlow ◄─────┴──── resultado, errores y progreso ─────────────┘
```

| Capa | Responsabilidad | Ubicación |
| --- | --- | --- |
| Presentación | Pantallas Compose, componentes reutilizables, tema y navegación. | `feature/*/ui/` y `ui/` |
| Estado | Recibe las acciones del usuario, expone `StateFlow`, ejecuta corrutinas y adapta el progreso o los errores para la interfaz. | `feature/*/ui/*ViewModel.kt` |
| Datos/IA | Crea los clientes de ML Kit, comprueba disponibilidad, descarga componentes y solicita la inferencia. | `feature/*/data/`; utilidades compartidas en `data/genai/` |
| Plataforma | `AICore` ejecuta y administra el modelo Gemini Nano disponible en el dispositivo. | Servicio de Android |

**Flujo de una capacidad:** la pantalla envía una acción al `ViewModel`; este consulta el estado de la función en su repositorio. Si el componente está disponible, ejecuta la inferencia; si es descargable, observa el progreso antes de continuar; si no es compatible, entrega un mensaje de error a la UI. Los repositorios se cierran al finalizar el ciclo de vida de su `ViewModel` para liberar los clientes de IA.

Hilt proporciona los repositorios a los `ViewModel`, y `Navigation Compose` separa las rutas de las diez capacidades. La pantalla **Prompt** usa la API Prompt: las solicitudes de texto llegan en *streaming*, mientras que las de imagen envían `ImagePart` y `TextPart` juntos y muestran la respuesta al completarse. La pantalla independiente de descripción de imágenes sigue usando la API especializada `ImageDescriber`.

Para probar el chat multimodal, abre **Prompt**, toca el botón de imagen, elige una foto y envíala con una pregunta. También puedes enviarla sin escribir: se utilizará una instrucción breve para describirla. El chat conserva la imagen más reciente como contexto para preguntas posteriores. La descripción independiente usa [GenAI Image Description](https://developers.google.com/ml-kit/genai/image-description/android), que actualmente genera descripciones breves en inglés; las preguntas personalizadas sobre imágenes del chat usan [GenAI Prompt API](https://developers.google.com/ml-kit/genai/prompt/android/get-started).

En **Flujos agénticos**, pregunta «¿Qué funciones tiene esta app?». En Android 16 o posterior, el agente usa una AppFunction restringida a esta aplicación para consultar la lista; en Android 14 y 15 mantiene la conversación sin herramientas. El contexto permanece en memoria. En **Embeddings**, usa los textos de ejemplo o escribe dos textos y compara su similitud; se usa `TaskConfig.SemanticSimilarity` y no se almacenan los vectores. Ambas APIs son alpha/preview. Para habilitar Embeddings, actualiza Android AICore y Private Compute Services. En las opciones de desarrollador del teléfono, abre los ajustes de AICore, activa [AICore Developer Preview](https://developers.google.com/ml-kit/genai/aicore-dev-preview) y revisa las condiciones antes de aceptarlas. El [ejercicio de Embeddings](https://epanchanaf.github.io/gemini_nano_workshop/#embeddings) explica cómo comprobar el acceso y comparar dos textos. El dispositivo debe cumplir las [condiciones específicas de Embeddings](https://developers.google.com/ml-kit/genai/embedding/android). Si `getEmbeddingModels()` devuelve una lista vacía, la app todavía no puede descargar el modelo: primero debe estar disponible a través de AICore.

Para probar el dictado, abre **Reconocimiento de voz**, concede el permiso de micrófono y pulsa **Iniciar dictado**. La implementación usa `es-ES` y `MODE_BASIC` de [GenAI Speech Recognition](https://developers.google.com/ml-kit/genai/speech-recognition/android). Este modo utiliza el reconocedor tradicional del dispositivo, no Gemini Nano; el modo Advanced basado en GenAI solo está disponible en determinados equipos. La API de voz está en fase alpha y la disponibilidad del idioma depende del dispositivo.

En **Texto a voz**, escribe hasta 1 000 caracteres, elige español o inglés y pulsa **Escuchar**. La app consulta las voces disponibles, descarga la voz seleccionada si hace falta y reproduce el audio mediante [GenAI Text to Speech](https://developers.google.com/ml-kit/genai/text-to-speech/android). Requiere un dispositivo compatible y la app Speech Recognition & Synthesis actualizada.

En **Traducción de voz**, elige el sentido inglés ↔ español, concede el permiso de micrófono e inicia el dictado. La app captura PCM mono de 16 kHz y muestra la traducción que entrega [GenAI Speech Translation](https://developers.google.com/ml-kit/genai/speech-translation/android). Esta función requiere hardware compatible, la versión beta reciente de Speech Recognition & Synthesis y espacio libre para Gemini Nano V4.

Los repositorios de texto e imagen reciben una `GenAiClientFactory` por constructor. Hilt la enlaza con `MlKitGenAiClientFactory` mediante `GenAiModule`; esta implementación concentra sus llamadas a `getClient()` y las opciones de ML Kit. La fábrica no almacena clientes: cada repositorio conserva y cierra los que solicita. El repositorio de estado crea clientes temporales por consulta y los cierra al terminar. En pruebas se puede pasar otra implementación de la fábrica para sustituir los clientes sin inicializar AICore.

El contrato de errores de datos es `AiException`: distingue entrada inválida, modelo no disponible, fallo de descarga, resultado vacío y fallos de consulta o generación. Los repositorios validan las entradas y las respuestas finales, y conservan la excepción original como causa para diagnóstico. En streaming, los fragmentos vacíos son válidos; terminar sin texto útil produce `EmptyResult`. Las cancelaciones se propagan como `CancellationException`. Cada `ViewModel` usa el mismo mapeador de mensajes de UI, sin mostrar los mensajes internos del SDK. El método `prepare()` de los repositorios consulta disponibilidad y descarga cuando es necesario; si ya hay una descarga en curso, permite informar al usuario y reintentar.

Las capacidades de texto e imagen existentes exponen `Flow<AiOperationState<T>>`; el flujo ordena validación, preparación, descarga, generación y errores. Las APIs nuevas de Agent, Embeddings y voz usan sus propios estados de UI ajustados a los eventos que entrega cada SDK.

La demo muestra y aplica límites de entrada antes de la inferencia: resumen acepta artículos en inglés de al menos 400 caracteres y hasta 4 000 tokens estimados. Corrección y reescritura aceptan hasta 255 tokens, el máximo de sus APIs de ML Kit, y están configuradas para español. El texto del chat se limita a 1 024 tokens estimados para mantener los ejemplos breves; el chat además consulta el conteo y límite reales del modelo antes de generar. Tanto la descripción de imágenes como el chat ajustan las selecciones a un máximo de 2 048 píxeles por lado y 4 megapíxeles.

## Estructura del proyecto

```text
gemini-nano-workshop-main/
├── app/                              # Aplicación Android principal
│   └── src/main/
│       ├── java/com/sdkecuador/gemininano/
│       │   ├── data/genai/           # Clientes y contratos compartidos de ML Kit
│       │   ├── feature/              # Cada capacidad con ui/ y data/ propios
│       │   └── ui/                   # Navegación, componentes y tema compartidos
│       └── res/                      # Recursos, iconos y tipografías
├── gradle/                           # Version catalog y Gradle Wrapper
├── build.gradle.kts                  # Configuración de compilación raíz
└── settings.gradle.kts               # Módulos y repositorios del proyecto
```

El código ejecutable está en el módulo `app/`.

## Gemini Nano y AICore

[Gemini Nano](https://developer.android.com/ai/gemini-nano) es un modelo fundacional de Google optimizado para ejecutarse en el dispositivo. En Android se accede a él a través de **AICore**, el servicio del sistema que administra el modelo, sus actualizaciones, funciones de seguridad y el uso del hardware local.

Esta app no empaqueta un modelo propio ni se conecta directamente al modelo: utiliza las [APIs GenAI de ML Kit](https://developers.google.com/ml-kit/genai), una capa de alto nivel sobre AICore. De esta manera puede implementar tareas ya preparadas —resumen, corrección, reescritura y descripción de imágenes— además de solicitudes personalizadas mediante la API Prompt que utiliza el chat.

Una vez descargado el componente correspondiente, las entradas, la inferencia y las respuestas se procesan localmente. Esto reduce la dependencia de conectividad y evita enviar el contenido a un servidor de generación. AICore puede compartir el modelo entre aplicaciones compatibles, lo que evita copias independientes del modelo y ayuda a conservar almacenamiento.

La disponibilidad no es universal: cambia según el modelo Gemini Nano, el fabricante, el dispositivo y la API utilizada. La app consulta ese estado antes de cada acción, pero es recomendable comprobar la [compatibilidad actual de dispositivos](https://developers.google.com/ml-kit/genai#device-support) antes de probarla. Las APIs nuevas de voz están en alpha; las APIs de texto e imagen continúan en beta. Google también aplica cuotas por aplicación y permite inferencia solo cuando la app está en primer plano.

## Requisitos

- Android Studio con soporte para proyectos Kotlin/Compose y JDK 17.
- Un dispositivo Android físico compatible con Gemini Nano y AI Core para las tareas generativas. Consulta la [lista de dispositivos compatibles](https://developers.google.com/ml-kit/genai). El dictado Basic requiere Android 12 (API 31) o superior; esta app exige Android 14.
- Para texto a voz, un dispositivo admitido y Speech Recognition & Synthesis de Google actualizada. Para traducción de voz, un equipo con acelerador compatible, la beta de esa app (`versionCode` 210665810 o superior) y al menos 4 GB libres para descargar Gemini Nano V4.
- Conexión a internet durante la configuración inicial y cuando el dispositivo deba descargar los modelos.
- Android 14 (API 34) o superior; la app compila contra Android SDK Platform 37.1. `targetSdk` sigue en 36.

## Ejecutar la aplicación

1. Abre esta carpeta, `gemini-nano-workshop-main`, en Android Studio.
2. Espera a que Gradle sincronice las dependencias.
3. Conecta un dispositivo compatible, selecciónalo como destino y ejecuta la app.
4. En la pantalla principal, revisa el estado de cada capacidad y descarga el componente requerido si la app lo solicita.

En **Resumen de texto**, el botón **Cargar ejemplo** rellena una entrada de prueba; también puedes escribir o pegar tu propio artículo.

También puedes generar un APK de depuración desde la terminal:

```bash
./gradlew assembleDebug
```

El APK resultante queda en `app/build/outputs/apk/debug/`.

## Notas de uso

- Resumen está configurado para artículos en inglés; corrección y reescritura están configuradas para español.
- La disponibilidad de Gemini Nano depende del hardware, la versión de Android y de AI Core instalados en el dispositivo.
- Las funciones de IA generativa se ejecutan localmente una vez que el componente necesario está disponible en el equipo.

## Autor

**Edgardo Panchana**

- 💼 [LinkedIn](https://www.linkedin.com/in/edgardopanchana/)
- 📸 [Instagram](https://www.instagram.com/edgardopanchana/)
