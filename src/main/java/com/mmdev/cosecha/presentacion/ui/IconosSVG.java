package com.mmdev.cosecha.presentacion.ui;

import javafx.scene.Node;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.StackPane;
import javafx.scene.shape.SVGPath;

/**
 * Fábrica ligera de íconos vectoriales simples y sprites propios del juego.
 * Evita marcas comerciales o assets externos incoherentes: para la fruta se prioriza
 * el propio sprite del huerto ({@link #sprite(Image, double)}).
 */
public final class IconosSVG {
    public static final String PLAY = "M8 5v14l11-7z";
    public static final String PAUSA = "M6 5h4v14H6zm8 0h4v14h-4z";
    public static final String REINICIAR = "M12 5V2L7 6l5 4V7a5 5 0 11-4.9 6H5.05A7 7 0 1012 5z";
    public static final String CONFIG = "M19.14 12.94c.04-.31.06-.63.06-.94s-.02-.63-.06-.94l2.03-1.58a.5.5 0 00.12-.61l-1.92-3.32a.5.5 0 00-.59-.22l-2.39.96a7.03 7.03 0 00-1.62-.94l-.36-2.54a.484.484 0 00-.48-.41h-3.84c-.24 0-.43.17-.47.41l-.36 2.54c-.59.24-1.13.57-1.62.94l-2.39-.96a.48.48 0 00-.59.22L2.74 8.87a.49.49 0 00.12.61l2.03 1.58c-.04.31-.06.63-.06.94s.02.63.06.94l-2.03 1.58a.49.49 0 00-.12.61l1.92 3.32c.12.22.37.3.59.22l2.39-.96c.49.38 1.03.7 1.62.94l.36 2.54c.05.24.24.41.48.41h3.84c.24 0 .44-.17.47-.41l.36-2.54c.59-.24 1.13-.56 1.62-.94l2.39.96c.22.08.47 0 .59-.22l1.92-3.32a.5.5 0 00-.12-.61l-2.01-1.58zM12 15.6A3.6 3.6 0 1112 8.4a3.6 3.6 0 010 7.2z";
    public static final String VOLUMEN_ON = "M3 9v6h4l5 5V4L7 9H3zm13.5 3A4.5 4.5 0 0014 7.97v8.05c1.48-.73 2.5-2.25 2.5-4.02z";
    public static final String VOLUMEN_OFF = "M3 9v6h4l5 5V4L7 9H3zm13.59 3L14 9.41 15.41 8 18 10.59 20.59 8 22 9.41 19.41 12 22 14.59 20.59 16 18 13.41 15.41 16 14 14.59 16.59 12z";
    public static final String SOL = "M12 7a5 5 0 100 10 5 5 0 000-10zm-1-5h2v3h-2zm0 17h2v3h-2zM2 11h3v2H2zm17 0h3v2h-3zM4.93 4.93l1.41-1.41 2.12 2.12-1.41 1.41zm12.02 12.02l1.41-1.41 2.12 2.12-1.41 1.41zm0-11.31l2.12-2.12 1.41 1.41-2.12 2.12zM4.93 19.07l2.12-2.12 1.41 1.41-2.12 2.12z";
    public static final String LLUVIA = "M19 11h-1.2A6 6 0 006.1 9.5 4.5 4.5 0 005.5 18H19a3.5 3.5 0 000-7z";
    // Silueta geométrica simple de hoja/fruto del huerto (respaldo si falta el sprite)
    public static final String FRUTO_RESPALDO = "M12 21c-4.5 0-7-3.4-7-7.4C5 10.1 7.2 8 9.8 8c1 0 1.7.4 2.2.8.5-.4 1.2-.8 2.2-.8C16.8 8 19 10.1 19 13.6 19 17.6 16.5 21 12 21zm1-14c0-2.1 1.4-3.6 3.5-4-0.3 2.2-1.5 3.8-3.5 4z";
    public static final String GOTA = "M12 3s6 6.8 6 11a6 6 0 11-12 0c0-4.2 6-11 6-11z";
    public static final String TROFEO = "M19 5h-2V3H7v2H5v4c0 2.5 1.8 4.6 4.2 5a4.9 4.9 0 001.8 1.9V19H8v2h8v-2h-3v-3.1a4.9 4.9 0 001.8-1.9C17.2 13.6 19 11.5 19 9V5z";
    public static final String RELOJ = "M12 2a10 10 0 100 20 10 10 0 000-20zm1 10.41V6h-2v7.41l4.29 4.3 1.42-1.42L13 12.41z";
    public static final String ALERTA = "M12 3L2 20h20L12 3zm1 14h-2v-2h2v2zm0-4h-2V9h2v4z";
    public static final String AYUDA = "M12 2a10 10 0 100 20 10 10 0 000-20zm1 16h-2v-2h2v2zm1.5-6.6l-.9.8c-.4.4-.6.8-.6 1.8h-2v-.5c0-.9.4-1.6 1-2.1l1.1-.9c.3-.3.5-.7.5-1.1a1.6 1.6 0 00-3.2 0H8.3a3.6 3.6 0 117.2 0c0 .8-.4 1.5-1 2z";
    public static final String SALIR = "M16 17l5-5-5-5v3H9v4h7v3zM4 4h8v2H6v12h6v2H4V4z";
    public static final String MENU = "M4 6h16v2H4zm0 5h16v2H4zm0 5h16v2H4z";
    public static final String INFO = "M12 2a10 10 0 100 20 10 10 0 000-20zm1 15h-2v-6h2v6zm0-8h-2V7h2v2z";
    public static final String TECLA = "M4 6h16a2 2 0 012 2v8a2 2 0 01-2 2H4a2 2 0 01-2-2V8a2 2 0 012-2zm1 3v2h2V9H5zm4 0v2h2V9H9zm4 0v2h2V9h-2zm4 0v2h2V9h-2zM7 13v2h10v-2H7z";

    private IconosSVG() {}

    public static Node crear(String pathData, double tamano, String claseCss) {
        SVGPath svg = new SVGPath();
        svg.setContent(pathData);
        svg.getStyleClass().add(claseCss);

        double escala = tamano / 24.0;
        svg.setScaleX(escala);
        svg.setScaleY(escala);

        StackPane cont = new StackPane(svg);
        cont.setMinSize(tamano, tamano);
        cont.setPrefSize(tamano, tamano);
        cont.setMaxSize(tamano, tamano);
        cont.setPickOnBounds(false);
        return cont;
    }

    public static Node ui(String pathData, double tamano) {
        return crear(pathData, tamano, "icono-svg");
    }

    public static Node menu(String pathData, double tamano) {
        return crear(pathData, tamano, "icono-menu");
    }

    public static Node sprite(Image imagen, double tamano, String svgRespaldo) {
        if (imagen == null) {
            return ui(svgRespaldo, tamano);
        }
        ImageView iv = new ImageView(imagen);
        iv.setFitWidth(tamano);
        iv.setFitHeight(tamano);
        iv.setPreserveRatio(true);
        iv.setSmooth(true);
        return iv;
    }
}
