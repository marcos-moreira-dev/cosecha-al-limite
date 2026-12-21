package com.mmdev.cosecha.aplicacion;

import com.mmdev.cosecha.dominio.Clima;
import com.mmdev.cosecha.dominio.EstadoManzana;
import com.mmdev.cosecha.dominio.EstadoPartida;
import com.mmdev.cosecha.dominio.EventoJuego;
import com.mmdev.cosecha.dominio.Manzana;
import com.mmdev.cosecha.dominio.MotivoFinPartida;
import com.mmdev.cosecha.dominio.Partida;
import com.mmdev.cosecha.dominio.ReglasPartida;
import com.mmdev.cosecha.dominio.ResultadoCosecha;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.PriorityQueue;
import java.util.Random;
import java.util.UUID;

/**
 * Capa de aplicación: orquesta los casos de uso del juego y programa el paso
 * del tiempo. Las reglas de puntaje, victoria, derrota y clima viven en el
 * dominio; aquí solo se coordinan colecciones y se traducen hechos en eventos.
 *
 * <p>Estructuras de datos (ver docs/arquitectura/ARQUITECTURA.md):</p>
 * <ul>
 *   <li>{@link HashMap} UUID → Manzana: cosechar un clic concreto es O(1) promedio.</li>
 *   <li>{@link PriorityQueue} de vencimientos: saber qué madura o cae después es
 *       O(1) para consultar la cima y O(log n) por cada entrada insertada o extraída.
 *       Programamos tanto MADURACION como CAIDA, de modo que un tick normal no
 *       recorre todas las manzanas activas.</li>
 *   <li>Eliminación perezosa (lazy deletion): quitar un elemento arbitrario de un
 *       heap es O(n). En vez de eso se deja la entrada vieja y se descarta cuando
 *       sale de la cima si su instante ya no coincide o la manzana desapareció.
 *       La lluvia crea entradas de caída nuevas y deja obsoletas las anteriores.</li>
 * </ul>
 *
 * <p>Casos de uso (docs/dominio/DOMINIO.md): CU-02 generar manzana,
 * CU-03 cosechar manzana, CU-04 avanzar simulación, CU-05 cambiar clima,
 * CU-06 pausar, CU-07 reanudar.</p>
 */
public final class ServicioSimulacionArbol {

    /** Tipos de vencimiento programados. El orden del enum desempata maduración antes que caída. */
    private enum TipoVencimiento {
        MADURACION,
        CAIDA
    }

    /** Entrada inmutable del heap: nunca se modifica mientras vive en la cola. */
    private record EntradaVencimiento(UUID idManzana, TipoVencimiento tipo, long instanteMs) {}

    private static final Comparator<EntradaVencimiento> ORDEN_DE_VENCIMIENTO =
            Comparator.comparingLong(EntradaVencimiento::instanteMs)
                    .thenComparing(EntradaVencimiento::tipo);

    private final Partida partida;
    private final Map<UUID, Manzana> manzanasActivas = new HashMap<>();
    private final PriorityQueue<EntradaVencimiento> colaVencimientos =
            new PriorityQueue<>(ORDEN_DE_VENCIMIENTO);
    private final Random azarClimatico;

    /** CU-01 / CU-02: construcción normal con una fuente aleatoria no sembrada. */
    public ServicioSimulacionArbol(ReglasPartida reglas) {
        this(reglas, new Random());
    }

    /**
     * Variante para pruebas deterministas del clima. La fuente aleatoria es una
     * dependencia inyectada; el dominio sigue sin conocer Random.
     */
    public ServicioSimulacionArbol(ReglasPartida reglas, Random azarClimatico) {
        Objects.requireNonNull(reglas, "reglas requeridas");
        this.azarClimatico = Objects.requireNonNull(azarClimatico, "azarClimatico requerido");
        this.partida = new Partida(reglas);
    }

    /**
     * CU-02 · Generar una manzana nueva.
     *
     * <p>Precondición: la partida está EN_CURSO. La posición normalizada la
     * propone la presentación a partir del follaje visible y viaja como dato;
     * el dominio la valida y la conserva. Si el clima es LLUVIA, la manzana nace
     * con la caída ya acelerada. Después de crearla se hace la única tirada de
     * clima del juego: con probabilidad {@code probabilidadCambioClimatico} se
     * alterna SOLEADO ↔ LLUVIA (CU-05).</p>
     *
     * @return EVT-01 y, si el clima cambió, también EVT-05
     */
    public List<EventoJuego> generarManzana(double x, double y, long ahoraMs) {
        if (!partida.estaEnCurso()) {
            return List.of();
        }
        Manzana manzana = new Manzana(
                UUID.randomUUID(), x, y, ahoraMs,
                partida.reglas().tiempoMadurarMs(), partida.reglas().tiempoCaerMs());

        if (partida.clima() == Clima.LLUVIA) {
            manzana.acelerarCaida(Clima.LLUVIA.reduccionCaidaMs());
        }
        manzanasActivas.put(manzana.id(), manzana);
        programarVencimientos(manzana);

        List<EventoJuego> eventos = new ArrayList<>();
        eventos.add(new EventoJuego.ManzanaAparecio(manzana.id(), manzana.x(), manzana.y()));

        if (azarClimatico.nextDouble() < partida.reglas().probabilidadCambioClimatico()) {
            Clima siguiente = (partida.clima() == Clima.LLUVIA) ? Clima.SOLEADO : Clima.LLUVIA;
            eventos.addAll(cambiarClima(siguiente));
        }
        return List.copyOf(eventos);
    }

    /**
     * CU-05 · Cambiar el clima de la partida en curso.
     *
     * <p>Al entrar en LLUVIA se acelera la caída de todas las manzanas activas
     * y se programan nuevas entradas de caída; las anteriores quedan obsoletas y
     * se ignoran perezosamente. Pasar a SOLEADO no restaura el tiempo perdido.</p>
     *
     * @return lista vacía si no hubo cambio; si cambió, EVT-05
     */
    public List<EventoJuego> cambiarClima(Clima nuevoClima) {
        Objects.requireNonNull(nuevoClima, "nuevoClima requerido");
        if (!partida.estaEnCurso() || !partida.cambiarClima(nuevoClima)) {
            return List.of();
        }
        if (nuevoClima == Clima.LLUVIA) {
            for (Manzana manzana : manzanasActivas.values()) {
                long caidaAnteriorMs = manzana.instanteCaidaMs();
                manzana.acelerarCaida(nuevoClima.reduccionCaidaMs());
                if (manzana.instanteCaidaMs() < caidaAnteriorMs) {
                    colaVencimientos.add(new EntradaVencimiento(
                            manzana.id(), TipoVencimiento.CAIDA, manzana.instanteCaidaMs()));
                }
            }
        }
        return List.of(new EventoJuego.ClimaCambio(nuevoClima));
    }

    /** CU-06 · Pausar la partida; los ticks y cosechas se ignoran mientras esté pausada. */
    public void pausar() {
        partida.pausar();
    }

    /** CU-07 · Reanudar la partida pausada. */
    public void reanudar() {
        partida.reanudar();
    }

    /**
     * CU-04 · Avanzar la simulación hasta {@code ahoraMs}.
     *
     * <p>Procesa únicamente los vencimientos cuyo instante <= ahoraMs (o el
     * límite de tiempo, lo que ocurra primero). Un vencimiento de MADURACION
     * cambia VERDE → MADURA y emite EVT-02. Un vencimiento de CAIDA cambia la
     * manzana a CAIDA, la retira, registra el descuido y emite EVT-03; si se
     * alcanza el máximo de caídas se añade EVT-06 y se detiene el proceso. Al
     * final, si se agotó el tiempo sin otro final, se emite EVT-06 por
     * TIEMPO_AGOTADO. El método es determinista respecto a {@code ahoraMs} y a
     * los datos; no consulta el reloj del sistema.</p>
     *
     * @throws IllegalArgumentException si ahoraMs es negativo
     */
    public List<EventoJuego> avanzarTick(long ahoraMs) {
        if (ahoraMs < 0) {
            throw new IllegalArgumentException("ahoraMs no puede ser negativo");
        }
        if (!partida.estaEnCurso()) {
            return List.of();
        }

        long limiteMs = partida.reglas().duracionMaximaMs();
        long ahoraEfectivoMs = Math.min(ahoraMs, limiteMs);
        List<EventoJuego> eventos = new ArrayList<>();

        while (!colaVencimientos.isEmpty() && colaVencimientos.peek().instanteMs() <= ahoraEfectivoMs) {
            EntradaVencimiento entrada = colaVencimientos.poll();
            Manzana manzana = manzanasActivas.get(entrada.idManzana());

            // Lazy deletion: la manzana ya se cosechó o cayó con otra entrada.
            if (manzana == null) {
                continue;
            }

            if (entrada.tipo() == TipoVencimiento.MADURACION) {
                procesarVencimientoMaduracion(entrada, manzana, eventos);
            } else {
                procesarVencimientoCaida(entrada, manzana, eventos);
                if (partida.estaTerminada()) {
                    return List.copyOf(eventos);
                }
            }
        }

        if (partida.estaEnCurso()) {
            partida.finalizarSiSeAgotoElTiempo(ahoraMs).ifPresent(eventos::add);
        }
        return List.copyOf(eventos);
    }

    private void procesarVencimientoMaduracion(
            EntradaVencimiento entrada,
            Manzana manzana,
            List<EventoJuego> eventos
    ) {
        // La maduración no se reprograma en v1; la comprobación documenta la invariante.
        if (entrada.instanteMs() != manzana.instanteMaduraMs()) {
            return;
        }
        EstadoManzana antes = manzana.estado();
        // Se aplica en el instante programado, no en el momento del tick: si un frame
        // se retrasó varios segundos, los hechos se reconstruyen en orden cronológico.
        EstadoManzana despues = manzana.actualizarTiempo(entrada.instanteMs());
        if (antes == EstadoManzana.VERDE && despues == EstadoManzana.MADURA) {
            eventos.add(new EventoJuego.ManzanaMaduro(manzana.id()));
        }
    }

    private void procesarVencimientoCaida(
            EntradaVencimiento entrada,
            Manzana manzana,
            List<EventoJuego> eventos
    ) {
        // Entrada obsoleta: la lluvia ya había programado una caída más temprana.
        if (entrada.instanteMs() != manzana.instanteCaidaMs()) {
            return;
        }
        EstadoManzana despues = manzana.actualizarTiempo(entrada.instanteMs());
        if (despues == EstadoManzana.CAIDA) {
            manzanasActivas.remove(manzana.id());
            eventos.addAll(partida.registrarCaida(manzana.id()));
        }
    }

    /**
     * CU-03 · Intentar cosechar la manzana indicada por el clic del jugador.
     *
     * <p>Precondiciones: partida EN_CURSO, id no nulo y manzana activa. La
     * manzana decide si es cosechable y cuántos puntos vale; Partida actualiza
     * el total y decide si se alcanzó la victoria. Un id inexistente, una
     * manzana ya caída/cosechada, la pausa o el fin de partida no producen
     * efectos ni eventos.</p>
     *
     * @return EVT-04 y, si se alcanzó la meta, también EVT-06
     */
    public List<EventoJuego> intentarCosechar(UUID idManzana) {
        if (idManzana == null || !partida.estaEnCurso()) {
            return List.of();
        }
        Manzana manzana = manzanasActivas.get(idManzana);
        if (manzana == null) {
            return List.of();
        }

        ResultadoCosecha resultado = manzana.intentarCosechar(partida.puntajeTotal());
        if (!resultado.cosechada()) {
            return List.of();
        }
        manzanasActivas.remove(idManzana);
        return partida.registrarCosecha(resultado);
    }

    private void programarVencimientos(Manzana manzana) {
        colaVencimientos.add(new EntradaVencimiento(
                manzana.id(), TipoVencimiento.MADURACION, manzana.instanteMaduraMs()));
        colaVencimientos.add(new EntradaVencimiento(
                manzana.id(), TipoVencimiento.CAIDA, manzana.instanteCaidaMs()));
    }

    public ReglasPartida reglas() { return partida.reglas(); }
    public EstadoPartida estadoPartida() { return partida.estado(); }
    public Clima clima() { return partida.clima(); }
    public int puntajeTotal() { return partida.puntajeTotal(); }
    public int caidasTotales() { return partida.caidasTotales(); }
    public Optional<MotivoFinPartida> motivoFin() { return partida.motivoFin(); }
    public int cantidadManzanasActivas() { return manzanasActivas.size(); }
}
