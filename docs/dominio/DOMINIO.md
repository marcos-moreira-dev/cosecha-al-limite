# Especificación de Dominio — Cosecha al Límite

| Metadato | Valor |
|---|---|
| **Dominio** | Cosecha al Límite: juego lúdico de reflejos y cosecha |
| **Versión del dominio** | **1.0.1** |
| **Fecha de vigencia** | 2026-12-20 |
| **Estado** | Vigente y aprobada por Marcos (MMDevCo) |
| **Implementado por** | Cosecha al Límite `1.0.1` |
| **Fuente de verdad** | Este archivo Markdown versionado |
| **Derivado para humanos** | `DOMINIO-v1.0.1.pdf` (generado desde este documento) |

> **Gobernanza.** Este documento describe el significado del juego: qué existe, qué reglas nunca se rompen y qué hechos ocurren. Ningún cambio de código, interfaz o documentación auxiliar puede alterar silenciosamente estas reglas. Todo cambio semántico requiere decisión explícita de Marcos y se registra en `CHANGELOG-DOMINIO.md`.

## 1. Propósito y alcance

Cosecha al Límite es un juego pequeño, estático y de reflejos: aparecen manzanas verdes en un árbol, maduran y caen. El jugador decide entre cosecharlas pronto por pocos puntos o esperar a que maduren por muchos más, asumiendo el riesgo de que caigan. El juego es además un proyecto educativo para estudiar una arquitectura por capas, reglas de dominio explícitas, eventos, pruebas y decisiones de diseño justificadas.

**Dentro de alcance (v1.0.x):** una única partida de dificultad estática; manzanas verdes y maduras; puntaje; clima aleatorio con lluvia que acelera la caída; pausa; derrota por descuidos o tiempo; ayuda y configuración de reglas para la siguiente partida.

**Fuera de alcance:** niveles, dificultad creciente, otros tipos de fruta o bonificaciones, récords o historial persistente, cuentas, multijugador, red, bases de datos, facturación y cualquier mecánica que añada casos de uso no justificados.

## 2. Lenguaje ubicuo

| Término | Definición precisa |
|---|---|
| **Partida** | Una sesión de juego desde su inicio hasta que termina en victoria o derrota. |
| **Reglas de partida** | Snapshot inmutable y validado que fija meta, máximos, duración y tiempos de una partida. |
| **Manzana** | Entidad del árbol identificada por UUID, con posición normalizada y un ciclo de vida propio. |
| **Verde** | Estado inicial de una manzana. Puede cosecharse por 2 puntos. |
| **Madura** | Estado que alcanza una manzana verde al llegar a su instante de maduración. Vale 10 puntos. |
| **Caída** | Estado terminal de una manzana que llegó al suelo sin ser cosechada. También se llama **descuido** a cada caída contabilizada para la derrota. |
| **Cosechada** | Estado terminal de una manzana recogida por el jugador. |
| **Aparición** | Creación de una manzana nueva en el juego. |
| **Cosechar** | Intención del jugador de recoger una manzana activa antes de que caiga. |
| **Clima** | Condición ambiental de la partida: `SOLEADO` o `LLUVIA`. |
| **Lluvia** | Clima adverso temporal que adelanta la caída de las manzanas. No modifica su maduración ni su valor. |
| **Puntaje** | Puntos acumulados por cosechas exitosas. Nunca disminuye. |
| **Victoria** | Fin de partida por alcanzar o superar la meta de puntos. |
| **Derrota** | Fin de partida por alcanzar el máximo de caídas o agotar el tiempo sin alcanzar la meta. |
| **Pausa** | Suspensión temporal del avance de la partida sin alterar sus reglas ni su estado interno. |

No se usan como sinónimos: *madura* no es *cosechada*; *caída* no es *eliminada*; *pausa* no es *derrota*; *reiniciar* crea una partida nueva y no reanuda la anterior.

## 3. Contexto delimitado y modelo

Existe un solo contexto delimitado, **Juego de cosecha**. Su modelo se organiza con DDD ligero, proporcional al tamaño del problema:

| Ficha | Elemento | Implementación | Responsabilidad |
|---|---|---|---|
| **AGG-PAR-01** | `Partida` | `dominio.Partida` | Agregado de progreso: reglas, estado, clima, puntaje, caídas y motivo de fin. |
| **ENT-MAN-01** | `Manzana` | `dominio.Manzana` | Entidad con identidad y ciclo de vida; protege sus invariantes. |
| **VO-REG-01** | `ReglasPartida` | `dominio.ReglasPartida` | Objeto de valor inmutable que valida el acuerdo cuantitativo de una partida. |
| **VAL-CLI-01** | `Clima` | `Clima` (en paquete dominio) | Valor de política ambiental: `SOLEADO` o `LLUVIA` y su reducción de tiempo. |
| **RES-COS-01** | `ResultadoCosecha` | `dominio.ResultadoCosecha` | Resultado inmutable de intentar cosechar. |
| **EVT-01…06** | Eventos de dominio | `dominio.EventoJuego` | Hechos inmutables que la aplicación comunica a presentación. |
| **APP-SIM-01** | `ServicioSimulacionArbol` | `aplicacion.ServicioSimulacionArbol` | Orquesta casos de uso, colecciones y programación temporal. No es dominio. |

`Manzana` y `Partida` son autoridades distintas y complementarias: `Manzana` decide su vida y su valor; `Partida` decide el progreso global. La aplicación coordina ambas y nunca escribe contadores de dominio por su cuenta.

## 4. Clima y reglas cuantitativas

### 4.1 Reglas oficiales

| ID | Regla | Valor v1.0.1 |
|---|---|---:|
| **RGL-01** | Puntos por cosechar una manzana verde | +2 |
| **RGL-02** | Puntos por cosechar una manzana madura | +10 |
| **RGL-03** | Tiempo desde la aparición hasta MADURA | 2,000 ms |
| **RGL-04** | Tiempo desde la aparición hasta CAIDA en clima soleado | 6,000 ms |
| **RGL-05** | Intervalo entre apariciones de manzanas | 950 ms |
| **RGL-06** | Meta de puntos para ganar | 500 |
| **RGL-07** | Máximo de caídas permitidas | 5 |
| **RGL-08** | Duración máxima de una partida | 120,000 ms (2 minutos) |
| **RGL-09** | Probabilidad de alternar clima por aparición | 0.08 (8 %) |
| **RGL-10** | Adelanto de caída por lluvia | 600 ms por cada entrada en LLUVIA que afecte a la manzana |
| **RGL-11** | Dificultad | Estática: no crece con puntaje ni tiempo |
| **RGL-12** | Tipos de manzana | Solo verde y madura |

Las reglas RGL-01 a RGL-12 son el valor por defecto normativo. La interfaz permite preparar una partida futura con otra meta, otro máximo de caídas y otra probabilidad de cambio climático; la partida en curso siempre conserva su snapshot.

### 4.2 Política de clima

1. Toda partida nueva comienza en `SOLEADO`.
2. Cada vez que CU-02 genera una manzana se realiza **una** tirada uniforme `r ∈ [0,1)`. Si `r < probabilidadCambioClimatico`, el clima se alterna: `SOLEADO → LLUVIA` o `LLUVIA → SOLEADO`. Un valor igual o mayor no cambia nada.
3. Si la manzana nace mientras ya llueve, nace con su caída adelantada 600 ms.
4. Cada transición efectiva a `LLUVIA` adelanta 600 ms la caída de todas las manzanas activas, sin adelantarla nunca antes de su maduración. Las entradas anteriores de la cola de vencimientos se vuelven obsoletas.
5. La lluvia **no** cambia la maduración, el puntaje ni la probabilidad de nuevas lluvias. Mientras se permanece en `LLUVIA`, las manzanas que aparezcan ya nacen aceleradas; no se aplica una reducción adicional por cada una de ellas más allá de la correspondiente a su nacimiento.
6. Volver a `SOLEADO` no devuelve tiempo a las manzanas ya aceleradas. Si una misma manzana sigue activa y vuelve a empezar a llover, puede acumular otro adelanto, siempre con suelo en su instante de maduración.

## 5. Invariantes

### 5.1 Manzana

- **INV-MAN-01:** toda manzana tiene un UUID no nulo, coordenadas finitas en `[0.0, 1.0]` y tiempos de vida válidos al construirse.
- **INV-MAN-02:** nace en estado `VERDE`.
- **INV-MAN-03:** el tiempo avanza en sentido único: antes de `instanteMaduraMs` está `VERDE`; desde `instanteMaduraMs` y antes de `instanteCaidaMs` está `MADURA`; desde `instanteCaidaMs` está `CAIDA`. Los estados `CAIDA` y `COSECHADA` son terminales.
- **INV-MAN-04:** `instanteCaidaMs` nunca puede ser anterior a `instanteMaduraMs`. Adelantar la caída solo afecta a manzanas activas y una reducción no positiva no tiene efecto.
- **INV-MAN-05:** solo se cosecha una manzana activa (`VERDE` o `MADURA`); la operación es única, pasa a `COSECHADA` y otorga exactamente 2 o 10 puntos según el estado anterior. Una manzana caída o ya cosechada no otorga puntos ni modifica el acumulado.

### 5.2 Partida

- **INV-PAR-01:** las reglas son un snapshot inmutable y válido.
- **INV-PAR-02:** toda partida nace `EN_CURSO`, con 0 puntos, 0 caídas y clima `SOLEADO`.
- **INV-PAR-03:** el puntaje solo aumenta por cosechas exitosas; las caídas solo aumentan de una en una por manzanas que llegan al suelo.
- **INV-PAR-04:** al alcanzar o superar `puntosParaGanar` la partida pasa a `GANADA`, con motivo `META_ALCANZADA`, y se emite `EVT-06`.
- **INV-PAR-05:** al alcanzar `maxCaidasPermitidas` la partida pasa a `PERDIDA`, con motivo `LIMITE_DE_CAIDAS`, y se emite `EVT-06` una sola vez.
- **INV-PAR-06:** si llega el instante `duracionMaximaMs` sin victoria ni derrota previa, la partida pasa a `PERDIDA`, con motivo `TIEMPO_AGOTADO`, y se emite `EVT-06`. El límite es inclusivo.
- **INV-PAR-07:** `GANADA` y `PERDIDA` son terminales: no admiten más cosechas, apariciones, cambios de clima, pausa ni eventos. `PAUSADA` solo puede venir de `EN_CURSO` y volver a `EN_CURSO`.
- **INV-PAR-08:** el clima solo cambia en una partida `EN_CURSO` y solo si el nuevo valor difiere del actual.
- **INV-PAR-09:** por cada manzana que cae se emite exactamente un `EVT-03`; una manzana no puede caer dos veces ni ser cosechada después de caer.

## 6. Máquinas de estado

### 6.1 Manzana

| Estado actual | Condición / acción | Estado siguiente | Efecto |
|---|---|---|---|
| — | Construcción | `VERDE` | Se fijan identidad, posición e instantes |
| `VERDE` | `ahoraMs >= instanteMaduraMs` y `< instanteCaidaMs` | `MADURA` | Queda disponible por 10 puntos |
| `VERDE` o `MADURA` | `ahoraMs >= instanteCaidaMs` | `CAIDA` | Terminal; la aplicación registra el descuido |
| `VERDE` o `MADURA` | Cosecha exitosa | `COSECHADA` | Terminal; otorga 2 o 10 puntos |
| `CAIDA` o `COSECHADA` | Cualquier paso de tiempo o cosecha | Sin cambio | No produce puntos ni nuevos hechos |

### 6.2 Partida

| Estado | Evento permitido | Resultado |
|---|---|---|
| `EN_CURSO` | Cosecha que alcanza la meta | `GANADA` / `META_ALCANZADA` |
| `EN_CURSO` | Caída que alcanza el máximo | `PERDIDA` / `LIMITE_DE_CAIDAS` |
| `EN_CURSO` | Llegar a `duracionMaximaMs` sin otro final | `PERDIDA` / `TIEMPO_AGOTADO` |
| `EN_CURSO` | Pausar | `PAUSADA` |
| `PAUSADA` | Reanudar | `EN_CURSO` |
| `GANADA` o `PERDIDA` | Cualquier intento | Se ignora; sin nuevos eventos |

## 7. Intenciones y casos de uso

Los casos de uso de aplicación se numeran **CU-01 … CU-07** y se citan en los comentarios del código. Las reacciones automáticas del sistema (madurar, caer) son eventos, no intenciones del jugador.

| ID | Caso de uso | Actor / disparador | Implementación principal |
|---|---|---|---|
| **CU-01** | Iniciar nueva partida | Jugador | `FabricaPartida.crear` → `ServicioSimulacionArbol` → `Partida` |
| **CU-02** | Generar manzana | Sistema, según `intervaloAparicionMs` | `ServicioSimulacionArbol.generarManzana` |
| **CU-03** | Cosechar manzana | Jugador | `ServicioSimulacionArbol.intentarCosechar` → `Manzana` → `Partida` |
| **CU-04** | Avanzar simulación | Sistema, en cada fotograma | `ServicioSimulacionArbol.avanzarTick` |
| **CU-05** | Cambiar clima | Azar dentro de CU-02, o petición explícita | `ServicioSimulacionArbol.cambiarClima` → `Partida` |
| **CU-06** | Pausar partida | Jugador | `ServicioSimulacionArbol.pausar` → `Partida.pausar` |
| **CU-07** | Reanudar partida | Jugador | `ServicioSimulacionArbol.reanudar` → `Partida.reanudar` |

### CU-01 · Iniciar nueva partida

- **Precondición:** existe un snapshot `ReglasPartida` válido o se usan las reglas normales.
- **Flujo:** la fábrica crea un servicio con partida nueva; la presentación limpia nodos, clima y reloj de juego.
- **Postcondición:** `EN_CURSO`, 0 puntos, 0 caídas, `SOLEADO`, sin manzanas activas ni vencimientos pendientes de una partida anterior.

### CU-02 · Generar manzana

- **Precondición:** la partida está `EN_CURSO`.
- **Entradas:** coordenada normalizada propuesta por la composición visual, instante de juego `ahoraMs`.
- **Flujo:** crear `Manzana`; si ya llueve, acelerar su caída; registrarla y programar maduración y caída; sortear clima.
- **Postcondición:** manzana activa con su identidad; se devuelven `EVT-01` y, si la tirada tuvo éxito, `EVT-05` y sus efectos de reprogramación.
- **Invariantes:** INV-MAN-01/02/04, INV-PAR-08.

### CU-03 · Cosechar manzana

- **Precondición:** partida `EN_CURSO`, id no nulo, manzana activa.
- **Flujo:** `Manzana.intentarCosechar` valida estado y suma puntos al acumulado; si tuvo éxito se retira del mapa; `Partida.registrarCosecha` actualiza puntaje y comprueba meta.
- **Postcondición:** `EVT-04`; si se alcanzó la meta, también `EVT-06` por `META_ALCANZADA`. Si la manzana no existe, ya cayó, ya se cosechó, la partida está pausada o terminada: lista vacía y ningún efecto.
- **Invariantes:** INV-MAN-05, INV-PAR-03/04/07.

### CU-04 · Avanzar simulación

- **Precondición:** partida `EN_CURSO`; `ahoraMs >= 0`.
- **Flujo:** procesar en orden los vencimientos programados con instante menor o igual al tiempo efectivo `min(ahoraMs, duracionMaximaMs)`. Cada maduración se aplica en su propio instante y emite `EVT-02` si una manzana pasa de `VERDE` a `MADURA`. Cada caída se aplica en su instante y emite `EVT-03`; si con ella se alcanza el máximo se emite también `EVT-06` y se detiene el procesamiento. Al final, si sigue en curso y `ahoraMs` alcanzó el límite, se emite `EVT-06` por tiempo.
- **Postcondición:** los eventos reflejan los hechos del intervalo en orden cronológico; las entradas obsoletas del heap se descartan sin generar eventos.
- **Invariantes:** INV-MAN-03/04, INV-PAR-03/05/06/09.

### CU-05 · Cambiar clima

- **Precondición:** partida `EN_CURSO` y clima distinto del solicitado.
- **Flujo:** cambiar el clima. Si el nuevo es `LLUVIA`, acelerar cada manzana activa y programar una nueva entrada de caída solo para aquellas cuyo instante cambió. Si es `SOLEADO`, no reprogramar nada.
- **Postcondición:** `EVT-05`; las entradas antiguas de caída quedan obsoletas. Si no había cambio posible, lista vacía.
- **Invariantes:** INV-MAN-04, INV-PAR-07/08, reglas RGL-10.

### CU-06 / CU-07 · Pausar y reanudar

- Pausar solo tiene efecto desde `EN_CURSO`; reanudar solo desde `PAUSADA`.
- Mientras está pausada, la aplicación no avanza la simulación, no genera manzanas, no cosecha y no cambia el clima. El reloj de partida, en la capa de tiempo de juego, excluye los intervalos en pausa para que el tiempo máximo no se consuma durante ellas.
- La pausa no altera puntaje, caídas, clima, reglas ni tiempos internos de las manzanas.

## 8. Eventos de dominio

| ID | Record | Cuándo se emite | Datos relevantes |
|---|---|---|---|
| **EVT-01** | `ManzanaAparecio` | Una manzana nueva queda registrada | id, x, y |
| **EVT-02** | `ManzanaMaduro` | Una manzana pasa de VERDE a MADURA | id |
| **EVT-03** | `ManzanaCayo` | Una manzana activa llega al suelo | id, caídas totales |
| **EVT-04** | `ManzanaCosechada` | El jugador cosecha una manzana activa | id, puntos, puntaje total |
| **EVT-05** | `ClimaCambio` | El clima alterna efectivamente | nuevo clima |
| **EVT-06** | `PartidaTerminada` | La partida pasa a GANADA o PERDIDA | resultado final, motivo, puntaje total, caídas totales |

Los eventos son valores inmutables. La presentación los consume; no puede modificarlos ni originarlos. La lista devuelta por los casos de uso es inmutable.

## 9. Trazabilidad y pruebas

| Regla / invariante | Dónde se protege | Pruebas representativas |
|---|---|---|
| RGL-01/02, INV-MAN-01…05 | `Manzana` | `ManzanaTest` |
| RGL-01…12, INV-PAR-01 | `ReglasPartida` | `ReglasPartidaTest` |
| INV-PAR-02…08, motivos de fin | `Partida` | `PartidaTest` |
| CU-02…07, lluvia y cola de vencimientos | `ServicioSimulacionArbol` | `ServicioSimulacionArbolTest` |
| Apoyo a la experiencia del jugador | Vistas y CSS | Verificación manual descrita en Onboarding |

La suite se ejecuta con `mvn test` sin arrancar JavaFX. Al cierre de v1.0.1 suma **52 pruebas**.

## 10. Decisiones de diseño del dominio

- **Sin JavaFX:** el dominio solo usa Java estándar. El tiempo entra como `long ahoraMs`; nunca se consulta `System.nanoTime()` ni se importa `javafx.*` dentro del dominio.
- **Sin azar dentro del dominio:** `Partida` no conoce `Random`. La aplicación inyecta la tirada y llama a `cambiarClima`; así las pruebas son deterministas.
- **Puntuación encapsulada:** `Manzana` decide elegibilidad y valor, e informa únicamente los puntos ganados; `Partida` suma esos puntos a su propio total. La presentación no calcula puntos ni condiciones de fin.
- **Snapshot de reglas:** una partida no cambia sus reglas a mitad de camino. Configurar valores nuevos afecta solo a la siguiente.
- **Eventos en lugar de observadores acoplados:** la aplicación devuelve los hechos ocurridos y la presentación decide cómo mostrarlos.
- **Sin sobreingeniería:** no hay repositorios de dominio, servicios de dominio adicionales, Strategy, Visitor ni grafos porque no existe todavía una regla o problema que los justifique.

## 11. Deuda y evolución conocidas

- El escenario 3D, niveles, historial de puntajes y otros tipos de manzana están explícitamente fuera de alcance.
- La tasa de 8 % es una decisión de balance inicial, no una verdad inmutable; cambiarla es un cambio **MINOR** de dominio si no rompe invariantes.
- Cambiar una invariante, la naturaleza de un estado, el significado de una intención o el contrato de un evento es un cambio **MAJOR**.
- Las aclaraciones de redacción o ejemplos son **PATCH**.
- Cualquier diferencia futura entre código y esta especificación se registra como deuda y no se resuelve cambiando el documento sin aprobación.

## 12. Historial de versiones

| Versión | Fecha | Resumen |
|---|---|---|
| **1.0.1** | 2026-12-21 | PATCH de aclaración: el tiempo de juego y las pausas pertenecen a la capa de tiempo de la aplicación, con origen en cero para cada partida; `Manzana` informa solo sus puntos y `Partida` acumula el total. No cambian reglas, invariantes, eventos ni comportamiento para el jugador. |
| **1.0.0** | 2026-12-20 | Primera especificación vigente: reglas +2/+10, meta 500, cinco caídas, 120 s, lluvia aleatoria que adelanta la caída; agregado Partida, intenciones CU-01…07 y eventos EVT-01…06. |
