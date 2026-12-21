package com.mmdev.cosecha.presentacion;

import com.mmdev.cosecha.dominio.ReglasPartida;
import com.mmdev.cosecha.infraestructura.CargadorRecursosFX;
import javafx.scene.effect.GaussianBlur;
import javafx.scene.image.Image;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.StackPane;

/**
 * Vista principal compuesta por capas:
 * MenuBar (arriba) + HUD contextual + StackPane (tablero + overlays modales).
 */
public final class EscenaPrincipalView {
    private final BorderPane raiz = new BorderPane();
    private final MenuBarraView menuBarra = new MenuBarraView();
    private final HudOverlayView hud;
    private final TableroArbolView tablero;
    private final PortadaOverlayView portada;
    private final PausaOverlayView pausa = new PausaOverlayView();
    private final FinPartidaOverlayView finPartida = new FinPartidaOverlayView();
    private final ComoJugarOverlayView comoJugar;
    private final StackPane centroStack = new StackPane();

    public EscenaPrincipalView(CargadorRecursosFX recursos) {
        Image manzanaBase = recursos.imagenEscalado("/assets/images/manzana_verde.png", 96, 96).orElse(null);
        PaletaManzanaFX paleta = new PaletaManzanaFX(manzanaBase);
        Image manzanaVerde = paleta.disponible() ? paleta.frame(0.0) : null;
        Image manzanaMadura = paleta.disponible() ? paleta.frame(1.0) : null;

        ReglasPartida reglasIniciales = ReglasPartida.normal();
        this.tablero = new TableroArbolView(recursos, paleta);
        this.hud = new HudOverlayView(manzanaMadura, reglasIniciales);
        this.portada = new PortadaOverlayView(manzanaMadura, reglasIniciales);
        this.comoJugar = new ComoJugarOverlayView(manzanaVerde, manzanaMadura, reglasIniciales);

        centroStack.getChildren().addAll(
                tablero.nodo(),
                portada.nodo(),
                pausa.nodo(),
                finPartida.nodo(),
                comoJugar.nodo()
        );

        BorderPane contenedorJuego = new BorderPane();
        contenedorJuego.setTop(hud.nodo());
        contenedorJuego.setCenter(centroStack);

        raiz.setTop(menuBarra.nodo());
        raiz.setCenter(contenedorJuego);

        hud.setVisibleHud(false);
        aplicarBlurFondo(true, 6);
    }

    public BorderPane nodo() { return raiz; }
    public MenuBarraView menuBarra() { return menuBarra; }
    public HudOverlayView hud() { return hud; }
    public TableroArbolView tablero() { return tablero; }
    public PortadaOverlayView portada() { return portada; }
    public PausaOverlayView pausa() { return pausa; }
    public FinPartidaOverlayView finPartida() { return finPartida; }
    public ComoJugarOverlayView comoJugar() { return comoJugar; }

    public void aplicarBlurFondo(boolean activar) {
        aplicarBlurFondo(activar, 11);
    }

    public void aplicarBlurFondo(boolean activar, double radio) {
        tablero.nodo().setEffect(activar ? new GaussianBlur(radio) : null);
    }
}
