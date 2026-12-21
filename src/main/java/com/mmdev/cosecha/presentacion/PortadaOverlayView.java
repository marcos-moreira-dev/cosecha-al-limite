package com.mmdev.cosecha.presentacion;

import com.mmdev.cosecha.dominio.Manzana;
import com.mmdev.cosecha.dominio.ReglasPartida;
import com.mmdev.cosecha.presentacion.ui.BotonJuego;
import com.mmdev.cosecha.presentacion.ui.IconosSVG;
import com.mmdev.cosecha.presentacion.ui.TarjetaOverlay;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.image.Image;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;

/** Portada con las reglas resumidas para el jugador; las cifras provienen del dominio. */
public final class PortadaOverlayView {
    private final TarjetaOverlay tarjeta;
    private final Button btnIniciar;
    private final Button btnConfig;
    private final Button btnAyuda;
    private final Button btnSalir;

    public PortadaOverlayView(Image iconoManzanaMadura, ReglasPartida reglas) {
        tarjeta = new TarjetaOverlay(
                null,
                "Cosecha al Límite",
                "Recoge las manzanas maduras antes de que el viento y la lluvia las hagan caer.",
                460
        );
        // Usa el propio sprite maduro del juego en lugar de un icono comercial genérico.
        tarjeta.setInsigniaNodo(
                IconosSVG.sprite(iconoManzanaMadura, 44, IconosSVG.FRUTO_RESPALDO),
                "overlay-badge-crema"
        );

        HBox chips = new HBox(8,
                crearChip("+" + Manzana.PUNTOS_MADURA, "Manzana roja"),
                crearChip("+" + Manzana.PUNTOS_VERDE, "Manzana verde"),
                crearChip(String.valueOf(reglas.maxCaidasPermitidas()), "Caídas permitidas")
        );
        chips.setAlignment(Pos.CENTER);

        tarjeta.agregarContenido(chips);

        btnIniciar = BotonJuego.crear("Nueva partida", IconosSVG.PLAY, BotonJuego.Variante.PRIMARIO);
        btnConfig = BotonJuego.crear("Configuración", IconosSVG.CONFIG, BotonJuego.Variante.SECUNDARIO);
        btnAyuda = BotonJuego.crear("Cómo jugar", IconosSVG.AYUDA, BotonJuego.Variante.SECUNDARIO);
        btnSalir = BotonJuego.crear("Salir", IconosSVG.SALIR, BotonJuego.Variante.PELIGRO);

        HBox filaSecundaria = new HBox(8, btnConfig, btnAyuda);
        filaSecundaria.setAlignment(Pos.CENTER);
        HBox.setHgrow(btnConfig, Priority.ALWAYS);
        HBox.setHgrow(btnAyuda, Priority.ALWAYS);

        tarjeta.agregarAcciones(btnIniciar, filaSecundaria, btnSalir);
    }

    private static VBox crearChip(String valor, String etiqueta) {
        Label v = new Label(valor);
        v.getStyleClass().add("chip-regla-valor");
        Label e = new Label(etiqueta);
        e.getStyleClass().add("chip-regla-etiqueta");
        VBox box = new VBox(1, v, e);
        box.getStyleClass().add("chip-regla");
        box.setMinWidth(112);
        HBox.setHgrow(box, Priority.ALWAYS);
        return box;
    }

    public StackPane nodo() { return tarjeta.nodo(); }
    public Button btnIniciar() { return btnIniciar; }
    public Button btnConfig() { return btnConfig; }
    public Button btnAyuda() { return btnAyuda; }
    public Button btnSalir() { return btnSalir; }

    public void mostrar() {
        tarjeta.mostrarAnimado();
    }

    public void ocultar() {
        tarjeta.ocultarInmediato();
    }
}
