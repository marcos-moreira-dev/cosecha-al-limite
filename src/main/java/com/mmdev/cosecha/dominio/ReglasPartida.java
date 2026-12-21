package com.mmdev.cosecha.dominio;

/**
 * Snapshot inmutable de los parámetros cuantitativos configurables de una partida.
 *
 * <p>Se valida al construir y no cambia mientras la partida está en curso:
 * cualquier edición en Configuración se convierte en un snapshot nuevo para la
 * siguiente partida. Los valores por defecto son la especificación de dominio
 * v1.0.1 de Cosecha al Límite.</p>
 *
 * @param puntosParaGanar puntaje que debe alcanzar el jugador para ganar
 * @param maxCaidasPermitidas número de manzanas que pueden caer antes de perder
 * @param duracionMaximaMs tiempo máximo de una partida antes de perder por tiempo
 * @param tiempoMadurarMs tiempo desde la aparición hasta pasar de VERDE a MADURA
 * @param tiempoCaerMs tiempo desde la aparición hasta caer al suelo
 * @param intervaloAparicionMs cadencia con la que el juego crea una manzana nueva
 * @param probabilidadCambioClimatico probabilidad [0,1] de alternar el clima en cada aparición
 */
public record ReglasPartida(
        int puntosParaGanar,
        int maxCaidasPermitidas,
        long duracionMaximaMs,
        long tiempoMadurarMs,
        long tiempoCaerMs,
        long intervaloAparicionMs,
        double probabilidadCambioClimatico
) {
    public ReglasPartida {
        if (puntosParaGanar <= 0) {
            throw new IllegalArgumentException("puntosParaGanar debe ser > 0");
        }
        if (maxCaidasPermitidas <= 0) {
            throw new IllegalArgumentException("maxCaidasPermitidas debe ser > 0");
        }
        if (duracionMaximaMs <= 0) {
            throw new IllegalArgumentException("duracionMaximaMs debe ser > 0");
        }
        if (tiempoMadurarMs <= 0 || tiempoCaerMs <= tiempoMadurarMs) {
            throw new IllegalArgumentException("Los tiempos deben cumplir 0 < tiempoMadurarMs < tiempoCaerMs");
        }
        if (intervaloAparicionMs <= 0) {
            throw new IllegalArgumentException("intervaloAparicionMs debe ser > 0");
        }
        if (!Double.isFinite(probabilidadCambioClimatico)
                || probabilidadCambioClimatico < 0.0
                || probabilidadCambioClimatico > 1.0) {
            throw new IllegalArgumentException("probabilidadCambioClimatico fuera de [0, 1]");
        }
    }

    /**
     * Reglas oficiales de la versión 1.0.1.
     * Ver docs/dominio/DOMINIO.md (RGL-01 a RGL-12) antes de modificarlas.
     */
    public static ReglasPartida normal() {
        return new ReglasPartida(
                500,      // meta de puntos
                5,        // la quinta caída termina la partida
                120_000L, // dos minutos como máximo
                2_000L,   // una manzana madura a los 2 segundos
                6_000L,   // cae a los 6 segundos si nadie la cosecha
                950L,     // aparece una nueva manzana cada 950 ms
                0.08      // 8 % de probabilidad de alternar clima en cada aparición
        );
    }
}
