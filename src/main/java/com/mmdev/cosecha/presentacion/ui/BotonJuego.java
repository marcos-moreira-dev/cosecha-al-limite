package com.mmdev.cosecha.presentacion.ui;

import javafx.animation.ScaleTransition;
import javafx.scene.control.Button;
import javafx.scene.control.ContentDisplay;
import javafx.scene.control.Tooltip;
import javafx.util.Duration;

/**
 * Fábrica transversal de botones estilizados del juego.
 * Sin estado global ni Singletons: el efecto de clic se inyecta explícitamente al enlazar la acción.
 */
public final class BotonJuego {
    public enum Variante {
        PRIMARIO("btn-primario"),
        SECUNDARIO("btn-secundario"),
        ACENTO("btn-acento"),
        PELIGRO("btn-peligro"),
        ICONO_HUD("btn-icono-hud");

        private final String claseCss;

        Variante(String claseCss) {
            this.claseCss = claseCss;
        }

        public String claseCss() { return claseCss; }
    }

    private BotonJuego() {}

    public static Button crear(String texto, String svgIcono, Variante variante) {
        Button btn = new Button(texto);
        btn.getStyleClass().addAll("btn-juego", variante.claseCss());
        if (svgIcono != null) {
            btn.setGraphic(IconosSVG.ui(svgIcono, 16));
        }
        btn.setMaxWidth(Double.MAX_VALUE);
        instalarFeedback(btn, 1.03);
        return btn;
    }

    public static Button crearIconoHud(String svgIcono, String tooltipTexto) {
        Button btn = new Button();
        btn.getStyleClass().add(Variante.ICONO_HUD.claseCss());
        btn.setContentDisplay(ContentDisplay.GRAPHIC_ONLY);
        btn.setGraphic(IconosSVG.ui(svgIcono, 16));
        if (tooltipTexto != null && !tooltipTexto.isBlank()) {
            btn.setTooltip(new Tooltip(tooltipTexto));
        }
        instalarFeedback(btn, 1.08);
        return btn;
    }

    public static void actualizarIcono(Button btn, String svgIcono, double tamano) {
        btn.setGraphic(IconosSVG.ui(svgIcono, tamano));
    }

    public static void configurarAccion(Button btn, Runnable sonidoClick, Runnable accion) {
        btn.setOnAction(e -> {
            if (sonidoClick != null) sonidoClick.run();
            if (accion != null) accion.run();
        });
    }

    private static void instalarFeedback(Button btn, double escalaHover) {
        btn.setOnMouseEntered(e -> {
            if (btn.isDisabled()) return;
            ScaleTransition st = new ScaleTransition(Duration.millis(110), btn);
            st.setToX(escalaHover);
            st.setToY(escalaHover);
            st.play();
        });
        btn.setOnMouseExited(e -> {
            ScaleTransition st = new ScaleTransition(Duration.millis(110), btn);
            st.setToX(1.0);
            st.setToY(1.0);
            st.play();
        });
    }
}
