package com.mmdev.cosecha.infraestructura;

/**
 * Preferencias personales del cliente (audio y efecto visual de lluvia).
 * Se separan de {@code ReglasPartida}: estas preferencias pueden cambiar en
 * caliente y persistirse, mientras que las reglas de una partida son un
 * snapshot inmutable de dominio.
 */
public record PreferenciasCliente(
        double volumenMusica,
        double volumenEfectos,
        double volumenAmbiente,
        boolean silenciado,
        int densidadLluvia
) {
    public PreferenciasCliente {
        volumenMusica = clamp01(volumenMusica);
        volumenEfectos = clamp01(volumenEfectos);
        volumenAmbiente = clamp01(volumenAmbiente);
        densidadLluvia = Math.max(20, Math.min(400, densidadLluvia));
    }

    public PreferenciasCliente conSilenciado(boolean mute) {
        return new PreferenciasCliente(volumenMusica, volumenEfectos, volumenAmbiente, mute, densidadLluvia);
    }

    public static PreferenciasCliente porDefecto() {
        return new PreferenciasCliente(0.32, 0.72, 0.35, false, 160);
    }

    private static double clamp01(double v) {
        if (!Double.isFinite(v)) return 0.35;
        return Math.max(0.0, Math.min(1.0, v));
    }
}
