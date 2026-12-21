package com.mmdev.cosecha;

/**
 * Punto de entrada para el JAR empaquetado y el instalador de escritorio.
 *
 * <p>No extiende {@code Application}: el lanzador nativo de Java comprueba la
 * clase principal antes de arrancar JavaFX y exige módulos nombrados cuando la
 * clase principal es una aplicación JavaFX. Esta clase delega en
 * {@link MainApp#main(String[])}, que ya está cubierto por el lanzamiento
 * normal de Maven, y permite ejecutar el JAR autocontenido sin esa restricción.</p>
 */
public final class LanzadorEscritorio {
    private LanzadorEscritorio() {
    }

    public static void main(String[] args) {
        MainApp.main(args);
    }
}
