package com.mmdev.cosecha.presentacion;

import com.mmdev.cosecha.dominio.ReglasPartida;
import com.mmdev.cosecha.infraestructura.CargadorRecursosFX;
import com.mmdev.cosecha.infraestructura.PreferenciasCliente;
import com.mmdev.cosecha.presentacion.ui.DialogoEstilizado;
import com.mmdev.cosecha.presentacion.ui.IconosSVG;
import javafx.geometry.Pos;
import javafx.scene.control.ButtonBar;
import javafx.scene.control.ButtonType;
import javafx.scene.control.CheckBox;
import javafx.scene.control.Dialog;
import javafx.scene.control.Label;
import javafx.scene.control.Slider;
import javafx.scene.control.Spinner;
import javafx.scene.control.Tab;
import javafx.scene.control.TabPane;
import javafx.scene.control.TextField;
import javafx.scene.layout.ColumnConstraints;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.stage.Window;

import java.util.Optional;

/**
 * Diálogo de configuración dividido explícitamente según la separación arquitectónica:
 * - ReglasPartida (dominio): aplican al iniciar la siguiente partida.
 * - PreferenciasCliente (infraestructura): aplican en caliente y se persisten.
 */
public final class ConfiguracionDialogView {
    public record ResultadoConfig(ReglasPartida reglas, PreferenciasCliente preferencias) {}

    public static Optional<ResultadoConfig> mostrar(
            Window owner,
            CargadorRecursosFX recursos,
            ReglasPartida reglasActuales,
            PreferenciasCliente prefsActuales
    ) {
        Dialog<ResultadoConfig> dialog = new Dialog<>();
        dialog.setTitle("Configuración — Cosecha al Límite");

        ButtonType btnGuardar = new ButtonType("Guardar cambios", ButtonBar.ButtonData.OK_DONE);
        ButtonType btnCancelar = new ButtonType("Cancelar", ButtonBar.ButtonData.CANCEL_CLOSE);
        dialog.getDialogPane().getButtonTypes().addAll(btnGuardar, btnCancelar);

        DialogoEstilizado.aplicarTema(
                dialog,
                owner,
                recursos,
                IconosSVG.CONFIG,
                "Configuración",
                "Ajusta las reglas de la cosecha, el sonido y los efectos visuales."
        );

        TabPane tabs = new TabPane();
        tabs.getStyleClass().add("tab-pane-juego");
        tabs.setPrefWidth(460);

        // Pestaña 1: Reglas de partida (snapshot inmutable para la próxima partida)
        GridPane gridReglas = crearGrid();
        TextField txtMeta = new TextField(String.valueOf(reglasActuales.puntosParaGanar()));
        TextField txtMaxCaidas = new TextField(String.valueOf(reglasActuales.maxCaidasPermitidas()));
        Slider slProbCambioClima = new Slider(0, 1, reglasActuales.probabilidadCambioClimatico());
        Label lblProbCambioClima = crearEtiquetaPorcentaje(slProbCambioClima.getValue());
        slProbCambioClima.valueProperty().addListener(
                (o, a, n) -> lblProbCambioClima.setText(porcentaje(n.doubleValue())));

        Label notaReglas = new Label("Los cambios en las reglas se aplican al iniciar una nueva partida.");
        notaReglas.getStyleClass().add("form-nota");
        notaReglas.setWrapText(true);

        gridReglas.addRow(0, labelForm("Puntos para ganar:"), txtMeta);
        gridReglas.addRow(1, labelForm("Máx. caídas permitidas:"), txtMaxCaidas);
        gridReglas.addRow(2, labelForm("Cambio de clima por manzana:"),
                filaSlider(slProbCambioClima, lblProbCambioClima));
        gridReglas.add(notaReglas, 0, 3, 2, 1);

        Tab tabReglas = new Tab("Reglas de partida", gridReglas);
        tabReglas.setClosable(false);

        // Pestaña 2: Preferencias de audio y efectos visuales (sin selección manual de canción)
        GridPane gridAudio = crearGrid();
        Slider slMusica = new Slider(0, 1, prefsActuales.volumenMusica());
        Label lblMusica = crearEtiquetaPorcentaje(slMusica.getValue());
        slMusica.valueProperty().addListener((o, a, n) -> lblMusica.setText(porcentaje(n.doubleValue())));

        Slider slEfectos = new Slider(0, 1, prefsActuales.volumenEfectos());
        Label lblEfectos = crearEtiquetaPorcentaje(slEfectos.getValue());
        slEfectos.valueProperty().addListener((o, a, n) -> lblEfectos.setText(porcentaje(n.doubleValue())));

        Slider slAmbiente = new Slider(0, 1, prefsActuales.volumenAmbiente());
        Label lblAmbiente = crearEtiquetaPorcentaje(slAmbiente.getValue());
        slAmbiente.valueProperty().addListener((o, a, n) -> lblAmbiente.setText(porcentaje(n.doubleValue())));

        Spinner<Integer> spLluvia = new Spinner<>(20, 400, prefsActuales.densidadLluvia(), 20);
        spLluvia.setMaxWidth(Double.MAX_VALUE);

        CheckBox chkMute = new CheckBox("Silenciar música, ambiente y efectos");
        chkMute.setSelected(prefsActuales.silenciado());

        Label notaAudio = new Label("La música de fondo alterna automáticamente entre las pistas del juego.");
        notaAudio.getStyleClass().add("form-nota");
        notaAudio.setWrapText(true);

        gridAudio.addRow(0, labelForm("Volumen música:"), filaSlider(slMusica, lblMusica));
        gridAudio.addRow(1, labelForm("Volumen efectos (SFX):"), filaSlider(slEfectos, lblEfectos));
        gridAudio.addRow(2, labelForm("Volumen lluvia / viento:"), filaSlider(slAmbiente, lblAmbiente));
        gridAudio.addRow(3, labelForm("Gotas de lluvia:"), spLluvia);
        gridAudio.add(chkMute, 1, 4);
        gridAudio.add(notaAudio, 0, 5, 2, 1);

        Tab tabAudio = new Tab("Audio y efectos", gridAudio);
        tabAudio.setClosable(false);

        tabs.getTabs().addAll(tabReglas, tabAudio);
        dialog.getDialogPane().setContent(tabs);
        DialogoEstilizado.estilizarBotones(dialog.getDialogPane());

        dialog.setResultConverter(btn -> {
            if (btn != btnGuardar) return null;
            int meta = parseEntero(txtMeta.getText(), reglasActuales.puntosParaGanar());
            int maxCaidas = parseEntero(txtMaxCaidas.getText(), reglasActuales.maxCaidasPermitidas());
            ReglasPartida nuevasReglas = new ReglasPartida(
                    Math.max(10, meta),
                    Math.max(1, maxCaidas),
                    reglasActuales.duracionMaximaMs(),
                    reglasActuales.tiempoMadurarMs(),
                    reglasActuales.tiempoCaerMs(),
                    reglasActuales.intervaloAparicionMs(),
                    slProbCambioClima.getValue()
            );
            PreferenciasCliente nuevasPrefs = new PreferenciasCliente(
                    slMusica.getValue(),
                    slEfectos.getValue(),
                    slAmbiente.getValue(),
                    chkMute.isSelected(),
                    spLluvia.getValue()
            );
            return new ResultadoConfig(nuevasReglas, nuevasPrefs);
        });

        return dialog.showAndWait();
    }

    private static GridPane crearGrid() {
        GridPane grid = new GridPane();
        grid.setHgap(14);
        grid.setVgap(12);
        ColumnConstraints c0 = new ColumnConstraints();
        c0.setMinWidth(160);
        ColumnConstraints c1 = new ColumnConstraints();
        c1.setHgrow(Priority.ALWAYS);
        c1.setMinWidth(210);
        grid.getColumnConstraints().addAll(c0, c1);
        return grid;
    }

    private static Label labelForm(String texto) {
        Label l = new Label(texto);
        l.getStyleClass().add("form-label");
        return l;
    }

    private static Label crearEtiquetaPorcentaje(double valor) {
        Label l = new Label(porcentaje(valor));
        l.getStyleClass().add("form-valor");
        l.setAlignment(Pos.CENTER_RIGHT);
        return l;
    }

    private static HBox filaSlider(Slider slider, Label valor) {
        HBox.setHgrow(slider, Priority.ALWAYS);
        HBox box = new HBox(10, slider, valor);
        box.setAlignment(Pos.CENTER_LEFT);
        return box;
    }

    private static String porcentaje(double v) {
        return Math.round(v * 100.0) + "%";
    }

    private static int parseEntero(String s, int fallback) {
        try {
            return Integer.parseInt(s.trim());
        } catch (Exception ex) {
            return fallback;
        }
    }
}
