package com.mmdev.cosecha.presentacion;

import com.mmdev.cosecha.dominio.Manzana;
import com.mmdev.cosecha.dominio.ReglasPartida;
import com.mmdev.cosecha.presentacion.ui.BotonJuego;
import com.mmdev.cosecha.presentacion.ui.IconosSVG;
import com.mmdev.cosecha.presentacion.ui.TarjetaOverlay;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.image.Image;
import javafx.scene.layout.HBox;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;

/**
 * Guía breve escrita desde la perspectiva del jugador. Las cifras se toman
 * de las reglas vigentes para que la ayuda no se desincronice del dominio.
 */
public final class ComoJugarOverlayView {
    private final TarjetaOverlay tarjeta;
    private final Button btnCerrar;

    public ComoJugarOverlayView(Image iconoManzanaVerde, Image iconoManzanaMadura, ReglasPartida reglas) {
        tarjeta = new TarjetaOverlay(
                IconosSVG.AYUDA,
                "Cómo jugar",
                "Alcanza " + reglas.puntosParaGanar() + " puntos antes de que se agote el tiempo o caigan "
                        + reglas.maxCaidasPermitidas() + " manzanas.",
                470
        );
        tarjeta.setInsignia(IconosSVG.AYUDA, "overlay-badge-dorado");

        VBox guia = new VBox(8,
                fila(IconosSVG.sprite(iconoManzanaMadura, 24, IconosSVG.FRUTO_RESPALDO),
                        "Manzanas maduras (rojas)",
                        "Valen " + Manzana.PUNTOS_MADURA + " puntos. Espera a que maduren y cóselas antes de que caigan."),
                fila(IconosSVG.sprite(iconoManzanaVerde, 24, IconosSVG.FRUTO_RESPALDO),
                        "Manzanas verdes",
                        "Valen " + Manzana.PUNTOS_VERDE + " puntos si las cosechas antes de que maduren."),
                fila(IconosSVG.ui(IconosSVG.LLUVIA, 20),
                        "Lluvia",
                        "Aparece de improviso y hace que las manzanas caigan antes. ¡Date prisa!"),
                fila(IconosSVG.ui(IconosSVG.RELOJ, 20),
                        "Tiempo y descuidos",
                        "Tienes " + (reglas.duracionMaximaMs() / 1000L) + " segundos. Si se agotan o dejas caer "
                                + reglas.maxCaidasPermitidas() + " manzanas, pierdes."),
                fila(IconosSVG.ui(IconosSVG.TECLA, 20),
                        "Atajos",
                        "P o Esc: pausa · M: silenciar · F1: ayuda")
        );
        guia.setAlignment(Pos.CENTER_LEFT);
        guia.setMaxWidth(Double.MAX_VALUE);

        tarjeta.agregarContenido(guia);

        btnCerrar = BotonJuego.crear("¡Entendido!", IconosSVG.PLAY, BotonJuego.Variante.PRIMARIO);
        tarjeta.agregarAcciones(btnCerrar);
        tarjeta.ocultarInmediato();
    }

    private static HBox fila(Node icono, String titulo, String detalle) {
        Label t = new Label(titulo);
        t.getStyleClass().add("form-label");
        Label d = new Label(detalle);
        d.getStyleClass().add("chip-regla-etiqueta");
        d.setWrapText(true);
        VBox col = new VBox(1, t, d);

        HBox row = new HBox(10, icono, col);
        row.getStyleClass().add("chip-regla");
        row.setAlignment(Pos.CENTER_LEFT);
        return row;
    }

    public StackPane nodo() { return tarjeta.nodo(); }
    public Button btnCerrar() { return btnCerrar; }

    public void mostrar() {
        tarjeta.mostrarAnimado();
    }

    public void ocultar() {
        tarjeta.ocultarInmediato();
    }
}
