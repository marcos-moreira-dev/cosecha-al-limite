package com.mmdev.cosecha.presentacion;

import com.mmdev.cosecha.presentacion.ui.BotonJuego;
import com.mmdev.cosecha.presentacion.ui.IconosSVG;
import com.mmdev.cosecha.presentacion.ui.TarjetaOverlay;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;

public final class PausaOverlayView {
    private final TarjetaOverlay tarjeta;
    private final Label lblPuntaje = new Label("0");
    private final Label lblCaidas = new Label("0");
    private final Button btnReanudar;
    private final Button btnReiniciar;
    private final Button btnConfig;
    private final Button btnMenu;

    public PausaOverlayView() {
        tarjeta = new TarjetaOverlay(
                IconosSVG.PAUSA,
                "Partida en pausa",
                "El tiempo del árbol está detenido. Pulsa P o Esc para continuar.",
                390
        );
        tarjeta.setInsignia(IconosSVG.PAUSA, "overlay-badge-azul");

        HBox resumen = new HBox(10,
                crearStat(lblPuntaje, "Puntaje actual"),
                crearStat(lblCaidas, "Manzanas caídas")
        );
        resumen.setAlignment(Pos.CENTER);
        tarjeta.agregarContenido(resumen);

        btnReanudar = BotonJuego.crear("Reanudar", IconosSVG.PLAY, BotonJuego.Variante.PRIMARIO);
        btnReiniciar = BotonJuego.crear("Reiniciar partida", IconosSVG.REINICIAR, BotonJuego.Variante.ACENTO);
        btnConfig = BotonJuego.crear("Configuración", IconosSVG.CONFIG, BotonJuego.Variante.SECUNDARIO);
        btnMenu = BotonJuego.crear("Volver al menú", IconosSVG.MENU, BotonJuego.Variante.PELIGRO);

        tarjeta.agregarAcciones(btnReanudar, btnReiniciar, btnConfig, btnMenu);
        tarjeta.ocultarInmediato();
    }

    private static VBox crearStat(Label lblValor, String etiqueta) {
        lblValor.getStyleClass().add("chip-regla-valor");
        Label e = new Label(etiqueta);
        e.getStyleClass().add("chip-regla-etiqueta");
        VBox box = new VBox(2, lblValor, e);
        box.getStyleClass().add("chip-regla");
        box.setMinWidth(138);
        HBox.setHgrow(box, Priority.ALWAYS);
        return box;
    }

    public StackPane nodo() { return tarjeta.nodo(); }
    public Button btnReanudar() { return btnReanudar; }
    public Button btnReiniciar() { return btnReiniciar; }
    public Button btnConfig() { return btnConfig; }
    public Button btnMenu() { return btnMenu; }

    public void mostrar(int puntaje, int meta, int caidas, int maxCaidas) {
        lblPuntaje.setText(puntaje + " / " + meta);
        lblCaidas.setText(caidas + " / " + maxCaidas);
        tarjeta.mostrarAnimado();
    }

    public void ocultar() {
        tarjeta.ocultarInmediato();
    }
}
