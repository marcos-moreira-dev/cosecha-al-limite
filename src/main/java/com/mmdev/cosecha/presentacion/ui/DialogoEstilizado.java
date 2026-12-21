package com.mmdev.cosecha.presentacion.ui;

import com.mmdev.cosecha.infraestructura.CargadorRecursosFX;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonBar;
import javafx.scene.control.ButtonType;
import javafx.scene.control.Dialog;
import javafx.scene.control.DialogPane;
import javafx.scene.control.Label;
import javafx.scene.layout.HBox;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.stage.Window;

public final class DialogoEstilizado {
    private DialogoEstilizado() {}

    public static void aplicarTema(
            Dialog<?> dialog,
            Window owner,
            CargadorRecursosFX recursos,
            String svgIcono,
            String tituloHeader,
            String subtituloHeader
    ) {
        if (owner != null) {
            dialog.initOwner(owner);
        }
        DialogPane pane = dialog.getDialogPane();
        pane.getStyleClass().add("dialogo-raiz");
        if (recursos != null) {
            recursos.url("/css/juego.css").ifPresent(url -> pane.getStylesheets().add(url.toExternalForm()));
        }

        StackPane badge = new StackPane(IconosSVG.ui(svgIcono, 22));
        badge.getStyleClass().addAll("overlay-badge", "overlay-badge-dorado");
        badge.setMinSize(44, 44);
        badge.setMaxSize(44, 44);

        Label lblTitulo = new Label(tituloHeader);
        lblTitulo.getStyleClass().add("dialogo-header-titulo");
        Label lblSub = new Label(subtituloHeader);
        lblSub.getStyleClass().add("dialogo-header-sub");
        VBox textos = new VBox(2, lblTitulo, lblSub);
        textos.setAlignment(Pos.CENTER_LEFT);

        HBox header = new HBox(12, badge, textos);
        header.getStyleClass().add("dialogo-header");
        pane.setHeader(header);
    }

    public static void estilizarBotones(DialogPane pane) {
        for (ButtonType bt : pane.getButtonTypes()) {
            if (pane.lookupButton(bt) instanceof Button btn) {
                btn.getStyleClass().add("btn-juego");
                if (bt.getButtonData() == ButtonBar.ButtonData.OK_DONE
                        || bt.getButtonData() == ButtonBar.ButtonData.YES) {
                    btn.getStyleClass().add("btn-primario");
                } else {
                    btn.getStyleClass().add("btn-secundario");
                }
            }
        }
    }
}
