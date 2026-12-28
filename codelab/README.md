# Codelab de Gemini Nano con ML Kit · 1.1

[Abre el taller en GitHub Pages](https://epanchanaf.github.io/gemini_nano_workshop/) o abre `index.html` directamente en un navegador. Mantén `guide.css` y `technical-guide.js` en la misma carpeta. El sitio es estático y no requiere compilación.

Los 18 pasos incluyen la comprobación del dispositivo y diez prácticas de la app. La [lista de verificación](https://epanchanaf.github.io/gemini_nano_workshop/#test) permite volver a cada ejercicio. Las marcas se guardan en el navegador cuando admite almacenamiento local. El progreso de la edición anterior se conserva por separado.

## Mantenimiento

- Edita el contenido en `index.html`. Cada sección usa un identificador estable para los enlaces y un título corto en `data-title`. El índice, los números y los botones se generan en ese orden.
- Mantén los identificadores de cada práctica y su casilla de la lista sincronizados mediante `data-complete`. Comprueba que marcar, desmarcar y recargar preserven el resultado.
- Al cambiar la app, contrasta las dependencias con `app/build.gradle.kts`, los destinos con `Feature.kt` y los fragmentos con el archivo enlazado. Prueba el índice móvil y las rutas directas.
- El flujo `deploy-codelab.yml` publica la carpeta en GitHub Pages tras subir cambios de `codelab/` a `master`.
