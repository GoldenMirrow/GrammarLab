<div align="center">

# GrammarLab

### Explora la gramática, analiza oraciones y descubre el origen de las palabras.

[![Android](https://img.shields.io/badge/Platform-Android-3DDC84?logo=android&logoColor=white)](https://developer.android.com/)
[![Java](https://img.shields.io/badge/Language-Java-ED8B00?logo=openjdk&logoColor=white)](https://www.java.com/)
[![Gradle](https://img.shields.io/badge/Build-Gradle-02303A?logo=gradle&logoColor=white)](https://gradle.org/)
[![Gemini](https://img.shields.io/badge/AI-Gemini-8E75B2?logo=google&logoColor=white)](https://ai.google.dev/)

**GrammarLab** es una aplicación Android centrada en el estudio del lenguaje. Reúne un analizador sintáctico basado en diccionarios locales y herramientas de consulta lingüística impulsadas por la API de Google Gemini.

</div>

---

## Tabla de contenidos

- [Características](#-características)
- [Módulos de la aplicación](#-módulos-de-la-aplicación)
- [Cómo funciona](#-cómo-funciona)
- [Tecnologías](#-tecnologías)
- [Estructura del proyecto](#-estructura-del-proyecto)
- [Requisitos](#-requisitos)
- [Configuración y compilación](#-configuración-y-compilación)
- [Permisos](#-permisos)
- [Consideraciones importantes](#-consideraciones-importantes)
- [Próximas mejoras](#-próximas-mejoras)
- [Contribuciones](#-contribuciones)
- [Licencia](#-licencia)

## ✨ Características

- **Análisis sintáctico local:** separa una oración en tokens e intenta identificar su categoría gramatical mediante listas de palabras incluidas en la aplicación.
- **Clasificación gramatical:** reconoce sustantivos, verbos, adjetivos, adverbios, determinantes, pronombres, preposiciones, conjunciones e interjecciones.
- **Agrupación por sintagmas:** presenta los términos clasificados agrupados bajo etiquetas como sintagma nominal, verbal, preposicional, adjetival y adverbial.
- **Etimología y epistemología con IA:** consulta Gemini para obtener información sobre una palabra y ejemplos de uso.
- **Diccionario con IA:** solicita definición, categoría gramatical, sinónimos, antónimos y un ejemplo de uso.
- **Interfaz con tres secciones:** Principal, Epistemología y Diccionario.
- **Personalización visual:** aplica una fuente incluida en los recursos de la aplicación y utiliza animaciones sencillas para los botones de navegación.

> **Nota:** el analizador sintáctico utiliza diccionarios y reglas heurísticas; sus resultados son aproximaciones y no equivalen a un análisis lingüístico completo. Las consultas a Gemini requieren conexión a Internet y una clave de API válida.

## 🧩 Módulos de la aplicación

### 1. Principal — Análisis sintáctico

Escribe una oración para que GrammarLab:

1. Separe el texto en palabras y signos de puntuación.
2. Consulte los diccionarios locales para asignar etiquetas gramaticales.
3. Recurra a terminaciones frecuentes como apoyo cuando una palabra no aparece en las listas.
4. Muestre las palabras con etiquetas y colores.
5. Presente los términos agrupados en distintas categorías de sintagmas.

La clasificación contempla estas etiquetas internas:

| Etiqueta | Categoría |
|---|---|
| `SUST` | Sustantivo |
| `VERB` | Verbo |
| `ADJ` | Adjetivo |
| `ADV` | Adverbio |
| `DET` | Determinante |
| `PRON` | Pronombre |
| `PREP` | Preposición |
| `CONJ` | Conjunción |
| `INTJ` | Interjección |
| `NUM` | Número |
| `PUNCT` | Puntuación |

La clasificación se realiza en el dispositivo, sin necesidad de consultar Gemini.

### 2. Epistemología / Etimología

Introduce una palabra y la aplicación envía una solicitud a Gemini. El prompt de esta sección solicita una respuesta organizada en:

- Etimología.
- Epistemología.
- Ejemplos en oraciones.

### 3. Diccionario

Introduce una palabra para solicitar a Gemini una respuesta con:

- Definición.
- Categoría gramatical.
- Sinónimos.
- Antónimos.
- Ejemplo de uso.

Las respuestas se muestran dentro de la aplicación con formato HTML básico para destacar los encabezados.

## ⚙️ Cómo funciona

GrammarLab combina procesamiento local con consultas remotas:

- **Procesamiento local:** `MainActivity` carga listas JSON desde `assets`, tokeniza la oración y asigna etiquetas mediante coincidencias y reglas de terminaciones.
- **Consultas de IA:** las secciones de Etimología/Epistemología y Diccionario construyen prompts y envían solicitudes HTTP `POST` al endpoint `generateContent` de Gemini.
- **Procesamiento asíncrono:** las consultas de red se ejecutan mediante tareas `AsyncTask`, para no realizar la petición directamente en el hilo principal.
- **Presentación:** los resultados se convierten a contenido HTML básico y se muestran en vistas `TextView`.

## 🛠️ Tecnologías

| Tecnología | Uso |
|---|---|
| Java | Lógica principal de Android |
| Android SDK | Plataforma de la aplicación |
| XML | Diseño de pantallas y recursos |
| Gradle | Configuración de compilación |
| JSON | Diccionarios lingüísticos locales y cuerpos/respuestas de la API |
| Google Gemini API (`gemini-2.5-flash`) | Consultas de etimología, epistemología y diccionario |
| `HttpURLConnection` | Comunicación HTTP con Gemini |
| Android `AsyncTask` | Ejecución asíncrona de las consultas |

## 📁 Estructura del proyecto

```text
GrammarLab/
├── app/
│   ├── build.gradle
│   ├── proguard-rules.pro
│   └── src/
│       └── main/
│           ├── AndroidManifest.xml
│           ├── java/
│           │   └── com/Grammar/Lab/
│           │       ├── MainActivity.java
│           │       ├── FuenteAplicador.java
│           │       └── Anim.java
│           ├── assets/
│           │   ├── Adj.json
│           │   ├── Adv.json
│           │   ├── Conj.json
│           │   ├── Det.json
│           │   ├── Interj.json
│           │   ├── Prep.json
│           │   ├── Pron.json
│           │   ├── Punt.json
│           │   ├── Sust.json
│           │   ├── Verb.json
│           │   └── fonts/
│           │       └── font.otf
│           └── res/
│               ├── drawable-hdpi/
│               ├── drawable-mdpi/
│               ├── drawable-xhdpi/
│               ├── drawable-xxhdpi/
│               ├── layout/
│               │   └── activity_main.xml
│               └── values/
├── build.gradle
└── settings.gradle
```

### Clases principales

| Archivo | Responsabilidad |
|---|---|
| `MainActivity.java` | Controla la interfaz, carga los diccionarios, realiza el análisis sintáctico y gestiona las consultas a Gemini. |
| `FuenteAplicador.java` | Carga `fonts/font.otf` desde `assets` y aplica la tipografía a las vistas de texto. |
| `Anim.java` | Contiene las animaciones y los cambios visuales de los botones de navegación. |

## 📋 Requisitos

La configuración incluida actualmente en el proyecto declara:

- `compileSdkVersion`: **21**
- `buildToolsVersion`: **21.1.0**
- `minSdkVersion`: **14**
- `targetSdkVersion`: **29**
- `versionCode`: **1**
- `versionName`: **1.0**
- Android Gradle Plugin: **1.+**
- Repositorio Gradle configurado: **JCenter**

Esta es una configuración antigua. Para compilar el proyecto tal como está, puede ser necesario utilizar un entorno Android/Gradle compatible con esas versiones. Una actualización de Gradle, Android Gradle Plugin y SDK debería hacerse de forma coordinada.

## 🚀 Configuración y compilación

1. Clona el repositorio:

   ```bash
   git clone https://github.com/GoldenMirrow/GrammarLab.git
   cd GrammarLab
   ```

2. Abre el proyecto desde Android Studio.

3. Revisa la configuración de Gradle y asegúrate de contar con las herramientas del SDK que declara el proyecto.

4. Configura de forma segura la clave de Gemini antes de utilizar las secciones que consultan IA. **No publiques claves en el repositorio ni las incluyas en commits.** Consulta [Consideraciones importantes](#-consideraciones-importantes).

5. Sincroniza Gradle y ejecuta la configuración `app` en un dispositivo o emulador compatible.

> El análisis sintáctico local no necesita una clave de Gemini. La conexión a Internet sí es necesaria para las consultas de IA.

## 🔐 Permisos

El manifiesto declara:

```xml
<uses-permission android:name="android.permission.INTERNET" />
```

Este permiso permite realizar las solicitudes HTTP a la API de Gemini.

## ⚠️ Consideraciones importantes

- **Protección de la API key:** la versión del código revisada contiene una clave de Gemini escrita directamente en `MainActivity.java`. Si esa versión llegó a publicarse, considera la clave expuesta: revócala o rótala desde el proveedor y evita volver a incluir secretos en el código. Para una aplicación distribuida, lo recomendable es mediar las llamadas desde un backend propio; una clave incluida en una app cliente puede extraerse.
- **Dependencia de Internet:** las funciones de Etimología/Epistemología y Diccionario necesitan acceso a la API de Gemini. El analizador local puede funcionar sin conexión.
- **Resultados heurísticos:** las categorías gramaticales se infieren con listas y terminaciones; pueden existir ambigüedades y clasificaciones incorrectas según el contexto.
- **Compatibilidad:** el proyecto usa herramientas Android antiguas (`compileSdkVersion 21`, Android Gradle Plugin `1.+` y JCenter). Conviene modernizar la configuración antes de mantener o distribuir la aplicación.
- **Validación de datos:** revisa los archivos JSON de los diccionarios antes de ampliar sus listas, para asegurar que todos tengan formato válido.

## 🗺️ Próximas mejoras

Estas son ideas para futuras versiones, no funciones que se den por implementadas:

- [ ] Actualizar Gradle, Android Gradle Plugin y SDK a versiones compatibles y mantenidas.
- [ ] Retirar la clave de API del código fuente y gestionar las credenciales de forma segura.
- [ ] Mejorar el análisis sintáctico para considerar el contexto y las relaciones entre palabras.
- [ ] Añadir manejo de errores más claro para fallos de red y respuestas de la API.
- [ ] Incorporar indicadores de carga y controles para evitar solicitudes repetidas.
- [ ] Validar automáticamente los archivos JSON durante el desarrollo.
- [ ] Añadir pruebas unitarias para la tokenización y clasificación gramatical.

## 🤝 Contribuciones

¡Las contribuciones son bienvenidas!

1. Haz un fork del repositorio.
2. Crea una rama para tu cambio:

   ```bash
   git checkout -b feature/mi-mejora
   ```

3. Realiza tus cambios y añade pruebas cuando corresponda.
4. Comprueba que el proyecto compila y que las funciones modificadas se comportan correctamente.
5. Envía un Pull Request describiendo el cambio.

Si encuentras un error, puedes abrir un [Issue](https://github.com/GoldenMirrow/GrammarLab/issues) con los pasos para reproducirlo.

## 📄 Licencia

Licencia MIT

---

<div align="center">

Desarrollado con Java y Android.

**GrammarLab — entiende la estructura, explora el significado.**

[Repositorio](https://github.com/GoldenMirrow/GrammarLab) · [Reportar un problema](https://github.com/GoldenMirrow/GrammarLab/issues)

</div>
