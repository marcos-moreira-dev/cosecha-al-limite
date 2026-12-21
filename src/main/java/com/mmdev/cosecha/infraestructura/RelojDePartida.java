package com.mmdev.cosecha.infraestructura;

import java.util.Objects;
import java.util.function.LongSupplier;

/**
 * Reloj de tiempo de juego para una partida.
 *
 * <p>A diferencia del tiempo real monotónico, este reloj puede iniciarse en
 * cero para cada partida y excluye los intervalos en pausa. Es la única
 * autoridad sobre "cuánto tiempo de juego ha transcurrido"; el controlador se
 * limita a pedirle ese valor y a pasar los ticks reales.</p>
 *
 * <p>Para las pruebas unitarias el paso del tiempo se inyecta como un
 * {@link LongSupplier} de nanosegundos: así se comprueban pausas, reinicios y
 * largas esperas sin usar {@code Thread.sleep} ni el reloj de la máquina.</p>
 */
public final class RelojDePartida {
    private static final long NANOS_POR_MILISEGUNDO = 1_000_000L;

    private final LongSupplier nanoTime;
    private boolean iniciado;
    private boolean pausado;
    private long inicioNs;
    private long pausaIniciadaNs;
    private long tiempoPausadoNs;

    /** Reloj normal de producción respaldado por {@link System#nanoTime()}. */
    public RelojDePartida() {
        this(System::nanoTime);
    }

    /** Variante determinista para pruebas del comportamiento temporal. */
    public RelojDePartida(LongSupplier nanoTime) {
        this.nanoTime = Objects.requireNonNull(nanoTime, "nanoTime requerido");
    }

    /**
     * Inicia una partida nueva en el instante real actual y pone a cero el
     * contador, las pausas y cualquier pausa anterior. Llamarlo de nuevo
     * descarta por completo el tiempo transcurrido desde el inicio anterior.
     */
    public void iniciar() {
        inicioNs = nanoTime.getAsLong();
        pausaIniciadaNs = 0L;
        tiempoPausadoNs = 0L;
        pausado = false;
        iniciado = true;
    }

    /** Congela el tiempo de juego. Llamadas repetidas no descuentan dos veces. */
    public void pausar() {
        if (!iniciado || pausado) return;
        pausaIniciadaNs = nanoTime.getAsLong();
        pausado = true;
    }

    /** Reanuda el tiempo de juego acumulando únicamente el intervalo en pausa. */
    public void reanudar() {
        if (!iniciado || !pausado) return;
        long ahoraNs = nanoTime.getAsLong();
        tiempoPausadoNs += Math.max(0L, ahoraNs - pausaIniciadaNs);
        pausado = false;
    }

    /**
     * @return milisegundos de juego transcurridos desde el último {@link #iniciar()},
     *         excluyendo las pausas; 0 si la partida aún no fue iniciada
     */
    public long transcurridoMs() {
        if (!iniciado) return 0L;
        long ahoraNs = pausado ? pausaIniciadaNs : nanoTime.getAsLong();
        long nanosDeJuego = Math.max(0L, ahoraNs - inicioNs - tiempoPausadoNs);
        return nanosDeJuego / NANOS_POR_MILISEGUNDO;
    }

    public boolean estaPausado() {
        return pausado;
    }
}
