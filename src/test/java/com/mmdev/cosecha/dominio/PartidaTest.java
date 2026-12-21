package com.mmdev.cosecha.dominio;

import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

/** Pruebas directas del agregado Partida (INV-PAR-01 a INV-PAR-07). */
class PartidaTest {

    private static ReglasPartida reglas(int meta, int maxCaidas, long duracionMs) {
        return new ReglasPartida(meta, maxCaidas, duracionMs, 2_000L, 6_000L, 950L, 0.08);
    }

    @Test
    void naceEnCursoSinPuntosNiCaidasYSoleada() {
        Partida partida = new Partida(reglas(20, 5, 120_000L));
        assertEquals(EstadoPartida.EN_CURSO, partida.estado());
        assertEquals(0, partida.puntajeTotal());
        assertEquals(0, partida.caidasTotales());
        assertEquals(Clima.SOLEADO, partida.clima());
        assertTrue(partida.estaEnCurso());
        assertFalse(partida.estaTerminada());
        assertTrue(partida.motivoFin().isEmpty());
    }

    @Test
    void exigeReglasNoNulas() {
        assertThrows(NullPointerException.class, () -> new Partida(null));
    }

    @Test
    void acumulaCosechasYDeclaraVictoriaAlAlcanzarLaMeta() {
        Partida partida = new Partida(reglas(20, 5, 120_000L));
        UUID primera = UUID.randomUUID();
        UUID segunda = UUID.randomUUID();

        List<EventoJuego> eventos1 = partida.registrarCosecha(new ResultadoCosecha(true, primera, 10, 10));
        assertEquals(1, eventos1.size());
        assertEquals(new EventoJuego.ManzanaCosechada(primera, 10, 10), eventos1.get(0));
        assertEquals(EstadoPartida.EN_CURSO, partida.estado());

        List<EventoJuego> eventos2 = partida.registrarCosecha(new ResultadoCosecha(true, segunda, 10, 20));
        assertEquals(2, eventos2.size());
        assertEquals(new EventoJuego.ManzanaCosechada(segunda, 10, 20), eventos2.get(0));
        EventoJuego.PartidaTerminada fin = assertInstanceOf(EventoJuego.PartidaTerminada.class, eventos2.get(1));
        assertEquals(EstadoPartida.GANADA, fin.resultadoFinal());
        assertEquals(MotivoFinPartida.META_ALCANZADA, fin.motivo());
        assertEquals(20, fin.puntajeTotal());
        assertEquals(0, fin.caidasTotales());
        assertEquals(EstadoPartida.GANADA, partida.estado());
        assertTrue(partida.estaTerminada());
        assertEquals(MotivoFinPartida.META_ALCANZADA, partida.motivoFin().orElseThrow());
    }

    @Test
    void cosechaRechazadaOEnPartidaTerminadaNoAlteraNada() {
        Partida partida = new Partida(reglas(10, 5, 120_000L));
        List<EventoJuego> rechazada = partida.registrarCosecha(
                new ResultadoCosecha(false, UUID.randomUUID(), 0, 0));
        assertTrue(rechazada.isEmpty());
        assertEquals(0, partida.puntajeTotal());

        partida.registrarCosecha(new ResultadoCosecha(true, UUID.randomUUID(), 10, 10));
        assertEquals(EstadoPartida.GANADA, partida.estado());
        List<EventoJuego> posterior = partida.registrarCosecha(
                new ResultadoCosecha(true, UUID.randomUUID(), 10, 20));
        assertTrue(posterior.isEmpty(), "una partida ganada es terminal");
        assertEquals(10, partida.puntajeTotal());
    }

    @Test
    void cadaCaidaCuentaYLaUltimaProduceDerrotaPorLimite() {
        Partida partida = new Partida(reglas(500, 2, 120_000L));
        UUID a = UUID.randomUUID();
        UUID b = UUID.randomUUID();

        List<EventoJuego> primera = partida.registrarCaida(a);
        assertEquals(1, primera.size());
        assertEquals(new EventoJuego.ManzanaCayo(a, 1), primera.get(0));
        assertEquals(EstadoPartida.EN_CURSO, partida.estado());

        List<EventoJuego> segunda = partida.registrarCaida(b);
        assertEquals(2, segunda.size());
        assertEquals(new EventoJuego.ManzanaCayo(b, 2), segunda.get(0));
        EventoJuego.PartidaTerminada fin = assertInstanceOf(EventoJuego.PartidaTerminada.class, segunda.get(1));
        assertEquals(EstadoPartida.PERDIDA, fin.resultadoFinal());
        assertEquals(MotivoFinPartida.LIMITE_DE_CAIDAS, fin.motivo());
        assertEquals(2, fin.caidasTotales());
        assertEquals(2, partida.caidasTotales());

        assertTrue(partida.registrarCaida(UUID.randomUUID()).isEmpty(), "una derrota es terminal");
        assertEquals(2, partida.caidasTotales());
    }

    @Test
    void elTiempoSeAgotaExactamenteEnElLimiteYNoAntes() {
        Partida partida = new Partida(reglas(500, 5, 120_000L));
        assertTrue(partida.finalizarSiSeAgotoElTiempo(119_999L).isEmpty());
        assertEquals(EstadoPartida.EN_CURSO, partida.estado());

        EventoJuego.PartidaTerminada fin = partida.finalizarSiSeAgotoElTiempo(120_000L).orElseThrow();
        assertEquals(EstadoPartida.PERDIDA, fin.resultadoFinal());
        assertEquals(MotivoFinPartida.TIEMPO_AGOTADO, fin.motivo());
        assertEquals(EstadoPartida.PERDIDA, partida.estado());
        assertTrue(partida.finalizarSiSeAgotoElTiempo(120_001L).isEmpty(), "solo se finaliza una vez");
    }

    @Test
    void pausaYReanudacionSoloAplicanEnEstadosValidos() {
        Partida partida = new Partida(reglas(500, 5, 120_000L));
        partida.reanudar();
        assertEquals(EstadoPartida.EN_CURSO, partida.estado(), "reanudar sin pausa no cambia nada");

        partida.pausar();
        assertEquals(EstadoPartida.PAUSADA, partida.estado());
        partida.pausar();
        assertEquals(EstadoPartida.PAUSADA, partida.estado());

        partida.reanudar();
        assertEquals(EstadoPartida.EN_CURSO, partida.estado());

        partida.registrarCosecha(new ResultadoCosecha(true, UUID.randomUUID(), 500, 500));
        assertEquals(EstadoPartida.GANADA, partida.estado());
        partida.pausar();
        assertEquals(EstadoPartida.GANADA, partida.estado(), "una partida terminada no puede pausarse");
    }

    @Test
    void climaSoloCambiaEnCursoYSoloSiEsDistinto() {
        Partida partida = new Partida(reglas(500, 5, 120_000L));
        assertFalse(partida.cambiarClima(Clima.SOLEADO));
        assertTrue(partida.cambiarClima(Clima.LLUVIA));
        assertEquals(Clima.LLUVIA, partida.clima());
        assertFalse(partida.cambiarClima(Clima.LLUVIA));

        partida.pausar();
        assertFalse(partida.cambiarClima(Clima.SOLEADO), "el clima no cambia durante una pausa");
        assertEquals(Clima.LLUVIA, partida.clima());
        assertThrows(NullPointerException.class, () -> partida.cambiarClima(null));
    }
}
