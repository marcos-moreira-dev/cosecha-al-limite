# Onboarding — Cosecha al Límite v1.1.0

Guía para una persona que llega al repositorio por primera vez. El objetivo es entenderlo y ejecutarlo en pocos minutos; este proyecto es pequeño a propósito.

## 1. Requisitos

- **JDK 21** (desarrollado con Eclipse Temurin 21).
- **Apache Maven** disponible como `mvn`.
- Windows para los scripts `.ps1` incluidos (los comandos Maven también funcionan en otros sistemas).
- No hace falta instalar JavaFX por separado: Maven lo resuelve como dependencia. Las fuentes, imágenes y audio ya están en `src/main/resources`.

Comprueba el entorno:

```powershell
java -version
mvn -version
```

## 2. Ejecutar y verificar

Desde la raíz del proyecto, en PowerShell:

```powershell
./scripts/verificar.ps1   # ejecuta mvn test; no abre ventanas
./scripts/ejecutar.ps1    # abre el juego con mvn javafx:run
./scripts/empaquetar-instalador.ps1  # genera el instalador Windows en target/publicacion
```

Comandos manuales equivalentes:

```powershell
mvn test
mvn javafx:run
```

Las pruebas deben terminar en verde sin levantar el toolkit de JavaFX. La suite de v1.1.0 tiene 52 pruebas de dominio, aplicación e infraestructura de tiempo.

## 2.1 Instalar la versión publicada en Windows

El instalador se publica como activo de la release de GitHub en [`../../README.md`](../../README.md) o en la página de releases del repositorio. El archivo se llama `CosechaAlLimite-Setup-1.1.0.exe` y su huella se publica en `SHA256SUMS.txt`.

- **Sistema:** Windows 10/11 de 64 bits. No requiere JDK ni Maven: el instalador incluye un runtime Java 21 reducido.
- **Instalación:** por usuario, sin permisos de administrador. Permite elegir carpeta y crea accesos directos en el menú Inicio y en el escritorio.
- **Firma:** el instalador no está firmado con un certificado comercial de código; Windows puede mostrar una advertencia de editor desconocido. Comprobar la huella SHA-256 publicada es una buena práctica antes de ejecutarlo.
- **Desinstalación:** desde Configuración → Aplicaciones de Windows, buscando «Cosecha al Limite».

Para generar el instalador localmente se necesita JDK 21 con `jpackage`/`jlink`, Maven y WiX Toolset 3.x (`candle` y `light` en `PATH`). El script compila, pasa las pruebas, construye el JAR autocontenido, crea el `.exe` con `jpackage` y escribe el SHA-256 en `target/publicacion/`.

## 3. Qué hay en la raíz

| Ruta | Para qué sirve |
|---|---|
| `pom.xml` | Java 21, JavaFX 21, JUnit 5, compilador y plugins de ejecución/pruebas |
| `src/main/java` | Código de producción organizado en dominio, aplicación, infraestructura y presentación |
| `src/main/resources` | CSS, fuentes locales, imágenes y audio |
| `src/test/java` | Pruebas JUnit de dominio y aplicación |
| `scripts/` | Atajos reproducibles para verificar, ejecutar y empaquetar el instalador en Windows |
| `docs/dominio/` | Especificación de dominio versionada, su changelog y PDF derivado |
| `docs/arquitectura/` | Explicación de capas, patrones, estructuras, tiempo y configuración |
| `docs/operacion/` | Este onboarding |
| `docs/assets/` | Logo e icono originales del proyecto, retrato del autor y captura real del juego usados en el README |
| `AGENTS.md` | Reglas obligatorias para asistentes de IA que trabajen en el repositorio |
| `.editorconfig`, `.gitattributes`, `.gitignore` | Convenciones de edición, finales de línea LF y recursos binarios |

## 4. Ruta de lectura recomendada

1. **`docs/dominio/DOMINIO.md`** o su PDF. Responde qué es el juego y qué reglas no deben romperse.
2. **`dominio/Manzana.java`**, `Partida.java`, `ReglasPartida.java`, `EventoJuego.java`. Ahí están las reglas sin tecnología alrededor.
3. **`aplicacion/ServicioSimulacionArbol.java`**. Ahí se ve cómo se coordinan casos de uso, tiempo, clima, `HashMap` y `PriorityQueue` con eliminación perezosa.
4. **`infraestructura/`**. Adaptadores de reloj, recursos, audio y preferencias.
5. **`presentacion/`** y `juego.css`. Composición JavaFX, animaciones, HUD, overlays y textos para el jugador.

Cada clase con reglas o decisiones no obvias incluye comentarios breves que explican el porqué y citan invariantes o casos de uso cuando corresponde.

## 5. Reglas que se ven al jugar

- Verde: **+2 puntos**. Madura: **+10 puntos**.
- Una manzana tarda **2 segundos** en madurar y **6 segundos** en caer desde que aparece.
- Aparece una nueva manzana cada **950 ms**.
- Se gana al alcanzar **500 puntos**.
- Se pierde al llegar a **5 caídas** o al agotar **120 segundos** sin alcanzar la meta.
- La lluvia aparece aleatoriamente con **8 % de probabilidad de cambio de clima por cada manzana nueva**. Mientras llueve, o al empezar a llover, las manzanas afectadas caen **600 ms antes**. No cambia la maduración ni el puntaje.

Toda cifra anterior se puede cambiar en un solo lugar normativo (`ReglasPartida.normal()`) y debe reflejarse en `DOMINIO.md` y las pruebas.

## 6. Controles

| Entrada | Acción |
|---|---|
| Clic en manzana | Intentar cosecharla |
| `P` o `Esc` | Pausar / reanudar |
| `M` | Silenciar / activar audio |
| `F1` | Abrir o cerrar ayuda |
| `Ctrl+N` | Nueva partida |
| `Ctrl+,` | Configuración |
| `Ctrl+Q` | Salir |

## 7. Configuración

- **Reglas de partida:** puntos para ganar, máximo de caídas y probabilidad de cambio de clima por manzana. Los cambios se guardan para la **siguiente** partida; la activa conserva su snapshot.
- **Audio y efectos:** volúmenes de música, efectos y ambiente, silencio total y densidad de gotas de lluvia. Se aplican en caliente y se recuerdan entre ejecuciones mediante `java.util.prefs.Preferences`.
- La música alterna automáticamente entre sus pistas; el jugador no elige canción.

## 8. Verificación manual sugerida

1. Iniciar el juego: portada, fuentes y botones legibles; acento de pestañas sin rectángulo naranja.
2. Abrir «Cómo jugar» y comprobar que las cifras coinciden con la especificación.
3. Esperar unos segundos en la portada, iniciar una partida: el HUD debe comenzar en `2:00`, no con tiempo descontado por la espera; luego `0 / 500`, `0 / 5`, clima y manzanas pasando de verde a roja.
4. Cosechar una verde y una roja: suman +2 y +10 respectivamente; los puntos y la barra avanzan.
5. Dejar caer cinco manzanas: derrota por límite de caídas; la pantalla final muestra derrota y puntaje.
6. Alcanzar 500 puntos: victoria inmediata; la pantalla final muestra victoria y puntaje.
7. Configurar una meta baja para probar la derrota por tiempo: a los 120 s sin meta aparece derrota por tiempo agotado.
8. Pausar: el tiempo del HUD se congela y no caen manzanas; reanudar continúa.
9. Esperar lluvia o subir temporalmente la probabilidad de cambio climático: el cielo se oscurece, suena el ambiente y las manzanas caen antes.
10. «Acerca de»: abrir desde **Ayuda → Acerca de** y comprobar que aparecen el retrato, la semblanza de Marcos, la presentación del proyecto y la versión 1.1.0. No deben aparecer nombres de la empresa, tecnologías ni detalles de implementación.
11. Cerrar y reabrir: los volúmenes y la densidad de lluvia se conservan; las reglas vuelven a los valores normales predeterminados.

## 9. Documentación y PDF

- La **fuente de verdad** es Markdown versionado bajo `docs/`.
- El PDF de dominio es un **derivado de distribución** para lectura humana; vive en `docs/dominio/DOMINIO-v1.0.1.pdf` y no se edita a mano.
- Si se cambia el significado del dominio, primero se aprueba y actualiza `DOMINIO.md`, se registra en `CHANGELOG-DOMINIO.md`, se ajustan código y pruebas, y se regenera el PDF.

## 10. Reglas para contribuir

- Leer `AGENTS.md` antes de modificar cualquier archivo.
- Mantener `dominio` libre de JavaFX, E/S y reloj del sistema.
- Añadir una prueba por cada regla nueva o corregida; no depender de `Thread.sleep` para probar tiempo.
- No agregar dependencias ni patrones sin justificar el problema concreto que resuelven.
- Los textos visibles para el jugador no deben mencionar estructuras de datos, frameworks ni capas.
- No cambiar documentos canónicos del dominio sin autorización explícita de Marcos.
