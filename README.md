# Cosecha al Límite

Juego educativo de reflejos en **Java 21 + JavaFX 21**, construido para estudiar arquitectura de software, dominio rico, eventos, pruebas y decisiones justificadas sobre estructuras de datos. Implementa la **Especificación de Dominio v1.0.0**.

> Un árbol, manzanas que maduran y caen, lluvia que apura la caída. El jugador decide entre cosechar verde por poco o esperar a rojo por mucho, antes de que se agoten el tiempo o sus descuidos.

## Documentación

| Documento | Contenido |
|---|---|
| [Especificación de Dominio](docs/dominio/DOMINIO.md) | Fuente de verdad: reglas, invariantes, estados, casos de uso y eventos |
| [PDF de Dominio v1.0.0](docs/dominio/DOMINIO-v1.0.0.pdf) | Derivado para lectura humana del documento anterior |
| [Changelog del Dominio](docs/dominio/CHANGELOG-DOMINIO.md) | Evolución del significado, versionada con SemVer propio |
| [Arquitectura e Infraestructura](docs/arquitectura/ARQUITECTURA.md) | Capas, Spring vs. este proyecto, patrones, `HashMap`/`PriorityQueue`, tiempo, configuración |
| [Onboarding](docs/operacion/ONBOARDING.md) | Entorno, scripts, mapa del repositorio, ruta de lectura y verificación manual |
| [Reglas para agentes](AGENTS.md) | Límites y convenciones obligatorias para futuras intervenciones asistidas por IA |

El Markdown versionado es la fuente de verdad. El PDF se regenera a partir de él y no se edita a mano.

## Reglas del juego

- **Verde:** +2 puntos. **Madura:** +10 puntos.
- Una manzana tarda **2 segundos** en madurar y **6 segundos** en caer desde que aparece.
- Aparece una manzana nueva cada **950 ms**; la dificultad es estática.
- **Victoria:** alcanzar **500 puntos**.
- **Derrota:** llegar a **5 caídas** sin cosechar o agotar **120 segundos** sin alcanzar la meta.
- **Lluvia:** con probabilidad **8 %** por cada aparición, el clima se alterna entre soleado y lluvia. Al llover, las manzanas activas y las que nacen bajo la lluvia caen **600 ms antes**. No cambia la maduración ni el puntaje y volver a soleado no devuelve el tiempo perdido.
- La pantalla final comunica únicamente victoria o derrota, el motivo en lenguaje natural y el puntaje.

Las reglas configurables desde la interfaz (meta, máximo de caídas y probabilidad de cambio climático) preparan la **siguiente** partida. La partida activa conserva su snapshot.

## Atajos

| Entrada | Acción |
|---|---|
| `P` / `Esc` | Pausar o reanudar |
| `M` | Silenciar o activar audio |
| `F1` | Abrir o cerrar la ayuda |
| `Ctrl+N` | Nueva partida |
| `Ctrl+,` | Configuración |
| `Ctrl+Q` | Salir |

La música de fondo alterna automáticamente entre sus pistas; el jugador controla volúmenes, silencio y densidad visual de lluvia.

## Arquitectura en una vista

```text
src/main/java/com/mmdev/cosecha/
├── MainApp.java                 arranque JavaFX y carga de fuentes
├── dominio/                     reglas puras, sin javafx.*
│   ├── Manzana                  entidad con identidad, estados e invariantes
│   ├── Partida                  agregado de progreso (puntaje, caídas, clima, fin)
│   ├── ReglasPartida            value object inmutable y validado
│   ├── Clima, EstadoPartida, EstadoManzana, MotivoFinPartida
│   ├── EventoJuego              sealed interface + records de eventos
│   └── ResultadoCosecha
├── aplicacion/
│   ├── ServicioSimulacionArbol  casos de uso, HashMap + PriorityQueue, clima
│   └── FabricaPartida           creación limpia de partidas
├── infraestructura/
│   ├── RelojMonotonico          System.nanoTime()
│   ├── PreferenciasCliente / RepositorioPreferencias
│   ├── CargadorRecursosFX       caché y degradación segura
│   └── ReproductorAudioFX       música, ambientes y SFX con liberación
└── presentacion/                JavaFX: controlador, vistas, overlays y componentes ui
```

- `dominio` y `aplicacion` se prueban con JUnit 5 sin levantar JavaFX.
- La aplicación programa **maduración y caída** en una cola de prioridad; un tick normal solo procesa vencimientos, sin recorrer todas las manzanas. Las entradas obsoletas se descartan perezosamente y el `HashMap<UUID, Manzana>` resuelve cada cosecha por identidad.
- La presentación traduce eventos y gestos; no decide clima, puntaje ni final. Los detalles y trade-offs están en [ARQUITECTURA.md](docs/arquitectura/ARQUITECTURA.md).

## Recursos locales

Todo se carga desde el classpath, sin depender de recursos remotos:

- **Tipografías:** `fonts/Baloo2-ExtraBold.ttf`, `fonts/Nunito-Medium.ttf`, `fonts/Nunito-Bold.ttf`.
- **Imágenes:** `assets/images/` — árbol, pastizal, cielos y manzana base; la maduración se interpola en 21 tonos.
- **Audio:** `assets/audio/` — dos pistas de fondo, ambientes de viento/lluvia y efectos de menú, caída, victoria y derrota.

## Entorno y ejecución

- JDK 21 (Eclipse Temurin), Maven, JavaFX 21.0.4, JUnit 5.10.2.
- Compilación reproducible con `<maven.compiler.release>21</maven.compiler.release>` y UTF-8 sin BOM.
- Sin `module-info.java` en v1.0.0.

```powershell
./scripts/verificar.ps1   # mvn test: 44 pruebas de dominio y aplicacion
./scripts/ejecutar.ps1    # mvn javafx:run: abre el juego
```

También funcionan directamente `mvn test` y `mvn javafx:run` desde la raíz.

## Estado de la versión

**v1.0.0 — terminada para su propósito educativo.** Implementa Dominio v1.0.0. Los cambios futuros deben seguir `AGENTS.md`: preservar las invariantes, actualizar documentación y pruebas, reutilizar componentes existentes y no añadir complejidad sin justificarla.
