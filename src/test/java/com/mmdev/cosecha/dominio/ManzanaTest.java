package com.mmdev.cosecha.dominio;

import org.junit.jupiter.api.Test;

import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Pruebas de las invariantes de la entidad Manzana (INV-MAN-01 a INV-MAN-05).
 * No necesitan JavaFX ni reloj real: el tiempo entra como dato.
 */
class ManzanaTest {

    private static Manzana manzanaNormal() {
        return new Manzana(UUID.randomUUID(), 0.5, 0.5, 0L, 2_000L, 6_000L);
    }

    @Test
    void naceVerdeYMaduraEnElInstanteExacto() {
        Manzana m = manzanaNormal();
        assertEquals(EstadoManzana.VERDE, m.estado());

        m.actualizarTiempo(1_999L);
        assertEquals(EstadoManzana.VERDE, m.estado(), "un milisegundo antes aún está verde");

        m.actualizarTiempo(2_000L);
        assertEquals(EstadoManzana.MADURA, m.estado(), "el instante de maduración es inclusivo");
    }

    @Test
    void maduraYDaMasPuntosQueVerde() {
        Manzana m = manzanaNormal();
        m.actualizarTiempo(2_000L);

        ResultadoCosecha res = m.intentarCosechar(0);
        assertTrue(res.cosechada());
        assertEquals(Manzana.PUNTOS_MADURA, res.puntosGanados());
        assertEquals(Manzana.PUNTOS_MADURA, res.puntajeTotal());
        assertEquals(EstadoManzana.COSECHADA, m.estado());
    }

    @Test
    void cosecharVerdeDaDosPuntosYSoloUnaVez() {
        Manzana m = manzanaNormal();
        ResultadoCosecha primera = m.intentarCosechar(30);

        assertTrue(primera.cosechada());
        assertEquals(Manzana.PUNTOS_VERDE, primera.puntosGanados());
        assertEquals(32, primera.puntajeTotal());
        assertEquals(EstadoManzana.COSECHADA, m.estado());

        ResultadoCosecha segunda = m.intentarCosechar(32);
        assertFalse(segunda.cosechada(), "una manzana ya cosechada no vuelve a dar puntos");
        assertEquals(0, segunda.puntosGanados());
        assertEquals(32, segunda.puntajeTotal());
    }

    @Test
    void caeEnElInstanteExactoYNoPuedeCosecharseDespues() {
        Manzana m = manzanaNormal();
        m.actualizarTiempo(5_999L);
        assertEquals(EstadoManzana.MADURA, m.estado());

        m.actualizarTiempo(6_000L);
        assertEquals(EstadoManzana.CAIDA, m.estado());

        ResultadoCosecha res = m.intentarCosechar(10);
        assertFalse(res.cosechada());
        assertEquals(0, res.puntosGanados());
        assertEquals(10, res.puntajeTotal());
    }

    @Test
    void estadosTerminalesNoCambianConElTiempoNiConLluvia() {
        Manzana cosechada = manzanaNormal();
        cosechada.intentarCosechar(0);
        long caidaTrasCosecha = cosechada.instanteCaidaMs();
        cosechada.actualizarTiempo(100_000L);
        cosechada.acelerarCaida(5_000L);
        assertEquals(EstadoManzana.COSECHADA, cosechada.estado());
        assertEquals(caidaTrasCosecha, cosechada.instanteCaidaMs());

        Manzana caida = manzanaNormal();
        caida.actualizarTiempo(6_000L);
        long caidaOriginal = caida.instanteCaidaMs();
        caida.acelerarCaida(1_000L);
        assertEquals(EstadoManzana.CAIDA, caida.estado());
        assertEquals(caidaOriginal, caida.instanteCaidaMs());
    }

    @Test
    void validaCoordenadasYTiemposEnConstruccion() {
        assertThrows(NullPointerException.class,
                () -> new Manzana(null, 0.5, 0.5, 0L, 2_000L, 6_000L));
        assertThrows(IllegalArgumentException.class,
                () -> new Manzana(UUID.randomUUID(), -0.1, 0.5, 0L, 2_000L, 6_000L));
        assertThrows(IllegalArgumentException.class,
                () -> new Manzana(UUID.randomUUID(), 0.5, 1.2, 0L, 2_000L, 6_000L));
        assertThrows(IllegalArgumentException.class,
                () -> new Manzana(UUID.randomUUID(), Double.NaN, 0.5, 0L, 2_000L, 6_000L));
        assertThrows(IllegalArgumentException.class,
                () -> new Manzana(UUID.randomUUID(), 0.5, Double.POSITIVE_INFINITY, 0L, 2_000L, 6_000L));
        assertThrows(IllegalArgumentException.class,
                () -> new Manzana(UUID.randomUUID(), 0.5, 0.5, -1L, 2_000L, 6_000L));
        assertThrows(IllegalArgumentException.class,
                () -> new Manzana(UUID.randomUUID(), 0.5, 0.5, 0L, 0L, 6_000L));
        assertThrows(IllegalArgumentException.class,
                () -> new Manzana(UUID.randomUUID(), 0.5, 0.5, 0L, 3_000L, 3_000L));
        assertThrows(IllegalArgumentException.class,
                () -> new Manzana(UUID.randomUUID(), 0.5, 0.5, 0L, 4_000L, 3_000L));
    }

    @Test
    void acelerarCaidaAdelantaPeroNuncaAntesDeMadurar() {
        Manzana m = new Manzana(UUID.randomUUID(), 0.4, 0.4, 1_000L, 2_000L, 5_000L);
        assertEquals(6_000L, m.instanteCaidaMs());

        m.acelerarCaida(600L);
        assertEquals(5_400L, m.instanteCaidaMs());

        m.acelerarCaida(10_000L);
        assertEquals(m.instanteMaduraMs(), m.instanteCaidaMs(), "la caída nunca antecede a la maduración");
        assertEquals(3_000L, m.instanteMaduraMs());
    }

    @Test
    void reduccionNoPositivaNoAlteraLaCaida() {
        Manzana m = manzanaNormal();
        m.acelerarCaida(0L);
        m.acelerarCaida(-500L);
        assertEquals(6_000L, m.instanteCaidaMs());
    }

    @Test
    void rechazaPuntajeNegativoTiempoNegativoYResultadoInconsistente() {
        Manzana m = manzanaNormal();
        assertThrows(IllegalArgumentException.class, () -> m.actualizarTiempo(-10L));
        assertThrows(IllegalArgumentException.class, () -> m.intentarCosechar(-1));
        assertThrows(IllegalArgumentException.class,
                () -> new ResultadoCosecha(false, UUID.randomUUID(), 5, 5));
        assertThrows(IllegalArgumentException.class,
                () -> new ResultadoCosecha(true, UUID.randomUUID(), -1, 0));
        assertThrows(NullPointerException.class,
                () -> new ResultadoCosecha(true, null, 2, 2));
    }
}
