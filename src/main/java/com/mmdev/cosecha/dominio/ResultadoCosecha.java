package com.mmdev.cosecha.dominio;

import java.util.Objects;
import java.util.UUID;

/**
 * Resultado inmutable de intentar cosechar una manzana.
 *
 * <p>Solo describe el efecto de la intención sobre la manzana: si se cosechó,
 * cuál era su identidad y cuántos puntos vale. No conoce el total de la
 * partida; sumar ese total es responsabilidad de {@link Partida}.</p>
 *
 * <p>Invariantes: un intento rechazado no otorga puntos y un intento exitoso
 * otorga una cantidad positiva.</p>
 */
public record ResultadoCosecha(
        boolean cosechada,
        UUID idManzana,
        int puntosGanados
) {
    public ResultadoCosecha {
        Objects.requireNonNull(idManzana, "idManzana requerido");
        if (puntosGanados < 0) {
            throw new IllegalArgumentException("puntosGanados no puede ser negativo");
        }
        if (!cosechada && puntosGanados != 0) {
            throw new IllegalArgumentException("Una cosecha rechazada no puede otorgar puntos");
        }
        if (cosechada && puntosGanados == 0) {
            throw new IllegalArgumentException("Una cosecha exitosa debe otorgar puntos");
        }
    }
}
