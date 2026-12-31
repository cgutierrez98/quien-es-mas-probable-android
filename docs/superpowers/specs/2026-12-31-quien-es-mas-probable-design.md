# Diseño: Quién es más probable que (Android)

**Fecha:** 2026-12-31  
**Estado:** Pendiente de aprobación  
**Tamaño:** Proyecto completo (app Android nativa de un solo módulo)

## Intención y propósito
Crear un juego de fiesta **pulido, rápido y profesional** de *«¿Quién es más probable que…?»* para Android, diseñado específicamente para el formato de reunión en persona donde **una persona sostiene el móvil y lee las tarjetas en voz alta**. Todo funciona 100 % offline, sin cuentas, sin publicidad y sin pasos de configuración previos.

## Objetivos
- Apertura instantánea y cero fricción: elegir un mazo (o mezclar varios) y empezar a leer en un toque.
- Estética moderna y cuidada: modo oscuro por defecto, degradados distintos por categoría, tipografía grande de alto contraste legible a un brazo de distancia y animaciones de tarjetas físicas fluidas.
- Contenido rico y variado en español natural (cientos de frases originales repartidas en 7 mazos, sin relleno repetitivo).
- Sensación táctil profesional: gestos de deslizamiento con rotación y retroceso, vibración háptica y sonidos sintetizados sutiles (desactivables).
- Utilidad duradera: sin repeticiones hasta agotar el mazo, favoritos guardados en local y creación de frases personalizadas.

## No objetivos
- Sin multijugador online, cuentas de usuario, sincronización en la nube ni backend.
- Sin registro de nombres de jugadores, votaciones ni marcador/podio (modo *solo tarjetas*).
- Sin anuncios, compras integradas ni dependencias de red.

## Anti-objetivos (qué haría fallar el diseño)
- Frases genéricas, repetitivas o con errores ortográficos.
- Pantallas recargadas o pasos obligatorios que frenen el ritmo de la fiesta.
- Animaciones bruscas o gestos que no respondan bien al pulgar.
- Texto pequeño o de bajo contraste difícil de leer con poca luz.

## Enfoques considerados
1. **Kotlin + Jetpack Compose + Material 3 (elegido):** nativo puro para Android. Permite animaciones físicas de tarjetas de primera, hápticos nativos, APK ligero y apertura directa en Android Studio con el SDK local instalado.
2. **Flutter:** solo compensaría si hubiera un objetivo inmediato de publicar en iOS; añade herramientas y peso innecesarios para este proyecto centrado en Android.
3. **Web/HTML en WebView:** más rápido de prototipar, pero se siente menos fluido en gestos, transiciones y respuesta táctil.

## Restricciones técnicas
- **Plataforma:** Android nativo (minSdk 26, targetSdk 35/36, Kotlin + Jetpack Compose + Material 3).
- **Entorno local detectado:** Android SDK instalado con plataformas hasta `android-37.0` y build-tools `35.0.0`, `36.0.0`, `37.0.0`. (El JDK para Gradle se fijará al JBR de Android Studio o una versión compatible con AGP.)
- **Arquitectura:** MVVM unidireccional ligera (`ViewModel` + `StateFlow`), persistencia local con `SharedPreferences` / DataStore o JSON local sin sobrecargar con Room si no hace falta (para favoritos, ajustes, historial de cartas vistas y frases personalizadas).

## Diseño funcional

### 1. Mazos / Categorías (7 + Mezcla)
Cada mazo tiene color de acento, degradado oscuro propio, icono vectorizado y descripción corta:
1. **Clásico** — preguntas divertidas y universales para cualquier grupo.
2. **Fiesta** — anécdotas, noches locas y situaciones de salida.
3. **Picante +18** — atrevidas, salseo y verdades incómodas (con etiqueta visual +18).
4. **Parejas** — convivencia, celos, manías y romance con humor.
5. **Familia** — apto para todos los públicos, cenas familiares y sobremesa.
6. **Locura** — escenarios absurdos, supervivencia y situaciones imposibles.
7. **Trabajo y estudio** — oficina, clase, exámenes, procrastinación y jefes.

Además:
- **Modo Mezcla:** permite activar/desactivar varios mazos a la vez y jugar con todo combinado.
- **Mis frases / Favoritos:** acceso directo para jugar solo con las frases guardadas como favoritas o creadas por el usuario.

### 2. Pantallas y flujo
1. **Inicio (Selector de mazos):**
   - Cabecera limpia con título del juego, botón de ajustes rápidos (sonido, vibración, confirmación +18) y acceso a *Mis frases* / *Favoritos*.
   - Cuadrícula de mazos con tarjetas con degradado, icono, número de frases y progreso (ej. `12 / 40`).
   - Botón flotante o inferior para **Mezclar mazos** (selección múltiple).
   - Al tocar un mazo, arranca la partida al instante.
2. **Partida (Tarjetas):**
   - Fondo inmersivo con el degradado del mazo actual y brillo sutil.
   - Barra superior mínima: botón atrás, insignia del mazo actual, contador de progreso (`12 / 40`), botón de silencio rápido y menú de mazo (reiniciar mazo / activar cuenta atrás).
   - **Pila de tarjetas central:** la tarjeta actual arriba con efecto de profundidad respecto a las 2 siguientes. Texto grande, centrado y equilibrado (`¿Quién es más probable que…?`).
   - **Gestos:** deslizar a izquierda o derecha lanza la tarjeta con física de resorte y rotación suave; tocar en la tarjeta o el botón *Siguiente* también avanza.
   - **Barra inferior táctil:**
     - *Anterior* (deshacer y volver a la última tarjeta vista).
     - *Cuenta atrás* (3, 2, 1… ¡A señalar! con anillo animado, pulso háptico en cada número y tono breve al llegar a 0).
     - *Favorito* (corazón con micro-animación de escala y guardado instantáneo).
     - *Siguiente* (botón principal de avance rápido con una mano).
   - **Fin de mazo:** tarjeta celebratoria con opción de *Barajar y repetir* o *Elegir otro mazo*.
3. **Mis frases y Favoritos:**
   - Pestañas *Favoritos* y *Mis frases*.
   - Botón para añadir frase nueva (elige o escribe solo la continuación de *«¿Quién es más probable que…?»* y asigna un mazo).
   - Editar o eliminar frases propias, quitar favoritos y botón *Jugar con esta lista*.
4. **Ajustes (modal/hoja inferior):**
   - Activar/desactivar vibración háptica.
   - Activar/desactivar sonidos de efecto (sintetizados vía `ToneGenerator`/`AudioTrack` para cero assets externos problemáticos y sonido limpio).
   - Activar/desactivar mazo *Picante +18*.
   - Opción de mostrar barra de cuenta atrás automática o solo bajo demanda.
   - Restablecer progreso de mazos vistos.

### 3. Datos y contenido
- Al menos **300+ frases originales en español** bien redactadas y sin duplicados (~45 frases por mazo en los 7 mazos).
- Motor de barajado sin repeticiones por mazo: persiste los IDs ya vistos en la sesión/almacenamiento local hasta agotar el mazo, momento en el que permite reiniciar y volver a barajar.

### 4. Decisiones técnicas propias (a criterio del implementador)
- Generación de sonidos ligeros con código nativo (`AudioTrack` / ondas suaves sintetizadas) o efectos hápticos graduados de Android para que el APK sea autónomo y no dependa de licencias de audio externas.
- `DataStore Preferences` (o `SharedPreferences` + JSON con `org.json` / `kotlinx.serialization`) para guardar progreso, favoritos, frases personalizadas y preferencias sin añadir complejidad de base de datos relacional.
- Gradle Wrapper estándar con Kotlin Compose Compiler plugin compatible con el Android Studio/SDK local.
- Pruebas unitarias para el motor de barajado, progreso sin repeticiones, mezcla de mazos y gestión de favoritos/frases propias.
- Verificación de compilación real (`./gradlew assembleDebug testDebugUnitTest`).
