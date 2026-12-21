package com.mmdev.cosecha.aplicacion;

import com.mmdev.cosecha.dominio.Clima;
import com.mmdev.cosecha.dominio.EstadoPartida;
import com.mmdev.cosecha.dominio.EventoJuego;
import com.mmdev.cosecha.dominio.MotivoFinPartida;
import com.mmdev.cosecha.dominio.ReglasPartida;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Random;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Pruebas de los casos de uso de simulación sin JavaFX ni reloj real.
 * El tiempo es siempre un parámetro (ahoraMs) y el azar climático se inyecta.
 */
class ServicioSimulacionArbolTest {

    private static ReglasPartida reglasBase() {
        return new ReglasPartida(500, 5, 120_000L, 2_000L, 6_000L, 950L, 0.0);
    }

    /** Fuente aleatoria controlada: nextDouble() devuelve siempre el valor indicado. */
    private static Random azarFijo(double valor) {
        return new Random() {
            @Override
            public double nextDouble() {
                return valor;
            }
        };
    }

    private static <T extends EventoJuego> List<T> filtrar(List<EventoJuego> eventos, Class<T> tipo) {
        return eventos.stream().filter(tipo::isInstance).map(tipo::cast).toList();
    }

    private static boolean contiene(List<EventoJuego> eventos, Class<? extends EventoJuego> tipo) {
        return eventos.stream().anyMatch(tipo::isInstance);
    }

    // ---------- Aparición y clima ----------

    @Test
    void generarManzanaEmiteAparicionYConAzarAltoNoCambiaElClima() {
        ServicioSimulacionArbol servicio = new ServicioSimulacionArbol(reglasBase(), azarFijo(0.99));
        List<EventoJuego> eventos = servicio.generarManzana(0.25, 0.30, 0L);

        assertEquals(1, eventos.size());
        EventoJuego.ManzanaAparecio aparecio = assertInstanceOf(EventoJuego.ManzanaAparecio.class, eventos.get(0));
        assertEquals(0.25, aparecio.x());
        assertEquals(0.30, aparecio.y());
        assertEquals(Clima.SOLEADO, servicio.clima());
        assertEquals(1, servicio.cantidadManzanasActivas());
    }

    @Test
    void generarConAzarBajoAlternaClimaYEmiteAparecioMasCambio() {
        ReglasPartida reglas = new ReglasPartida(500, 5, 120_000L, 2_000L, 6_000L, 950L, 0.08);
        ServicioSimulacionArbol servicio = new ServicioSimulacionArbol(reglas, azarFijo(0.05));

        List<EventoJuego> primero = servicio.generarManzana(0.4, 0.4, 0L);
        assertEquals(2, primero.size());
        assertInstanceOf(EventoJuego.ManzanaAparecio.class, primero.get(0));
        assertEquals(new EventoJuego.ClimaCambio(Clima.LLUVIA), primero.get(1));
        assertEquals(Clima.LLUVIA, servicio.clima());

        List<EventoJuego> segundo = servicio.generarManzana(0.5, 0.5, 950L);
        assertEquals(new EventoJuego.ClimaCambio(Clima.SOLEADO), segundo.get(1));
        assertEquals(Clima.SOLEADO, servicio.clima());
    }

    @Test
    void azarIgualALaProbabilidadNoDisparaElCambioPorqueSeExigeMenorEstricto() {
        ReglasPartida reglas = new ReglasPartida(500, 5, 120_000L, 2_000L, 6_000L, 950L, 0.08);
        ServicioSimulacionArbol servicio = new ServicioSimulacionArbol(reglas, azarFijo(0.08));
        assertEquals(1, servicio.generarManzana(0.4, 0.4, 0L).size());
        assertEquals(Clima.SOLEADO, servicio.clima());
    }

    @Test
    void cambiarAlMismoClimaNoEmiteEvento() {
        ServicioSimulacionArbol servicio = new ServicioSimulacionArbol(reglasBase());
        assertTrue(servicio.cambiarClima(Clima.SOLEADO).isEmpty());
        assertTrue(servicio.cambiarClima(Clima.LLUVIA).contains(new EventoJuego.ClimaCambio(Clima.LLUVIA)));
        assertTrue(servicio.cambiarClima(Clima.LLUVIA).isEmpty());
        assertThrows(NullPointerException.class, () -> servicio.cambiarClima(null));
    }

    // ---------- Maduración, caída y cola de prioridad ----------

    @Test
    void maduraYCaeExactamenteEnSusInstantesYUnaSolaVez() {
        ServicioSimulacionArbol servicio = new ServicioSimulacionArbol(reglasBase());
        UUID id = servicio.generarManzana(0.5, 0.5, 0L).stream()
                .filter(EventoJuego.ManzanaAparecio.class::isInstance)
                .map(EventoJuego.ManzanaAparecio.class::cast)
                .findFirst().orElseThrow().id();

        assertTrue(servicio.avanzarTick(1_999L).isEmpty());
        List<EventoJuego> maduracion = servicio.avanzarTick(2_000L);
        assertEquals(List.of(new EventoJuego.ManzanaMaduro(id)), maduracion);
        assertEquals(0, servicio.caidasTotales());

        assertTrue(servicio.avanzarTick(2_001L).isEmpty(), "la maduración no se repite");
        assertTrue(servicio.avanzarTick(5_999L).isEmpty());
        List<EventoJuego> caida = servicio.avanzarTick(6_000L);
        assertEquals(List.of(new EventoJuego.ManzanaCayo(id, 1)), caida);
        assertEquals(1, servicio.caidasTotales());
        assertEquals(0, servicio.cantidadManzanasActivas());
        assertTrue(servicio.avanzarTick(6_001L).isEmpty());
    }

    @Test
    void tickQueSaltaAlFuturoEmitePrimeroMaduracionYLuegoCaida() {
        ServicioSimulacionArbol servicio = new ServicioSimulacionArbol(reglasBase());
        servicio.generarManzana(0.5, 0.5, 0L);

        List<EventoJuego> eventos = servicio.avanzarTick(6_000L);
        assertEquals(2, eventos.size());
        assertInstanceOf(EventoJuego.ManzanaMaduro.class, eventos.get(0));
        assertInstanceOf(EventoJuego.ManzanaCayo.class, eventos.get(1));
    }

    @Test
    void lazyDeletionNoCuentaCaidaDeManzanaYaCosechada() {
        ServicioSimulacionArbol servicio = new ServicioSimulacionArbol(reglasBase());
        UUID id = servicio.generarManzana(0.5, 0.5, 0L).stream()
                .filter(EventoJuego.ManzanaAparecio.class::isInstance)
                .map(EventoJuego.ManzanaAparecio.class::cast).findFirst().orElseThrow().id();

        List<EventoJuego> cosecha = servicio.intentarCosechar(id);
        assertEquals(1, cosecha.size());
        assertInstanceOf(EventoJuego.ManzanaCosechada.class, cosecha.get(0));

        assertTrue(servicio.avanzarTick(10_000L).isEmpty(), "las entradas viejas se descartan perezosamente");
        assertEquals(0, servicio.caidasTotales());
        assertEquals(0, servicio.cantidadManzanasActivas());
    }

    // ---------- Cosecha y puntaje ----------

    @Test
    void cosecharVerdeSumaDosPuntosAlTotalDeLaPartida() {
        ServicioSimulacionArbol servicio = new ServicioSimulacionArbol(reglasBase());
        UUID id = servicio.generarManzana(0.5, 0.5, 0L).stream()
                .map(e -> ((EventoJuego.ManzanaAparecio) e).id()).findFirst().orElseThrow();

        List<EventoJuego> eventos = servicio.intentarCosechar(id);
        assertEquals(List.of(new EventoJuego.ManzanaCosechada(id, 2, 2)), eventos);
        assertEquals(2, servicio.puntajeTotal());
        assertEquals(EstadoPartida.EN_CURSO, servicio.estadoPartida());
        assertEquals(0, servicio.cantidadManzanasActivas());
    }

    @Test
    void cosecharMaduraSumaDiezPuntos() {
        ServicioSimulacionArbol servicio = new ServicioSimulacionArbol(reglasBase());
        UUID id = servicio.generarManzana(0.5, 0.5, 0L).stream()
                .map(e -> ((EventoJuego.ManzanaAparecio) e).id()).findFirst().orElseThrow();
        servicio.avanzarTick(2_000L);

        List<EventoJuego> eventos = servicio.intentarCosechar(id);
        assertEquals(List.of(new EventoJuego.ManzanaCosechada(id, 10, 10)), eventos);
        assertEquals(10, servicio.puntajeTotal());
    }

    @Test
    void cosecharDosVecesOUnIdInexistenteNoDuplicaPuntos() {
        ServicioSimulacionArbol servicio = new ServicioSimulacionArbol(reglasBase());
        UUID id = servicio.generarManzana(0.5, 0.5, 0L).stream()
                .map(e -> ((EventoJuego.ManzanaAparecio) e).id()).findFirst().orElseThrow();

        assertEquals(1, servicio.intentarCosechar(id).size());
        assertTrue(servicio.intentarCosechar(id).isEmpty());
        assertTrue(servicio.intentarCosechar(UUID.randomUUID()).isEmpty());
        assertTrue(servicio.intentarCosechar(null).isEmpty());
        assertEquals(2, servicio.puntajeTotal());
    }

    @Test
    void noSePuedeCosecharUnaManzanaQueYaCayo() {
        ServicioSimulacionArbol servicio = new ServicioSimulacionArbol(reglasBase());
        UUID id = servicio.generarManzana(0.5, 0.5, 0L).stream()
                .map(e -> ((EventoJuego.ManzanaAparecio) e).id()).findFirst().orElseThrow();
        servicio.avanzarTick(6_000L);

        assertTrue(servicio.intentarCosechar(id).isEmpty());
        assertEquals(0, servicio.puntajeTotal());
        assertEquals(1, servicio.caidasTotales());
    }

    // ---------- Clima: la lluvia hace más difícil el juego ----------

    @Test
    void lluviaAceleraLaCaidaDeLasActivasYLaDerrotaLlegaAlLimite() {
        ReglasPartida reglas = new ReglasPartida(500, 1, 120_000L, 1_000L, 5_000L, 950L, 0.0);
        ServicioSimulacionArbol servicio = new ServicioSimulacionArbol(reglas);
        UUID id = servicio.generarManzana(0.4, 0.4, 0L).stream()
                .map(e -> ((EventoJuego.ManzanaAparecio) e).id()).findFirst().orElseThrow();

        assertEquals(List.of(new EventoJuego.ClimaCambio(Clima.LLUVIA)), servicio.cambiarClima(Clima.LLUVIA));

        List<EventoJuego> antes = servicio.avanzarTick(4_399L);
        assertFalse(contiene(antes, EventoJuego.ManzanaCayo.class), "aún falta 1 ms para la caída acelerada");
        assertEquals(EstadoPartida.EN_CURSO, servicio.estadoPartida());

        List<EventoJuego> limite = servicio.avanzarTick(4_400L);
        List<EventoJuego.ManzanaCayo> caidas = filtrar(limite, EventoJuego.ManzanaCayo.class);
        assertEquals(1, caidas.size());
        assertEquals(id, caidas.get(0).id());
        EventoJuego.PartidaTerminada fin = filtrar(limite, EventoJuego.PartidaTerminada.class).get(0);
        assertEquals(EstadoPartida.PERDIDA, fin.resultadoFinal());
        assertEquals(MotivoFinPartida.LIMITE_DE_CAIDAS, fin.motivo());
        assertEquals(EstadoPartida.PERDIDA, servicio.estadoPartida());
    }

    @Test
    void manzanaQueNaceConLluviaYaTieneLaCaidaAcelerada() {
        ServicioSimulacionArbol servicio = new ServicioSimulacionArbol(reglasBase());
        servicio.cambiarClima(Clima.LLUVIA);
        servicio.generarManzana(0.4, 0.4, 1_000L);

        servicio.avanzarTick(6_399L);
        assertEquals(0, servicio.caidasTotales());
        List<EventoJuego> eventos = servicio.avanzarTick(6_400L);
        assertTrue(contiene(eventos, EventoJuego.ManzanaCayo.class), "1000 + 6000 - 600 = 6400 ms");
        assertEquals(1, servicio.caidasTotales());
    }

    @Test
    void volverASoleadoNoDeshaceLaAceleracionYaSufrida() {
        ServicioSimulacionArbol servicio = new ServicioSimulacionArbol(reglasBase());
        servicio.generarManzana(0.4, 0.4, 0L);
        servicio.cambiarClima(Clima.LLUVIA);
        servicio.cambiarClima(Clima.SOLEADO);

        List<EventoJuego> antes = servicio.avanzarTick(5_399L);
        assertFalse(contiene(antes, EventoJuego.ManzanaCayo.class));
        List<EventoJuego> despues = servicio.avanzarTick(5_400L);
        assertTrue(contiene(despues, EventoJuego.ManzanaCayo.class));
    }

    @Test
    void variasEntradasDeLluviaAdelantanLaCaidaSinBajarDeLaMaduracion() {
        ServicioSimulacionArbol servicio = new ServicioSimulacionArbol(reglasBase());
        servicio.generarManzana(0.4, 0.4, 0L);
        servicio.cambiarClima(Clima.LLUVIA);
        servicio.cambiarClima(Clima.SOLEADO);
        servicio.cambiarClima(Clima.LLUVIA); // segunda entrada: 6000 - 1200 = 4800 ms

        List<EventoJuego> eventos = servicio.avanzarTick(4_800L);
        assertTrue(contiene(eventos, EventoJuego.ManzanaCayo.class));
        assertEquals(1, servicio.caidasTotales());
    }

    @Test
    void laLluviaNoAdelantaLaMaduracion() {
        ServicioSimulacionArbol servicio = new ServicioSimulacionArbol(reglasBase());
        UUID id = servicio.generarManzana(0.4, 0.4, 0L).stream()
                .map(e -> ((EventoJuego.ManzanaAparecio) e).id()).findFirst().orElseThrow();
        servicio.cambiarClima(Clima.LLUVIA);

        assertFalse(contiene(servicio.avanzarTick(1_999L), EventoJuego.ManzanaMaduro.class));
        List<EventoJuego> eventos = servicio.avanzarTick(2_000L);
        assertEquals(List.of(new EventoJuego.ManzanaMaduro(id)), eventos);
    }

    // ---------- Victoria y derrota ----------

    @Test
    void alcanzarLaMetaEmiteCosechaYPartidaTerminadaGanada() {
        ReglasPartida reglas = new ReglasPartida(20, 5, 120_000L, 2_000L, 6_000L, 950L, 0.0);
        ServicioSimulacionArbol servicio = new ServicioSimulacionArbol(reglas);
        UUID primera = servicio.generarManzana(0.4, 0.4, 0L).stream()
                .map(e -> ((EventoJuego.ManzanaAparecio) e).id()).findFirst().orElseThrow();
        UUID segunda = servicio.generarManzana(0.5, 0.5, 0L).stream()
                .map(e -> ((EventoJuego.ManzanaAparecio) e).id()).findFirst().orElseThrow();
        List<EventoJuego> maduraciones = servicio.avanzarTick(2_000L);
        assertEquals(2, filtrar(maduraciones, EventoJuego.ManzanaMaduro.class).size());

        List<EventoJuego> primeraCosecha = servicio.intentarCosechar(primera);
        assertEquals(List.of(new EventoJuego.ManzanaCosechada(primera, 10, 10)), primeraCosecha);
        assertEquals(EstadoPartida.EN_CURSO, servicio.estadoPartida());

        List<EventoJuego> segundaCosecha = servicio.intentarCosechar(segunda);
        assertEquals(2, segundaCosecha.size());
        assertEquals(new EventoJuego.ManzanaCosechada(segunda, 10, 20), segundaCosecha.get(0));
        EventoJuego.PartidaTerminada fin = assertInstanceOf(EventoJuego.PartidaTerminada.class, segundaCosecha.get(1));
        assertEquals(EstadoPartida.GANADA, fin.resultadoFinal());
        assertEquals(MotivoFinPartida.META_ALCANZADA, fin.motivo());
        assertEquals(20, fin.puntajeTotal());
        assertEquals(EstadoPartida.GANADA, servicio.estadoPartida());

        assertTrue(servicio.avanzarTick(200_000L).isEmpty(), "una partida ganada ya no evoluciona");
        assertTrue(servicio.generarManzana(0.2, 0.2, 200_000L).isEmpty());
        assertTrue(servicio.intentarCosechar(primera).isEmpty());
    }

    @Test
    void agotarElTiempoProduceDerrotaConMotivoYTerminaLaPartida() {
        ReglasPartida reglas = new ReglasPartida(500, 5, 1_500L, 2_000L, 6_000L, 950L, 0.0);
        ServicioSimulacionArbol servicio = new ServicioSimulacionArbol(reglas);
        UUID id = servicio.generarManzana(0.4, 0.4, 0L).stream()
                .map(e -> ((EventoJuego.ManzanaAparecio) e).id()).findFirst().orElseThrow();

        assertTrue(servicio.avanzarTick(1_499L).isEmpty());
        List<EventoJuego> eventos = servicio.avanzarTick(1_500L);
        EventoJuego.PartidaTerminada fin = assertInstanceOf(EventoJuego.PartidaTerminada.class, eventos.get(0));
        assertEquals(EstadoPartida.PERDIDA, fin.resultadoFinal());
        assertEquals(MotivoFinPartida.TIEMPO_AGOTADO, fin.motivo());
        assertEquals(0, fin.puntajeTotal());
        assertEquals(0, fin.caidasTotales());
        assertEquals(EstadoPartida.PERDIDA, servicio.estadoPartida());
        assertTrue(servicio.avanzarTick(1_501L).isEmpty());
        assertTrue(servicio.generarManzana(0.2, 0.2, 1_501L).isEmpty());
        assertTrue(servicio.intentarCosechar(id).isEmpty());
    }

    @Test
    void ganarAntesDelLimiteNoSeConvierteEnDerrotaAlPasarLos120Segundos() {
        ReglasPartida reglas = new ReglasPartida(2, 5, 120_000L, 2_000L, 6_000L, 950L, 0.0);
        ServicioSimulacionArbol servicio = new ServicioSimulacionArbol(reglas);
        UUID id = servicio.generarManzana(0.4, 0.4, 0L).stream()
                .map(e -> ((EventoJuego.ManzanaAparecio) e).id()).findFirst().orElseThrow();
        List<EventoJuego> cosecha = servicio.intentarCosechar(id);
        assertTrue(contiene(cosecha, EventoJuego.PartidaTerminada.class));

        assertTrue(servicio.avanzarTick(200_000L).isEmpty());
        assertEquals(EstadoPartida.GANADA, servicio.estadoPartida());
        assertEquals(MotivoFinPartida.META_ALCANZADA, servicio.motivoFin().orElseThrow());
    }

    @Test
    void alLlegarAlLimiteDeCaidasNoSeProcesanMasManzanasEnEseTick() {
        ReglasPartida reglas = new ReglasPartida(500, 2, 120_000L, 1_000L, 5_000L, 950L, 0.0);
        ServicioSimulacionArbol servicio = new ServicioSimulacionArbol(reglas);
        servicio.generarManzana(0.2, 0.2, 0L);
        servicio.generarManzana(0.4, 0.4, 0L);
        servicio.generarManzana(0.6, 0.6, 0L);

        List<EventoJuego> eventos = servicio.avanzarTick(5_000L);
        List<EventoJuego.ManzanaCayo> caidas = filtrar(eventos, EventoJuego.ManzanaCayo.class);
        assertEquals(2, caidas.size());
        assertEquals(2, caidas.get(1).caidasTotales());
        assertEquals(1, filtrar(eventos, EventoJuego.PartidaTerminada.class).size());
        assertEquals(EstadoPartida.PERDIDA, servicio.estadoPartida());
        assertEquals(2, servicio.caidasTotales());
        assertEquals(1, servicio.cantidadManzanasActivas(), "la tercera manzana queda congelada tras el final");
    }

    // ---------- Pausa y validaciones ----------

    @Test
    void pausaIgnoraTicksAparicionesYCosechasHastaReanudar() {
        ServicioSimulacionArbol servicio = new ServicioSimulacionArbol(reglasBase());
        UUID id = servicio.generarManzana(0.5, 0.5, 0L).stream()
                .map(e -> ((EventoJuego.ManzanaAparecio) e).id()).findFirst().orElseThrow();
        servicio.pausar();

        assertEquals(EstadoPartida.PAUSADA, servicio.estadoPartida());
        assertTrue(servicio.avanzarTick(10_000L).isEmpty());
        assertTrue(servicio.intentarCosechar(id).isEmpty());
        assertTrue(servicio.generarManzana(0.2, 0.2, 1_000L).isEmpty());
        assertEquals(0, servicio.caidasTotales());
        assertEquals(1, servicio.cantidadManzanasActivas());

        servicio.reanudar();
        assertEquals(EstadoPartida.EN_CURSO, servicio.estadoPartida());
        List<EventoJuego> eventos = servicio.avanzarTick(2_000L);
        assertEquals(List.of(new EventoJuego.ManzanaMaduro(id)), eventos);
        assertEquals(1, servicio.intentarCosechar(id).size());
    }

    @Test
    void tickNegativoEsRechazadoYAunNoEnCursoNoHaceNada() {
        ServicioSimulacionArbol servicio = new ServicioSimulacionArbol(reglasBase());
        assertThrows(IllegalArgumentException.class, () -> servicio.avanzarTick(-1L));
        // La fábrica existente sigue siendo el punto de entrada normal.
        ServicioSimulacionArbol desdeFabrica = new FabricaPartida().crear(null);
        assertEquals(ReglasPartida.normal(), desdeFabrica.reglas());
        assertTrue(desdeFabrica.avanzarTick(0L).isEmpty());
    }
}
