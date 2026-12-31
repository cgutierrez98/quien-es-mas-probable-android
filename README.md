# ¿Quién es más probable que…? (Android)

Juego de fiesta nativo para Android (**Kotlin + Jetpack Compose + Material 3**) pensado para el formato clásico de reunión: **una persona sostiene el móvil y lee las tarjetas en voz alta**.

100 % offline, sin cuentas, sin publicidad y sin configuraciones previas.

## 📲 Descargar APK

Puedes descargar la última versión lista para instalar desde la sección [**Releases**](../../releases/latest).

1. Descarga el archivo `quien-es-mas-probable-vX.Y.Z.apk` en tu Android.
2. Ábrelo y acepta instalar la app (si Android lo pide, permite la instalación desde tu navegador o gestor de archivos).

## ✨ Características

- **7 mazos temáticos (900 frases originales en español):**
  - 🎯 **Clásico** (120 frases)
  - 🎉 **Fiesta** (120 frases)
  - 🔥 **Picante +18** (180 frases — activable/ocultable desde Ajustes)
  - 💘 **Parejas** (120 frases)
  - 🏡 **Familia** (120 frases)
  - 🤯 **Locura** (120 frases)
  - 💼 **Curro y clase** (120 frases)
- **Modo Mezcla:** combina varios mazos en una sola partida.
- **Experiencia de tarjeta pulida:** gestos de deslizamiento con física real, pila visual de tarjetas, botón para volver a la anterior y tipografía grande para leer en voz alta.
- **Cuenta atrás integrada (3, 2, 1… ¡A señalar!):** anillo animado con vibración y tonos sintetizados sutiles (manual o automática en cada carta).
- **Sin repeticiones:** el progreso de cada mazo se guarda en local hasta agotarlo.
- **Favoritas y frases propias:** guarda tus tarjetas preferidas y crea/edita tus propias bromas internas.
- **Autoactualización desde GitHub:** comprueba automáticamente si hay una nueva versión en GitHub Releases, muestra las notas y descarga/instala el APK desde la propia app (también disponible manualmente en **Ajustes → Buscar actualizaciones**).

## 🛠️ Compilar en local

Requisitos:
- Android Studio (con Android SDK 36)
- JDK 17

```bash
./gradlew testDebugUnitTest assembleDebug
```

## 🚀 Releases automáticas (GitHub Actions)

El workflow [`.github/workflows/release.yml`](.github/workflows/release.yml) ejecuta los tests unitarios y compila el APK de release en cada `push`/`PR`. Al subir un tag `v*` (por ejemplo `v1.0.0`), publica automáticamente una nueva **Release** en GitHub con el APK listo para descargar.
