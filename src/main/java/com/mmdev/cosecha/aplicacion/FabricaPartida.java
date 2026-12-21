package com.mmdev.cosecha.aplicacion;

import com.mmdev.cosecha.dominio.ReglasPartida;

/**
 * CU-01 · Iniciar nueva partida.
 *
 * <p>Fábrica simple que instancia una simulación limpia a partir de un snapshot
 * inmutable de reglas. Si se omite el parámetro, aplica las reglas normales de
 * la versión 1.0.1. No es un Singleton: cada llamada devuelve una partida nueva
 * sin estado compartido con las anteriores.</p>
 */
public final class FabricaPartida {
    public ServicioSimulacionArbol crear(ReglasPartida reglas) {
        return new ServicioSimulacionArbol(reglas == null ? ReglasPartida.normal() : reglas);
    }
}
