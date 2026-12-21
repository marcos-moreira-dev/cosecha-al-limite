package com.mmdev.cosecha.dominio;

/**
 * Explica por qué terminó una partida. Forma parte del hecho de dominio
 * {@link EventoJuego.PartidaTerminada}; la interfaz puede usarlo para dar un
 * mensaje claro al jugador sin inspeccionar contadores por su cuenta.
 */
public enum MotivoFinPartida {
    META_ALCANZADA,
    LIMITE_DE_CAIDAS,
    TIEMPO_AGOTADO
}
