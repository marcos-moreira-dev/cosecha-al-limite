package com.mmdev.cosecha.presentacion.ui;

import javafx.animation.FadeTransition;
import javafx.animation.ParallelTransition;
import javafx.animation.ScaleTransition;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.control.Label;
import javafx.scene.layout.Region;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.util.Duration;

public class TarjetaOverlay {
    private final StackPane backdrop = new StackPane();
    private final VBox card = new VBox(12);
    private final StackPane badge = new StackPane();
    private final Label lblTitulo = new Label();
    private final Label lblSubtitulo = new Label();
    private final VBox contenido = new VBox(10);
    private final VBox acciones = new VBox(9);

    public TarjetaOverlay(String svgInsignia, String titulo, String subtitulo, double anchoMax) {
        backdrop.getStyleClass().add("overlay-backdrop");
        backdrop.setAlignment(Pos.CENTER);

        card.getStyleClass().add("overlay-card");
        card.setAlignment(Pos.CENTER);
        card.setMaxWidth(anchoMax);
        card.setMaxHeight(Region.USE_PREF_SIZE);

        badge.getStyleClass().add("overlay-badge");
        if (svgInsignia != null) {
            badge.getChildren().add(IconosSVG.ui(svgInsignia, 30));
        }

        lblTitulo.getStyleClass().add("titulo-portada");
        lblTitulo.setText(titulo);

        lblSubtitulo.getStyleClass().add("subtitulo-portada");
        lblSubtitulo.setWrapText(true);
        lblSubtitulo.setText(subtitulo == null ? "" : subtitulo);
        lblSubtitulo.setManaged(subtitulo != null && !subtitulo.isBlank());
        lblSubtitulo.setVisible(subtitulo != null && !subtitulo.isBlank());

        contenido.setAlignment(Pos.CENTER);
        acciones.setAlignment(Pos.CENTER);
        acciones.setFillWidth(true);

        card.getChildren().addAll(badge, lblTitulo, lblSubtitulo, contenido, acciones);
        backdrop.getChildren().add(card);
    }

    public StackPane nodo() { return backdrop; }
    public VBox contenido() { return contenido; }
    public VBox acciones() { return acciones; }

    public void setTitulo(String titulo) {
        lblTitulo.setText(titulo);
    }

    public void setSubtitulo(String subtitulo) {
        boolean visible = subtitulo != null && !subtitulo.isBlank();
        lblSubtitulo.setText(visible ? subtitulo : "");
        lblSubtitulo.setManaged(visible);
        lblSubtitulo.setVisible(visible);
    }

    public void setInsignia(String svgInsignia, String claseVariante) {
        setInsigniaNodo(IconosSVG.ui(svgInsignia, 30), claseVariante);
    }

    public void setInsigniaNodo(Node nodoInsignia, String claseVariante) {
        badge.getStyleClass().removeAll("overlay-badge-dorado", "overlay-badge-rojo", "overlay-badge-azul", "overlay-badge-crema");
        if (claseVariante != null && !claseVariante.isBlank()) {
            badge.getStyleClass().add(claseVariante);
        }
        badge.getChildren().setAll(nodoInsignia);
    }

    public void agregarContenido(Node... nodos) {
        contenido.getChildren().addAll(nodos);
    }

    public void agregarAcciones(Node... nodos) {
        acciones.getChildren().addAll(nodos);
    }

    public void mostrarAnimado() {
        backdrop.setVisible(true);
        backdrop.setManaged(true);
        backdrop.setOpacity(0.0);
        card.setScaleX(0.92);
        card.setScaleY(0.92);

        FadeTransition ft = new FadeTransition(Duration.millis(210), backdrop);
        ft.setToValue(1.0);

        ScaleTransition st = new ScaleTransition(Duration.millis(210), card);
        st.setToX(1.0);
        st.setToY(1.0);

        new ParallelTransition(ft, st).play();
    }

    public void ocultarInmediato() {
        backdrop.setVisible(false);
        backdrop.setManaged(false);
    }
}
