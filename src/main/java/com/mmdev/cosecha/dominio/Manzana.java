package com.mmdev.cosecha.dominio;

import java.util.Objects;
import java.util.UUID;

/**
 * Entidad de dominio que representa una manzana en el árbol y protege sus
 * propios invariantes (INV-MAN-01 a INV-MAN-05 en docs/dominio/DOMINIO.md).
 *
 * <p>Ciclo de vida unidireccional: VERDE -> MADURA -> CAIDA, o bien
 * (VERDE | MADURA) -> COSECHADA. Los estados CAIDA y COSECHADA son terminales
 * e inmutables. La entidad no conoce JavaFX, el reloj del sistema ni el puntaje
 * total de la partida: recibe el instante actual y el acumulado como datos.</p>
 */
public final class Manzana {
    public static final int PUNTOS_MADURA = 10;
    public static final int PUNTOS_VERDE = 2;

    private final UUID id;
    private final double x;
    private final double y;
    private final long instanteMaduraMs;
    private long instanteCaidaMs;
    private EstadoManzana estado;

    public Manzana(UUID id, double x, double y, long ahoraMs, long tiempoMadurarMs, long tiempoCaerMs) {
        this.id = Objects.requireNonNull(id, "id de manzana requerido");
        this.x = validarCoordenadaNormalizada(x, "x");
        this.y = validarCoordenadaNormalizada(y, "y");
        if (ahoraMs < 0) {
            throw new IllegalArgumentException("ahoraMs no puede ser negativo");
        }
        if (tiempoMadurarMs <= 0) {
            throw new IllegalArgumentException("tiempoMadurarMs debe ser > 0");
        }
        if (tiempoCaerMs <= tiempoMadurarMs) {
            throw new IllegalArgumentException("tiempoCaerMs debe ser > tiempoMadurarMs");
        }
        this.instanteMaduraMs = ahoraMs + tiempoMadurarMs;
        this.instanteCaidaMs = ahoraMs + tiempoCaerMs;
        this.estado = EstadoManzana.VERDE;
    }

    private static double validarCoordenadaNormalizada(double valor, String nombre) {
        if (!Double.isFinite(valor) || valor < 0.0 || valor > 1.0) {
            throw new IllegalArgumentException(nombre + " debe ser un número finito en [0.0, 1.0]");
        }
        return valor;
    }

    /**
     * Adelanta la caída (por ejemplo, al empezar a llover) sin violar el invariante
     * de que una manzana siempre alcanza primero el instante de maduración.
     * Solo afecta a manzanas activas; en estados terminales no tiene efecto.
     */
    public void acelerarCaida(long reduccionMs) {
        if (reduccionMs <= 0) return;
        if (estado == EstadoManzana.VERDE || estado == EstadoManzana.MADURA) {
            this.instanteCaidaMs = Math.max(this.instanteMaduraMs, this.instanteCaidaMs - reduccionMs);
        }
    }

    public EstadoManzana actualizarTiempo(long ahoraMs) {
        if (ahoraMs < 0) {
            throw new IllegalArgumentException("ahoraMs no puede ser negativo");
        }
        if (estado == EstadoManzana.COSECHADA || estado == EstadoManzana.CAIDA) {
            return estado;
        }
        if (ahoraMs >= instanteCaidaMs) {
            estado = EstadoManzana.CAIDA;
        } else if (ahoraMs >= instanteMaduraMs) {
            estado = EstadoManzana.MADURA;
        }
        return estado;
    }

    public ResultadoCosecha intentarCosechar(int puntajeAcumulado) {
        if (puntajeAcumulado < 0) {
            throw new IllegalArgumentException("puntajeAcumulado no puede ser negativo");
        }
        if (estado == EstadoManzana.COSECHADA || estado == EstadoManzana.CAIDA) {
            return new ResultadoCosecha(false, id, 0, puntajeAcumulado);
        }
        int puntos = (estado == EstadoManzana.MADURA) ? PUNTOS_MADURA : PUNTOS_VERDE;
        estado = EstadoManzana.COSECHADA;
        return new ResultadoCosecha(true, id, puntos, puntajeAcumulado + puntos);
    }

    public UUID id() { return id; }
    public double x() { return x; }
    public double y() { return y; }
    public long instanteMaduraMs() { return instanteMaduraMs; }
    public long instanteCaidaMs() { return instanteCaidaMs; }
    public EstadoManzana estado() { return estado; }
}
