# Arquitectura e infraestructura — Cosecha al Límite v1.1.0

Este documento explica **cómo está construido** el sistema para hacer realidad el dominio descrito en [`../dominio/DOMINIO.md`](../dominio/DOMINIO.md). Cuando ambos difieran, el dominio manda sobre el significado y este documento debe corregirse.

## 1. Capas y dirección de dependencias

```text
com.mmdev.cosecha
├── MainApp                     aplicación JavaFX lanzada desde Maven
├── LanzadorEscritorio          entrada del JAR y del instalador de escritorio
├── dominio                     reglas puras; no importa javafx.*
├── aplicacion                  casos de uso y estructuras de coordinación
├── infraestructura             adaptadores técnicos (reloj, audio, recursos, preferencias)
└── presentacion                JavaFX: vistas, controlador y componentes visuales
    └── ui                      botones, tarjetas, iconos y píldoras reutilizables
```

| Capa | Responsabilidad | Puede depender de | No debe hacer |
|---|---|---|---|
| **Dominio** | Qué es una manzana, una partida, una regla, una transición y un hecho | Solo Java estándar | Importar JavaFX, leer archivos, consultar reloj/azar del sistema, mostrar textos |
| **Aplicación** | Orquestar casos de uso, programar vencimientos, mantener el mapa de manzanas activas | Dominio y Java estándar | Decidir puntos o condiciones de fin; tocar nodos JavaFX |
| **Infraestructura** | Tiempo de partida, carga de fuentes/imágenes, audio, persistencia de preferencias | Java estándar y JavaFX Media/recursos | Dictar reglas del juego |
| **Presentación** | Traducir clics, teclas y fotogramas a casos de uso; traducir eventos a UI/audio | Aplicación, dominio (tipos y constantes) e infraestructura | Decidir clima, puntaje, meta o fin de partida; filtrar reglas |

La infraestructura es técnicamente accesible desde cualquier paquete que la importe, pero **por diseño solo la usan presentación y el composition root**. El dominio no la instancia ni la conoce. La aplicación tampoco necesita JavaFX.

## 2. Responsabilidades y colaboración entre capas

Cada capa responde a una pregunta distinta y se comunica con las demás mediante tipos explícitos:

| Capa | Pregunta que responde | Piezas que la realizan |
|---|---|---|
| **Presentación** | ¿Qué ve, pulsa o recibe el jugador y cómo se representa? | `ControladorJuegoFX`, vistas, animaciones, HUD, audio |
| **Aplicación** | ¿En qué orden se ejecutan los casos de uso y qué estructuras coordinan? | `ServicioSimulacionArbol`, `FabricaPartida` |
| **Dominio** | ¿Qué es válido, qué significa cada estado y qué hechos ocurren? | `Partida`, `Manzana`, `ReglasPartida`, `Clima`, `EventoJuego` |
| **Infraestructura** | ¿Cómo se accede al tiempo, archivos, recursos y sonido del sistema? | `RelojDePartida`, `CargadorRecursosFX`, `ReproductorAudioFX`, `RepositorioPreferencias` |

La dependencia de conocimiento va de las capas externas hacia el dominio: presentación conoce aplicación, dominio e infraestructura; aplicación conoce dominio; el dominio no conoce a ninguna de las otras tres. La construcción de objetos es manual y explícita para que el flujo sea legible; no hay un contenedor de dependencias. `RepositorioPreferencias` existe porque las preferencias del cliente sí se persisten; las partidas no se almacenan, así que no hay un repositorio de partidas.

## 3. Flujo de una acción y de un fotograma

**Clic en una manzana:**

1. `NodoManzanaFX` captura el clic y notifica el UUID.
2. `ControladorJuegoFX.cosechar` llama al caso de uso CU-03: `ServicioSimulacionArbol.intentarCosechar(id)`.
3. El servicio consulta `HashMap<UUID, Manzana>` en O(1) promedio.
4. `Manzana.intentarCosechar()` valida estado, decide sus puntos y cambia a `COSECHADA`; devuelve solo el resultado propio de la manzana.
5. `Partida.registrarCosecha` suma esos puntos a su contador y decide si hay victoria.
6. El servicio devuelve eventos; el controlador actualiza la animación, el sonido y el HUD.

**Fotograma del bucle:**

1. El fotograma de `AnimationTimer` consulta `RelojDePartida.transcurridoMs()`; ese reloj ya administra el inicio de la partida y las pausas.
2. Si corresponde por `intervaloAparicionMs`, pide a la vista una coordenada normalizada del follaje y ejecuta CU-02. La lluvia se sortea dentro de aplicación.
3. Ejecuta CU-04 `avanzarTick(ahoraMs)`: la aplicación extrae de la cola solo los vencimientos que ya tocan y el dominio decide qué significan.
4. Traduce los eventos a cambios visuales y sonoros. La presentación no genera hechos de dominio.

## 4. Tiempo, azar y pausa

- **Tiempo real:** `RelojDePartida` lee `System.nanoTime()` para evitar saltos por cambio de hora. Las pruebas le inyectan un `LongSupplier` de nanosegundos.
- **Tiempo de juego:** `RelojDePartida.iniciar()` fija el origen en cero al crear cada partida; `pausar()` y `reanudar()` descuentan únicamente los intervalos en pausa. El dominio siempre recibe `ahoraMs` como parámetro; nunca llama al reloj del sistema. El controlador no resta ni acumula tiempos.
- **Vencimientos:** cada manzana programa dos entradas inmutables, `MADURACION` y `CAIDA`. Al procesar un tick se aplican **en el instante programado**, no en el instante tardío del fotograma; así un retraso grande no pierde hechos y conserva el orden cronológico.
- **Azar:** `ServicioSimulacionArbol` recibe un `Random` por constructor. En producción es uno normal; en pruebas se inyecta uno controlado. Solo se usa para decidir el cambio de clima.
- **Pausa:** `Partida` pasa a `PAUSADA`; el servicio ignora ticks, apariciones y cosechas. `RelojDePartida` congela además el tiempo de juego para que el tiempo máximo no se consuma durante la pausa. Iniciar otra partida descarta el origen y las pausas anteriores.

## 5. Estructuras de datos y costo

| Estructura | Uso | Complejidad | Por qué se justifica |
|---|---|---|---|
| `HashMap<UUID, Manzana>` | Manzanas activas; lookup al hacer clic | Promedio O(1) para `get`, `put`, `remove`; peor caso O(n); memoria O(n) | La cosecha llega con identidad UUID y debe resolverse sin recorrer todas las manzanas |
| `PriorityQueue<EntradaVencimiento>` | Próxima maduración o caída | `peek` O(1); `offer` y `poll` O(log n); memoria O(n + r) | Solo se procesan los vencimientos que cumplen su instante; no se recorre todo el mapa en cada tick. `r` son entradas antiguas pendientes de descarte perezoso |
| `List.copyOf` para eventos | Comunicación aplicación → presentación | O(k) en cantidad de eventos del tick | Instantánea inmutable y segura de hechos ya ocurridos |
| `ArrayList` de gotas en la vista | Animación de lluvia | Actualización O(gotas) por fotograma | g = 160 por defecto (configurable 20–400). Es solo presentación; si creciera muchísimo podría estudiarse un arreglo mutable u object pool, pero hoy no está justificado |

**Eliminación perezosa en la cola.** Al cosechar una manzana o adelantar su caída por lluvia, no se llama a `PriorityQueue.remove(...)` porque localizar un elemento arbitrario cuesta O(n). La entrada vieja permanece; cuando llegue a la cima se descarta si la manzana ya no está activa o si su instante real ya no coincide. La lluvia inserta una entrada nueva de caída solo cuando realmente cambió el instante.

**Honestidad sobre el costo.** El motor de reglas ya no recorre todas las manzanas en cada tick para buscar maduraciones o caídas. La presentación sí recorre las manzanas visibles una vez por fotograma para interpolar su color; es un costo O(n) de animación con n pequeño, no una decisión de dominio. El costo real de estas estructuras solo se vuelve notable con muchas más entidades que las de este juego; aquí se usan porque modelan fielmente el problema y permiten estudiar el trade-off.

Para una implementación ingenua que recorriera todas las manzanas en cada tick, el costo sería O(n) por tick. Esta versión paga O(log n) por entrada insertada/extraída y O(1) de consulta de la próxima, con el costo adicional de las entradas obsoletas.

## 6. Patrones y decisiones de diseño

| Pieza | Patrón o concepto | Dónde | Qué resuelve | Qué NO se añadió |
|---|---|---|---|---|
| `ReglasPartida` | Value Object inmutable | Dominio | Validar y congelar reglas de una partida | Builder innecesario: son siete campos con constructor validante |
| `Partida` | Aggregate Root / consistencia | Dominio | Única autoridad sobre puntaje, caídas, clima y fin | No expone setters ni contadores mutables |
| `Manzana` | Entidad con estado encapsulado | Dominio | Proteger su ciclo de vida e invariantes | No usa patrón State con jerarquía de clases: un enum con transiciones basta |
| `EventoJuego` | Eventos de dominio como datos inmutables | Dominio → presentación | Desacoplar UI/audio de las reglas | No hay Observer, EventBus ni listeners globales |
| `FabricaPartida` | Factory simple | Aplicación | Crear una simulación limpia con reglas dadas | No es Singleton y no se necesita Builder |
| `ResultadoCosecha` | Resultado explícito de operación | Dominio | Distinguir éxito/fracaso e informar los puntos propios de la manzana | No contiene el total de la partida ni es una jerarquía de excepciones |
| `ServicioSimulacionArbol` | Application Service / orquestador de casos de uso | Aplicación | Coordinar colecciones, tiempo y dominio | No se crearon siete clases `CasoDeUso...`; los CU están documentados y nombrados en métodos |
| `CargadorRecursosFX`, `ReproductorAudioFX`, `RelojDePartida`, etc. | Adaptadores y fachadas sobre APIs técnicas | Infraestructura | Aislar tiempo monotónico, JavaFX Media, fuentes, imágenes y Preferences con degradación segura | No se generalizó un framework de plugins |
| `MainApp`, `ControladorJuegoFX` | Inyección manual / composition root | Presentación | Construir objetos reales y cablearlos | No hay contenedor de dependencias ni singletons globales |

La caché de `CargadorRecursosFX` y la reutilización de un `AudioClip` con distinto tono para cosechar son decisiones técnicas pequeñas y explícitas. Si el proyecto creciera con manzanas doradas, podrían aparecer Strategy/State; si aparecieran consultas históricas o persistencia, aparecerían repositorios. Hoy serían sobreingeniería.

## 7. Configuración partida en dos

| Tipo | Ejemplos | Quién la posee | Cuándo aplica | Persistencia |
|---|---|---|---|---|
| **Reglas de partida** | Meta, máximo de caídas, duración, tiempos, intervalo, probabilidad de cambio climático | Dominio como `ReglasPartida` | Snapshot al iniciar; editar prepara la siguiente partida | No se persiste en v1; valores oficiales en `ReglasPartida.normal()` |
| **Preferencias del cliente** | Volúmenes, silencio, densidad de gotas de lluvia | Infraestructura como `PreferenciasCliente` | En caliente, sin afectar reglas | `java.util.prefs.Preferences` con manejo seguro de errores |

`RepositorioPreferencias` no persiste reglas ni partidas. Si en el futuro se pide recordar reglas personalizadas entre ejecuciones, será una decisión nueva y documentada.

## 8. Recursos, audio y tipografías

- Fuentes locales en `src/main/resources/fonts/`: Baloo 2 ExtraBold para títulos y Nunito Medium/Bold para HUD y controles. `MainApp` las carga antes de aplicar el CSS; el CSS declara alternativas del sistema.
- Imágenes en `assets/images/`: árbol, paisaje, cielos y manzana base. `PaletaManzanaFX` genera 21 tonalidades intermedias entre verde y rojo, preservando hoja y tallo.
- La maduración visual es una proyección de presentación: se calcula con el tiempo de aparición y `tiempoMadurarMs`, mientras el estado real pertenece a `Manzana`.
- Audio en `assets/audio/`: dos pistas de fondo que alternan automáticamente, viento, lluvia y cuatro efectos. `ReproductorAudioFX` detiene y libera reproductores con `stop()`/`dispose()`.
- Si falta un recurso, el cargador devuelve vacío o el reproductor ignora el fallo; el juego degrada sin romper las reglas.

## 9. Presentación y lenguaje

- La UI se compone con `BorderPane`, `StackPane`, `Pane`, `Canvas` y controles JavaFX. `NodoManzanaFX` compone un nodo visual alrededor de la identidad de una manzana; no hereda de la entidad de dominio.
- Los textos visibles hablan de cosechar, madurar, tiempo, lluvia, victoria o derrota. No mencionan capas, estructuras de datos ni frameworks.
- «Acerca de» presenta al autor y al proyecto en lenguaje de jugador. La vista reutiliza el diálogo estilizado y muestra el retrato local; si la imagen no estuviera disponible, conserva un respaldo con iniciales.
- La pantalla final muestra solo resultado, motivo en lenguaje natural y puntaje. No hay récords ni historial.
- La estética y los textos pueden cambiar sin tocar dominio mientras respeten las reglas.

## 10. Verificación

- `mvn test` ejecuta 52 pruebas de dominio, aplicación e infraestructura de tiempo sin levantar JavaFX.
- La verificación manual de la aplicación se describe en [`../operacion/ONBOARDING.md`](../operacion/ONBOARDING.md): portada, ayuda, partida, pausa, configuración, lluvia, victoria, derrota por caídas, derrota por tiempo y reinicio limpio.
- Las pruebas no fijan detalles visuales ni tiempos reales de fotograma; esos se revisan manualmente.
