package com.mmdev.cosecha.dominio;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.UUID;

/**
 * Agregado de dominio que representa el progreso de una partida.
 *
 * <p>Es la única autoridad sobre el puntaje total, las caídas acumuladas, el
 * clima, el estado y el motivo de finalización. La capa de aplicación le pide
 * que registre hechos ya validados por las manzanas; nunca modifica esos
 * contadores directamente.</p>
 *
 * <p>Invariantes principales (docs/dominio/DOMINIO.md):</p>
 * <ul>
 *   <li>INV-PAR-01: las reglas son un snapshot inmutable y válido.</li>
 *   <li>INV-PAR-02: toda partida nace EN_CURSO, con 0 puntos, 0 caídas y SOLEADO.</li>
 *   <li>INV-PAR-03: el puntaje nunca disminuye; las caídas solo aumentan.</li>
 *   <li>INV-PAR-04: al alcanzar la meta se pasa a GANADA una sola vez.</li>
 *   <li>INV-PAR-05: al alcanzar el máximo de caídas se pasa a PERDIDA.</li>
 *   <li>INV-PAR-06: al agotarse el tiempo sin ganar se pasa a PERDIDA.</li>
 *   <li>INV-PAR-07: GANADA y PERDIDA son terminales; PAUSADA solo congela.</li>
 * </ul>
 */
public final class Partida {

    private final ReglasPartida reglas;
    private EstadoPartida estado = EstadoPartida.EN_CURSO;
    private MotivoFinPartida motivoFin;
    private Clima clima = Clima.SOLEADO;
    private int puntajeTotal = 0;
    private int caidasTotales = 0;

    public Partida(ReglasPartida reglas) {
        this.reglas = Objects.requireNonNull(reglas, "reglas requeridas");
    }

    /**
     * CU-03 · Registrar una cosecha exitosa.
     * Precondición: la partida está EN_CURSO y la manzana ya fue marcada como
     * COSECHADA por {@link Manzana#intentarCosechar()}.
     * Postcondición: Partida suma los puntos a su propio total y, si alcanza la
     * meta, pasa a GANADA y añade EVT-06. El resultado de la manzana nunca
     * informa un total acumulado.
     */
    public List<EventoJuego> registrarCosecha(ResultadoCosecha resultado) {
        Objects.requireNonNull(resultado, "resultado de cosecha requerido");
        if (estado != EstadoPartida.EN_CURSO || !resultado.cosechada()) {
            return List.of();
        }
        puntajeTotal += resultado.puntosGanados();
        List<EventoJuego> eventos = new ArrayList<>();
        eventos.add(new EventoJuego.ManzanaCosechada(
                resultado.idManzana(), resultado.puntosGanados(), puntajeTotal));

        if (puntajeTotal >= reglas.puntosParaGanar()) {
            estado = EstadoPartida.GANADA;
            motivoFin = MotivoFinPartida.META_ALCANZADA;
            eventos.add(eventoTerminada());
        }
        return List.copyOf(eventos);
    }

    /**
     * CU-04 · Registrar que una manzana activa llegó al suelo.
     * Precondición: la partida está EN_CURSO. Cada llamada cuenta exactamente
     * un descuido. Si se alcanza el máximo, la partida termina en PERDIDA.
     */
    public List<EventoJuego> registrarCaida(UUID idManzana) {
        Objects.requireNonNull(idManzana, "id de manzana requerido");
        if (estado != EstadoPartida.EN_CURSO) {
            return List.of();
        }
        caidasTotales++;
        List<EventoJuego> eventos = new ArrayList<>();
        eventos.add(new EventoJuego.ManzanaCayo(idManzana, caidasTotales));
        if (caidasTotales >= reglas.maxCaidasPermitidas()) {
            estado = EstadoPartida.PERDIDA;
            motivoFin = MotivoFinPartida.LIMITE_DE_CAIDAS;
            eventos.add(eventoTerminada());
        }
        return List.copyOf(eventos);
    }

    /**
     * CU-04 · Comprobar el límite de tiempo de la partida.
     * El instante límite pertenece a la derrota: si a los 120 000 ms todavía no
     * se alcanzó la meta, la partida termina por TIEMPO_AGOTADO.
     */
    public Optional<EventoJuego.PartidaTerminada> finalizarSiSeAgotoElTiempo(long ahoraMs) {
        if (estado != EstadoPartida.EN_CURSO || ahoraMs < reglas.duracionMaximaMs()) {
            return Optional.empty();
        }
        estado = EstadoPartida.PERDIDA;
        motivoFin = MotivoFinPartida.TIEMPO_AGOTADO;
        return Optional.of(eventoTerminada());
    }

    /**
     * CU-05 · Cambiar el clima de una partida en curso.
     * @return true solo si el clima existía y era distinto; false si no hubo cambio
     */
    public boolean cambiarClima(Clima nuevoClima) {
        Objects.requireNonNull(nuevoClima, "clima requerido");
        if (estado != EstadoPartida.EN_CURSO || clima == nuevoClima) {
            return false;
        }
        clima = nuevoClima;
        return true;
    }

    /** CU-06 · Pausar; solo una partida en curso puede pausarse. */
    public void pausar() {
        if (estado == EstadoPartida.EN_CURSO) {
            estado = EstadoPartida.PAUSADA;
        }
    }

    /** CU-07 · Reanudar; solo una partida pausada puede reanudarse. */
    public void reanudar() {
        if (estado == EstadoPartida.PAUSADA) {
            estado = EstadoPartida.EN_CURSO;
        }
    }

    private EventoJuego.PartidaTerminada eventoTerminada() {
        return new EventoJuego.PartidaTerminada(estado, motivoFin, puntajeTotal, caidasTotales);
    }

    public ReglasPartida reglas() { return reglas; }
    public EstadoPartida estado() { return estado; }
    public Clima clima() { return clima; }
    public int puntajeTotal() { return puntajeTotal; }
    public int caidasTotales() { return caidasTotales; }
    public Optional<MotivoFinPartida> motivoFin() { return Optional.ofNullable(motivoFin); }
    public boolean estaEnCurso() { return estado == EstadoPartida.EN_CURSO; }
    public boolean estaTerminada() {
        return estado == EstadoPartida.GANADA || estado == EstadoPartida.PERDIDA;
    }
}
