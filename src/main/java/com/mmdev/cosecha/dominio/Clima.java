package com.mmdev.cosecha.dominio;

/**
 * Estados climáticos del huerto.
 *
 * <p>La lluvia es la única condición que modifica el juego: al entrar en
 * LLUVIA, las manzanas activas y las que nazcan mientras llueva caen
 * {@value #REDUCCION_CAIDA_LLUVIA_MS} ms antes. La maduración y el puntaje no
 * cambian. Volver a SOLEADO no deshace la prisa ya acumulada por las manzanas
 * existentes.</p>
 */
public enum Clima {
    SOLEADO(0L),
    LLUVIA(600L);

    /** Milisegundos que se adelanta la caída de cada manzana afectada por lluvia. */
    public static final long REDUCCION_CAIDA_LLUVIA_MS = 600L;

    private final long reduccionCaidaMs;

    Clima(long reduccionCaidaMs) {
        this.reduccionCaidaMs = reduccionCaidaMs;
    }

    public long reduccionCaidaMs() {
        return reduccionCaidaMs;
    }
}
