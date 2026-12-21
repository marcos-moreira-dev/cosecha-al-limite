package com.mmdev.cosecha.infraestructura;

/**
 * Reloj monotónico basado en System.nanoTime() para medir intervalos de juego.
 * A diferencia de System.currentTimeMillis(), no retrocede ni salta ante ajustes de hora del SO/NTP.
 */
public final class RelojMonotonico {
    private final long inicioNs = System.nanoTime();

    public long transcurridoMs() {
        return (System.nanoTime() - inicioNs) / 1_000_000L;
    }
}
