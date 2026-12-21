package com.mmdev.cosecha.dominio;

import java.util.Objects;
import java.util.UUID;

/**
 * Resultado inmutable de intentar cosechar una manzana.
 * Invariante: si no fue cosechada, no puede sumar puntos.
 */
public record ResultadoCosecha(
        boolean cosechada,
        UUID idManzana,
        int puntosGanados,
        int puntajeTotal
) {
    public ResultadoCosecha {
        Objects.requireNonNull(idManzana, "idManzana requerido");
        if (puntosGanados < 0 || puntajeTotal < 0) {
            throw new IllegalArgumentException("Los puntajes no pueden ser negativos");
        }
        if (!cosechada && puntosGanados != 0) {
            throw new IllegalArgumentException("Una cosecha rechazada no puede otorgar puntos");
        }
    }
}
