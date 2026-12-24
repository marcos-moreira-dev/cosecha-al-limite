<div align="center">
  <img src="docs/assets/logo-cosecha-al-limite.png" alt="Cosecha al Límite — Juego de reflejos · Proyecto personal de Marcos Moreira" width="760">
</div>

<h3 align="center">Reflejos puros, reglas claras y una arquitectura para estudiar.</h3>

<p align="center">
  Juego educativo de reflejos en <strong>Java 21 + JavaFX 21</strong>, construido para estudiar
  dominio rico, eventos, pruebas y decisiones justificadas sobre estructuras de datos.
</p>

<p align="center">
  <img alt="Java 21" src="https://img.shields.io/badge/Java-21-E76F00?style=flat-square">
  <img alt="JavaFX 21.0.4" src="https://img.shields.io/badge/JavaFX-21.0.4-2F5D45?style=flat-square">
  <img alt="JUnit 5.10.2" src="https://img.shields.io/badge/JUnit-5.10.2-25A162?style=flat-square">
  <img alt="52 pruebas en verde" src="https://img.shields.io/badge/pruebas-52%20en%20verde-2E8B57?style=flat-square">
  <img alt="Dominio v1.0.1" src="https://img.shields.io/badge/dominio-v1.0.1-E2A02E?style=flat-square&amp;labelColor=1E3326">
  <img alt="Versión 1.1.0" src="https://img.shields.io/badge/versi%C3%B3n-1.1.0-1E3326?style=flat-square">
</p>

<p align="center">
  <img src="docs/assets/captura-juego.png" alt="Captura real de Cosecha al Límite: partida en curso con 32 puntos, manzanas maduras y verdes bajo un cielo soleado" width="920">
</p>

<p align="center">
  <sub>Captura real de la escena JavaFX durante una partida: 32 puntos, clima soleado, manzanas en distintos estados de madurez y HUD de tiempo.</sub>
</p>

## Un juego pequeño, un sistema completo para estudiar

Cosecha al Límite es deliberadamente breve: aparece una manzana cada 950 ms, madura en 2 segundos y cae a los 6. El jugador elige entre **asegurar pocos puntos** cosechándola verde o **arriesgarse a esperar** el rojo por más puntaje. La lluvia aparece al azar y acorta el margen de reacción.

Detrás de esa mecánica simple hay un ejemplo completo de ingeniería de software que puede leerse de principio a fin:

- **Reglas sin fugas.** El puntaje, el clima, la victoria, la derrota y el tiempo se deciden en dominio y aplicación. La interfaz solo traduce eventos y gestos.
- **Valor real de las estructuras.** Un `HashMap<UUID, Manzana>` resuelve la cosecha por identidad y una `PriorityQueue` programa **maduración y caída**. Las entradas obsoletas se descartan perezosamente en lugar de recorrer o reordenar la cola.
- **Tiempo controlado.** `RelojDePartida` inicia en cero para cada juego, excluye las pausas y entrega el tiempo de juego; el dominio recibe `ahoraMs` como dato. Las pruebas no esperan ni usan el reloj real.
- **Azar inyectable.** La única tirada de clima ocurre en aplicación y puede sustituirse en pruebas para obtener resultados deterministas.
- **Eventos en vez de acoplamiento.** `EventoJuego` es una interfaz sellada con records inmutables; la presentación reacciona sin que el dominio conozca JavaFX.
- **Documentación gobernada.** La Especificación de Dominio v1.0.1 es la fuente de verdad y tiene changelog propio. Incluye una versión PDF de 8 páginas para lectura humana.
- **Cero sobreingeniería.** Sin contenedor de dependencias, sin base de datos, sin patrones decorativos. Cada pieza resuelve un problema concreto del juego.

## Reglas que están en el dominio

| Elemento | Regla v1.0.1 |
|---|---|
| **Manzana verde** | +2 puntos si se cosecha antes de madurar. |
| **Manzana madura** | +10 puntos. Una manzana aparece verde y madura a los 2 segundos. |
| **Caída** | A los 6 segundos desde la aparición, si nadie la cosechó. La lluvia puede adelantarla. |
| **Aparición** | Cada 950 ms. La dificultad es estática durante toda la partida. |
| **Victoria** | Alcanzar 500 puntos. |
| **Derrota** | Al quinto descuido o al agotarse 120 segundos sin alcanzar la meta. |
| **Lluvia** | Cada manzana nueva da 8 % de probabilidad de alternar el clima. Al llover, las manzanas afectadas caen 600 ms antes. No altera maduración ni puntaje. |
| **Final** | La pantalla final muestra únicamente resultado, motivo en lenguaje natural y puntaje. |

La configuración permite preparar meta, máximo de caídas y probabilidad de cambio climático para la **siguiente** partida. La partida activa conserva su snapshot de reglas.

## Controles

| Entrada | Acción |
|---|---|
| Clic en manzana | Intentar cosecharla |
| `P` / `Esc` | Pausar o reanudar |
| `M` | Silenciar o activar audio |
| `F1` | Abrir o cerrar la ayuda |
| `Ctrl+N` | Nueva partida |
| `Ctrl+,` | Configuración |
| `Ctrl+Q` | Salir |

La música de fondo alterna automáticamente entre sus pistas; la persona que juega controla volúmenes, silencio y densidad visual de la lluvia.

## Arquitectura por capas

```text
com.mmdev.cosecha
├── MainApp                  punto de entrada JavaFX y composición manual
├── dominio                  reglas puras, sin javafx.*
├── aplicacion               casos de uso y coordinación del tiempo y las colecciones
├── infraestructura          reloj, audio, recursos y preferencias locales
└── presentacion             JavaFX: vistas, controlador y componentes visuales
```

| Capa | Responsabilidad | Piezas para empezar a leer |
|---|---|---|
| **Dominio** | Qué es una manzana, una partida, una regla, un evento y una transición válida | [`Manzana`](src/main/java/com/mmdev/cosecha/dominio/Manzana.java) · [`Partida`](src/main/java/com/mmdev/cosecha/dominio/Partida.java) · [`ReglasPartida`](src/main/java/com/mmdev/cosecha/dominio/ReglasPartida.java) · [`EventoJuego`](src/main/java/com/mmdev/cosecha/dominio/EventoJuego.java) |
| **Aplicación** | Orquestar CU-01…CU-07, programar vencimientos y sortear el clima | [`ServicioSimulacionArbol`](src/main/java/com/mmdev/cosecha/aplicacion/ServicioSimulacionArbol.java) · [`FabricaPartida`](src/main/java/com/mmdev/cosecha/aplicacion/FabricaPartida.java) |
| **Infraestructura** | Medir el tiempo de juego con inicio y pausas, aislar JavaFX Media y persistir preferencias | [`RelojDePartida`](src/main/java/com/mmdev/cosecha/infraestructura/RelojDePartida.java) · [`ReproductorAudioFX`](src/main/java/com/mmdev/cosecha/infraestructura/ReproductorAudioFX.java) · [`RepositorioPreferencias`](src/main/java/com/mmdev/cosecha/infraestructura/RepositorioPreferencias.java) |
| **Presentación** | Traducir gestos y fotogramas a casos de uso, y eventos de dominio a UI/audio | [`ControladorJuegoFX`](src/main/java/com/mmdev/cosecha/presentacion/ControladorJuegoFX.java) · [`TableroArbolView`](src/main/java/com/mmdev/cosecha/presentacion/TableroArbolView.java) · [`HudOverlayView`](src/main/java/com/mmdev/cosecha/presentacion/HudOverlayView.java) |

El controlador JavaFX traduce gestos y fotogramas; `ServicioSimulacionArbol` coordina los casos de uso y el dominio permanece puro. El estado de una partida vive en memoria y no se persiste; `RepositorioPreferencias` solo guarda ajustes personales. El reloj de partida inicia en cero para cada juego y excluye las pausas. El análisis completo de responsabilidades, tiempo, configuración y costo de cada estructura está en [ARQUITECTURA.md](docs/arquitectura/ARQUITECTURA.md).

## Documentación

| Documento | Qué contiene |
|---|---|
| [**Especificación de Dominio — PDF v1.0.1**](docs/dominio/DOMINIO-v1.0.1.pdf) | Documento ilustrado de 8 páginas: reglas, invariantes, estados, casos de uso y eventos. |
| [Especificación de Dominio — Markdown](docs/dominio/DOMINIO.md) | Fuente de verdad versionada de la que deriva el PDF. |
| [Changelog del Dominio](docs/dominio/CHANGELOG-DOMINIO.md) | Evolución semántica independiente de la versión del software. |
| [Arquitectura e Infraestructura](docs/arquitectura/ARQUITECTURA.md) | Responsabilidades por capa, patrones, estructuras, tiempo de juego, configuración y empaquetado. |
| [Onboarding](docs/operacion/ONBOARDING.md) | Entorno, scripts, mapa del repositorio, ruta de lectura recomendada y verificación manual. |
| [Reglas para agentes](AGENTS.md) | Límites y convenciones obligatorias para futuras intervenciones asistidas por IA. |

El Markdown es la fuente de verdad. El PDF es un derivado de distribución y no se edita a mano. Los recursos visuales del proyecto están en [`docs/assets`](docs/assets).

## Instalar en Windows

La versión publicada incluye un **instalador para Windows 10/11 de 64 bits** en [GitHub Releases](https://github.com/marcos-moreira-dev/cosecha-al-limite/releases/latest):

**[Descargar CosechaAlLimite-Setup-1.1.0.exe](https://github.com/marcos-moreira-dev/cosecha-al-limite/releases/download/v1.1.0/CosechaAlLimite-Setup-1.1.0.exe)**

- Incluye el runtime Java 21 necesario: **no hace falta instalar JDK ni Maven para jugar**.
- Se instala por usuario, sin permisos de administrador; permite elegir carpeta y crea accesos directos en Inicio y en el escritorio.
- Se desinstala desde Configuración → Aplicaciones de Windows.
- El ejecutable no está firmado con un certificado comercial: Windows puede avisar que el editor es desconocido. La release publica `SHA256SUMS.txt` para verificar la descarga.
- SHA-256 de este instalador: `1f1ba62e4c5f2e8b4e30d924f8d8d06c7f4b9e2b6e36d5850123fc8f69521d73`.

Solo se necesita conexión a Internet para descargarlo. El juego funciona sin conexión y no envía datos.

## Ejecutar localmente

**Requisitos:** JDK 21 y Maven. JavaFX 21.0.4 se resuelve desde Maven; las fuentes, imágenes y audio ya están en el repositorio.

```powershell
git clone https://github.com/marcos-moreira-dev/cosecha-al-limite.git
cd cosecha-al-limite

./scripts/verificar.ps1             # mvn test: 52 pruebas sin abrir ventanas
./scripts/ejecutar.ps1              # mvn javafx:run: abre el juego
./scripts/empaquetar-instalador.ps1 # compila y genera el instalador Windows
```

Los scripts son atajos para Windows PowerShell. En cualquier sistema con Maven también funcionan directamente:

```bash
mvn test
mvn javafx:run
```

## Recursos y verificación

- **Tipografías locales:** Baloo 2 ExtraBold, Nunito Medium y Nunito Bold.
- **Imágenes:** árbol, pastizal, cielos y manzana base. La maduración se interpola en 21 tonos, preservando hoja y tallo.
- **Audio:** dos pistas de fondo, ambientes de viento y lluvia, y efectos de interfaz, caída, victoria y derrota.
- **Pruebas:** 52 pruebas JUnit 5 de dominio, aplicación e infraestructura de tiempo, sin arrancar JavaFX ni usar esperas reales.
- **Compilación:** `maven.compiler.release=21`, UTF-8, Maven limpio.
- **Distribución:** JAR autocontenido e instalador Windows generado con `jpackage` y WiX Toolset; el script de empaquetado y su huella están en el repositorio.
- **Recursos visuales:** logo original del proyecto, retrato de Marcos Moreira, captura de la sección «Acerca de» y captura real de la escena JavaFX; todos viven en [`docs/assets`](docs/assets).

## Sobre el autor

<img src="docs/assets/marcos-moreira.jpg" alt="Retrato de Marcos Moreira" width="210" align="right">

**Marcos Alejandro Moreira Merino** es desarrollador de software. Trabaja con Java, Python, TypeScript y desarrollo web, y disfruta convertir ideas en productos claros, útiles y bien cuidados.

**Cosecha al Límite** es su proyecto personal: una idea sencilla llevada hasta una experiencia completa, con reglas fáciles de entender, una interfaz cuidada y documentación abierta para estudiar cómo está hecha. La misma presentación está disponible dentro del juego, en **Ayuda → Acerca de**.

<sub>Guayaquil, Ecuador · GitHub: [@marcos-moreira-dev](https://github.com/marcos-moreira-dev)</sub>

<br clear="right">

<p align="center">
  <img src="docs/assets/captura-acerca-de.png" alt="Sección Acerca de: retrato y semblanza de Marcos Moreira y presentación de Cosecha al Límite" width="760">
</p>

## Estado de la versión

**v1.1.0 — identidad personal y «Acerca de».** Estrena una sección «Acerca de» con retrato, semblanza de Marcos y presentación del proyecto. Retira la marca empresarial del juego, del logo, del README y del instalador. Mantiene intactas las reglas de Dominio v1.0.1 y las 52 pruebas. Los cambios futuros deben seguir [AGENTS.md](AGENTS.md): preservar las invariantes, actualizar documentación y pruebas, reutilizar componentes existentes y no añadir complejidad sin justificarla.

<div align="center">
  <img src="docs/assets/icono-cosecha-al-limite.png" alt="Icono de Cosecha al Límite" width="72">
  <br>
  <sub><strong>Cosecha al Límite</strong> · Proyecto personal de Marcos Moreira</sub>
</div>
