package com.mmdev.cosecha.infraestructura;

import org.junit.jupiter.api.Test;

import java.util.concurrent.atomic.AtomicLong;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Pruebas deterministas del reloj de partida. El tiempo se simula avanzando
 * un contador en nanosegundos; no se duerme ni se consulta el reloj real.
 */
class RelojDePartidaTest {
    private static final long UN_MILISEGUNDO_NS = 1_000_000L;
    private static final long UN_SEGUNDO_NS = 1_000_000_000L;

    private final AtomicLong ahoraNs = new AtomicLong(900_000L * UN_MILISEGUNDO_NS);
    private final RelojDePartida reloj = new RelojDePartida(ahoraNs::get);

    private void avanzarMs(long ms) {
        ahoraNs.addAndGet(ms * UN_MILISEGUNDO_NS);
    }

    @Test
    void esperarEnElMenuNoConsumeTiempoDeLaPrimeraPartida() {
        avanzarMs(30_000L); // la aplicación estuvo 30 s en la portada
        assertEquals(0L, reloj.transcurridoMs(), "antes de iniciar no existe tiempo de partida");

        reloj.iniciar();
        assertEquals(0L, reloj.transcurridoMs(), "la primera partida debe comenzar en cero");

        avanzarMs(1_000L);
        assertEquals(1_000L, reloj.transcurridoMs());
    }

    @Test
    void iniciarOtraPartidaDescartaTodoElTiempoAnteriorInclusoSiEstaPausada() {
        reloj.iniciar();
        avanzarMs(150_000L);
        assertEquals(150_000L, reloj.transcurridoMs());
        reloj.pausar();
        avanzarMs(20_000L);
        assertTrue(reloj.estaPausado());

        reloj.iniciar();
        assertFalse(reloj.estaPausado(), "una partida nueva no hereda la pausa anterior");
        assertEquals(0L, reloj.transcurridoMs());

        avanzarMs(250L);
        assertEquals(250L, reloj.transcurridoMs());
    }

    @Test
    void laPausaCongelaElTiempoYReanudarSoloDescuentaEseIntervalo() {
        reloj.iniciar();
        avanzarMs(5_000L);
        assertEquals(5_000L, reloj.transcurridoMs());

        reloj.pausar();
        avanzarMs(90_000L);
        assertEquals(5_000L, reloj.transcurridoMs(), "el tiempo real en pausa no es tiempo de juego");
        assertTrue(reloj.estaPausado());

        reloj.reanudar();
        assertFalse(reloj.estaPausado());
        assertEquals(5_000L, reloj.transcurridoMs(), "reanudar no descuenta tiempo activo");

        avanzarMs(2_000L);
        assertEquals(7_000L, reloj.transcurridoMs());
    }

    @Test
    void pausarDosVecesNoDuplicaElDescuento() {
        reloj.iniciar();
        avanzarMs(1_000L);
        reloj.pausar();
        avanzarMs(10_000L);
        long pausaIniciadaOriginal = ahoraNs.get();
        reloj.pausar(); // repetir la orden no debe reiniciar el inicio de la pausa
        assertEquals(pausaIniciadaOriginal, ahoraNs.get());
        reloj.reanudar();
        avanzarMs(1_000L);
        assertEquals(2_000L, reloj.transcurridoMs());
    }

    @Test
    void reanudarSinEstarPausadoYPausarAntesDeIniciarSonInocuos() {
        reloj.pausar();
        assertFalse(reloj.estaPausado(), "el reloj no iniciado no puede quedar pausado");
        assertEquals(0L, reloj.transcurridoMs());

        reloj.iniciar();
        reloj.reanudar();
        avanzarMs(1_000L);
        assertEquals(1_000L, reloj.transcurridoMs());
    }

    @Test
    void convierteNanosegundosAMilisegundosSinRedondearHaciaArriba() {
        reloj.iniciar();
        ahoraNs.addAndGet(1_999_999L);
        assertEquals(1L, reloj.transcurridoMs());
        ahoraNs.addAndGet(1L);
        assertEquals(2L, reloj.transcurridoMs());
    }
}
