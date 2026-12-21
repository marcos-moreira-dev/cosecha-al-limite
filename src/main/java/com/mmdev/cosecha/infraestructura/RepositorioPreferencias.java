package com.mmdev.cosecha.infraestructura;

import java.util.prefs.Preferences;

/**
 * Adaptador de persistencia local de las preferencias del cliente usando
 * {@link Preferences}. Si el almacén del sistema operativo falla o no está
 * disponible, se degrada a los valores por defecto sin impedir jugar.
 */
public final class RepositorioPreferencias {
    private static final String CLAVE_VOLUMEN_MUSICA = "volumenMusica";
    private static final String CLAVE_VOLUMEN_EFECTOS = "volumenEfectos";
    private static final String CLAVE_VOLUMEN_AMBIENTE = "volumenAmbiente";
    private static final String CLAVE_SILENCIADO = "silenciado";
    private static final String CLAVE_DENSIDAD_LLUVIA = "densidadLluvia";

    private final Preferences prefs = Preferences.userNodeForPackage(RepositorioPreferencias.class);

    public PreferenciasCliente cargar() {
        try {
            PreferenciasCliente def = PreferenciasCliente.porDefecto();
            double volMusica = prefs.getDouble(CLAVE_VOLUMEN_MUSICA, def.volumenMusica());
            double volEfectos = prefs.getDouble(CLAVE_VOLUMEN_EFECTOS, def.volumenEfectos());
            double volAmbiente = prefs.getDouble(CLAVE_VOLUMEN_AMBIENTE, def.volumenAmbiente());
            boolean mute = prefs.getBoolean(CLAVE_SILENCIADO, def.silenciado());
            int lluvia = prefs.getInt(CLAVE_DENSIDAD_LLUVIA, def.densidadLluvia());
            return new PreferenciasCliente(volMusica, volEfectos, volAmbiente, mute, lluvia);
        } catch (Exception ex) {
            return PreferenciasCliente.porDefecto();
        }
    }

    public void guardar(PreferenciasCliente p) {
        try {
            prefs.putDouble(CLAVE_VOLUMEN_MUSICA, p.volumenMusica());
            prefs.putDouble(CLAVE_VOLUMEN_EFECTOS, p.volumenEfectos());
            prefs.putDouble(CLAVE_VOLUMEN_AMBIENTE, p.volumenAmbiente());
            prefs.putBoolean(CLAVE_SILENCIADO, p.silenciado());
            prefs.putInt(CLAVE_DENSIDAD_LLUVIA, p.densidadLluvia());
        } catch (Exception ignored) {
            // Degradación segura: un fallo al persistir preferencias nunca impide jugar.
        }
    }
}
