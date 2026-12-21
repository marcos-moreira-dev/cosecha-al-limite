# Cambios del Dominio — Cosecha al Límite

Este registro es independiente del historial de versiones del software. Sigue Versionado Semántico aplicado al significado:

- **MAJOR:** cambia, elimina o invierte una regla o invariante existente.
- **MINOR:** añade reglas, conceptos, eventos o intenciones sin romper los anteriores.
- **PATCH:** aclara redacción o añade ejemplos sin cambiar el significado.

## [1.0.0] — 2026-12-20

### Primera versión vigente

- Se define el contexto **Juego de cosecha** con los agregados `Partida` y `Manzana`, el objeto de valor `ReglasPartida`, el clima y los eventos de dominio.
- Se fijan como reglas oficiales: verde +2, madura +10, madurez a los 2 s, caída a los 6 s, aparición cada 950 ms, meta 500, máximo cinco caídas y duración máxima de 120 s.
- Se define la lluvia como dificultad temporal aleatoria: 8 % de probabilidad de alternar clima por cada aparición y adelanto de 600 ms en la caída por cada entrada en lluvia que afecte a la manzana. No altera maduración, valor ni otros tiempos.
- Se formalizan CU-01 Iniciar partida, CU-02 Generar manzana, CU-03 Cosechar manzana, CU-04 Avanzar simulación, CU-05 Cambiar clima, CU-06 Pausar y CU-07 Reanudar.
- Se definen EVT-01 a EVT-06, incluyendo `PartidaTerminada` con motivo y resultado tanto en victoria como en derrota.
- Se declara fuera de alcance la progresión de dificultad, los récords, las frutas especiales y cualquier mecánica no necesaria para el objetivo educativo.

### Decisiones de implementación asociadas (no modifican el dominio)

- El `HashMap<UUID, Manzana>` y la `PriorityQueue` de vencimientos viven en aplicación. La cola programa maduración y caída, y usa eliminación perezosa para las entradas obsoletas.
- La presentación traduce eventos a JavaFX; ya no decide clima, fin de partida ni valores de puntaje.
- Se elimina la preferencia de tema sin uso y el multiplicador de maduración reservado que no formaba parte de ninguna regla vigente.

## [1.0.1] — 2026-12-21

### PATCH: aclaraciones de responsabilidad, sin cambios de reglas

- El tiempo de juego y las pausas corresponden a la capa de tiempo de la aplicación; el reloj de partida inicia en cero para cada partida y excluye los intervalos en pausa. La presentación se limita a solicitar ese tiempo y a mostrar su representación.
- `Manzana` decide elegibilidad y valor, pero su resultado de cosecha ya no contiene ni calcula el puntaje total. `Partida` suma los puntos ganados a su propio contador, tal como correspondía a su responsabilidad de agregado.
- No cambian reglas cuantitativas, invariantes de manzana o partida, eventos de dominio, casos de uso ni la experiencia esperada para el jugador. Las versiones 1.0.0 y 1.0.1 describen el mismo juego.
