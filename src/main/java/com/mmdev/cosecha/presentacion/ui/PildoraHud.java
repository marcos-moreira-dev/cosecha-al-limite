package com.mmdev.cosecha.presentacion.ui;

import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.control.Label;
import javafx.scene.control.ProgressBar;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;

public final class PildoraHud {
    private final HBox raiz = new HBox();
    private final VBox columnaTexto = new VBox(1);
    private final Label lblSubtitulo = new Label();
    private final Label lblValor = new Label();
    private Node iconoActual;
    private ProgressBar barraProgreso;

    public PildoraHud(String svgIcono, String subtitulo, String valorInicial, boolean conProgreso, String... clasesExtra) {
        raiz.getStyleClass().add("pildora-hud");
        for (String c : clasesExtra) {
            raiz.getStyleClass().add(c);
        }
        raiz.setAlignment(Pos.CENTER_LEFT);

        iconoActual = IconosSVG.ui(svgIcono, 18);
        lblSubtitulo.getStyleClass().add("pildora-hud-subtexto");
        lblSubtitulo.setText(subtitulo);

        lblValor.getStyleClass().add("pildora-hud-texto");
        lblValor.setText(valorInicial);

        columnaTexto.setAlignment(Pos.CENTER_LEFT);
        columnaTexto.getChildren().addAll(lblSubtitulo, lblValor);

        if (conProgreso) {
            barraProgreso = new ProgressBar(0);
            barraProgreso.getStyleClass().add("hud-progreso");
            columnaTexto.getChildren().add(barraProgreso);
        }

        raiz.getChildren().addAll(iconoActual, columnaTexto);
    }

    public HBox nodo() { return raiz; }

    public void setValor(String texto) {
        lblValor.setText(texto);
    }

    public void setSubtitulo(String texto) {
        lblSubtitulo.setText(texto);
    }

    public void setProgreso(double valor01) {
        if (barraProgreso != null) {
            barraProgreso.setProgress(Math.max(0.0, Math.min(1.0, valor01)));
        }
    }

    public void setIcono(String svgIcono) {
        setIconoNodo(IconosSVG.ui(svgIcono, 18));
    }

    public void setIconoNodo(Node nuevo) {
        int idx = raiz.getChildren().indexOf(iconoActual);
        if (idx >= 0) {
            raiz.getChildren().set(idx, nuevo);
            iconoActual = nuevo;
        }
    }

    public void reemplazarClaseEstado(String nuevaClase, String... anteriores) {
        raiz.getStyleClass().removeAll(anteriores);
        if (nuevaClase != null && !raiz.getStyleClass().contains(nuevaClase)) {
            raiz.getStyleClass().add(nuevaClase);
        }
    }
}
