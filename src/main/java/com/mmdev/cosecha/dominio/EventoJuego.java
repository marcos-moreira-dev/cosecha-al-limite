package com.mmdev.cosecha.dominio;

import java.util.UUID;

/**
 * Contrato cerrado de hechos de dominio que la simulación comunica al exterior
 * sin depender de JavaFX. Se usa sealed interface + records para que el
 * compilador verifique que la presentación contempla todos los casos.
 *
 * <p>Los eventos describen algo que ya ocurrió; no son órdenes ni casos de uso.
 * Ver docs/dominio/DOMINIO.md (EVT-01 a EVT-06).</p>
 */
public sealed interface EventoJuego {

    /** EVT-01: una manzana nueva apareció en el árbol. */
    record ManzanaAparecio(UUID id, double x, double y) implements EventoJuego {}

    /** EVT-02: una manzana verde alcanzó su instante de maduración. */
    record ManzanaMaduro(UUID id) implements EventoJuego {}

    /** EVT-03: una manzana cayó sin ser cosechada e incrementó el contador de descuidos. */
    record ManzanaCayo(UUID id, int caidasTotales) implements EventoJuego {}

    /** EVT-04: el jugador cosechó una manzana y recibió puntos. */
    record ManzanaCosechada(UUID id, int puntos, int puntajeTotal) implements EventoJuego {}

    /** EVT-05: el clima cambió entre SOLEADO y LLUVIA. */
    record ClimaCambio(Clima clima) implements EventoJuego {}

    /** EVT-06: la partida terminó; motivo indica si fue meta, caídas o tiempo. */
    record PartidaTerminada(
            EstadoPartida resultadoFinal,
            MotivoFinPartida motivo,
            int puntajeTotal,
            int caidasTotales
    ) implements EventoJuego {}
}
