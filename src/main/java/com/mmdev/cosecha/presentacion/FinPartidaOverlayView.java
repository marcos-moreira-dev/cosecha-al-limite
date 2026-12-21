package com.mmdev.cosecha.presentacion;

import com.mmdev.cosecha.dominio.EstadoPartida;
import com.mmdev.cosecha.dominio.MotivoFinPartida;
import com.mmdev.cosecha.presentacion.ui.BotonJuego;
import com.mmdev.cosecha.presentacion.ui.IconosSVG;
import com.mmdev.cosecha.presentacion.ui.TarjetaOverlay;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;

/**
 * Pantalla final deliberadamente breve: comunica victoria o derrota, el motivo
 * en lenguaje de jugador y el puntaje obtenido. No muestra estadísticas
 * internas ni conecta la partida con historial o persistencia.
 */
public final class FinPartidaOverlayView {
    private final TarjetaOverlay tarjeta;
    private final Label lblPuntaje = new Label("0");
    private final Button btnReintentar;
    private final Button btnMenu;

    public FinPartidaOverlayView() {
        tarjeta = new TarjetaOverlay(IconosSVG.TROFEO, "¡Victoria!", "", 410);

        VBox resumen = crearStat(lblPuntaje, "Puntaje final");
        resumen.setAlignment(Pos.CENTER);
        tarjeta.agregarContenido(resumen);

        btnReintentar = BotonJuego.crear("Jugar de nuevo", IconosSVG.REINICIAR, BotonJuego.Variante.PRIMARIO);
        btnMenu = BotonJuego.crear("Volver al menú", IconosSVG.MENU, BotonJuego.Variante.SECUNDARIO);

        tarjeta.agregarAcciones(btnReintentar, btnMenu);
        tarjeta.ocultarInmediato();
    }

    private static VBox crearStat(Label lblValor, String etiqueta) {
        lblValor.getStyleClass().add("chip-regla-valor");
        Label e = new Label(etiqueta);
        e.getStyleClass().add("chip-regla-etiqueta");
        VBox box = new VBox(2, lblValor, e);
        box.getStyleClass().add("chip-regla");
        box.setMinWidth(138);
        return box;
    }

    public StackPane nodo() { return tarjeta.nodo(); }
    public Button btnReintentar() { return btnReintentar; }
    public Button btnMenu() { return btnMenu; }

    public void mostrar(EstadoPartida resultado, MotivoFinPartida motivo, int puntaje) {
        if (resultado == EstadoPartida.GANADA) {
            tarjeta.setInsignia(IconosSVG.TROFEO, "overlay-badge-dorado");
            tarjeta.setTitulo("¡Victoria!");
            tarjeta.setSubtitulo("Alcanzaste la meta antes de que terminara la partida.");
        } else {
            tarjeta.setInsignia(IconosSVG.ALERTA, "overlay-badge-rojo");
            tarjeta.setTitulo("Derrota");
            if (motivo == MotivoFinPartida.TIEMPO_AGOTADO) {
                tarjeta.setSubtitulo("Se agotó el tiempo antes de alcanzar la meta.");
            } else {
                tarjeta.setSubtitulo("Demasiadas manzanas cayeron del árbol.");
            }
        }
        lblPuntaje.setText(String.valueOf(puntaje));
        tarjeta.mostrarAnimado();
    }

    public void ocultar() {
        tarjeta.ocultarInmediato();
    }
}
