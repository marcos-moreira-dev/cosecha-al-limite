package com.mmdev.cosecha.dominio;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** Pruebas del objeto de valor ReglasPartida (INV-PAR-01 y RGL-01 a RGL-08). */
class ReglasPartidaTest {

    @Test
    void reglasNormalesSonLasAcordadasParaVersion1() {
        ReglasPartida r = ReglasPartida.normal();
        assertEquals(500, r.puntosParaGanar());
        assertEquals(5, r.maxCaidasPermitidas());
        assertEquals(120_000L, r.duracionMaximaMs());
        assertEquals(2_000L, r.tiempoMadurarMs());
        assertEquals(6_000L, r.tiempoCaerMs());
        assertEquals(950L, r.intervaloAparicionMs());
        assertEquals(0.08, r.probabilidadCambioClimatico());
    }

    @Test
    void rechazaPuntajeOMaximoDeCaidasNoPositivos() {
        assertThrows(IllegalArgumentException.class,
                () -> new ReglasPartida(0, 5, 120_000L, 2_000L, 6_000L, 950L, 0.08));
        assertThrows(IllegalArgumentException.class,
                () -> new ReglasPartida(500, 0, 120_000L, 2_000L, 6_000L, 950L, 0.08));
        assertThrows(IllegalArgumentException.class,
                () -> new ReglasPartida(500, -1, 120_000L, 2_000L, 6_000L, 950L, 0.08));
    }

    @Test
    void rechazaDuracionOIntervaloNoPositivos() {
        assertThrows(IllegalArgumentException.class,
                () -> new ReglasPartida(500, 5, 0L, 2_000L, 6_000L, 950L, 0.08));
        assertThrows(IllegalArgumentException.class,
                () -> new ReglasPartida(500, 5, -1L, 2_000L, 6_000L, 950L, 0.08));
        assertThrows(IllegalArgumentException.class,
                () -> new ReglasPartida(500, 5, 120_000L, 2_000L, 6_000L, 0L, 0.08));
        assertThrows(IllegalArgumentException.class,
                () -> new ReglasPartida(500, 5, 120_000L, 2_000L, 6_000L, -5L, 0.08));
    }

    @Test
    void rechazaTiemposDeVidaInvalidos() {
        assertThrows(IllegalArgumentException.class,
                () -> new ReglasPartida(500, 5, 120_000L, 2_000L, 2_000L, 950L, 0.08));
        assertThrows(IllegalArgumentException.class,
                () -> new ReglasPartida(500, 5, 120_000L, 0L, 6_000L, 950L, 0.08));
        assertThrows(IllegalArgumentException.class,
                () -> new ReglasPartida(500, 5, 120_000L, 4_000L, 3_000L, 950L, 0.08));
    }

    @Test
    void aceptaProbabilidadEnLosExtremosPeroRechazaFueraDeRangoONoFinita() {
        assertEquals(0.0, new ReglasPartida(500, 5, 120_000L, 2_000L, 6_000L, 950L, 0.0)
                .probabilidadCambioClimatico());
        assertEquals(1.0, new ReglasPartida(500, 5, 120_000L, 2_000L, 6_000L, 950L, 1.0)
                .probabilidadCambioClimatico());

        assertThrows(IllegalArgumentException.class,
                () -> new ReglasPartida(500, 5, 120_000L, 2_000L, 6_000L, 950L, -0.01));
        assertThrows(IllegalArgumentException.class,
                () -> new ReglasPartida(500, 5, 120_000L, 2_000L, 6_000L, 950L, 1.01));
        assertThrows(IllegalArgumentException.class,
                () -> new ReglasPartida(500, 5, 120_000L, 2_000L, 6_000L, 950L, Double.NaN));
        assertTrue(Double.isFinite(ReglasPartida.normal().probabilidadCambioClimatico()));
    }
}
