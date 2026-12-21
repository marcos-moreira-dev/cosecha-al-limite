package com.mmdev.cosecha;

import com.mmdev.cosecha.infraestructura.CargadorRecursosFX;
import com.mmdev.cosecha.presentacion.ControladorJuegoFX;
import com.mmdev.cosecha.presentacion.EscenaPrincipalView;
import javafx.application.Application;
import javafx.scene.Scene;
import javafx.stage.Stage;

/**
 * Punto de entrada JavaFX.
 * Las tipografías locales se cargan con Font.loadFont() ANTES de aplicar el CSS
 * para que JavaFX resuelva "Baloo 2" y "Nunito" correctamente desde el primer frame.
 */
public final class MainApp extends Application {
    private ControladorJuegoFX controlador;

    @Override
    public void start(Stage stage) {
        CargadorRecursosFX recursos = new CargadorRecursosFX();
        recursos.cargarFuente("/fonts/Baloo2-ExtraBold.ttf", 34);
        recursos.cargarFuente("/fonts/Nunito-Medium.ttf", 14);
        recursos.cargarFuente("/fonts/Nunito-Bold.ttf", 14);

        EscenaPrincipalView vista = new EscenaPrincipalView(recursos);
        Scene scene = new Scene(vista.nodo(), 1040, 680);
        recursos.url("/css/juego.css").ifPresent(url -> scene.getStylesheets().add(url.toExternalForm()));

        controlador = new ControladorJuegoFX(vista, recursos);
        controlador.registrarAtajos(scene);

        stage.setTitle("Cosecha al Límite");
        stage.setMinWidth(820);
        stage.setMinHeight(560);
        stage.setScene(scene);
        recursos.imagenEscalado("/assets/images/manzana_verde.png", 64, 64)
                .ifPresent(stage.getIcons()::add);
        stage.setOnCloseRequest(e -> controlador.detener());
        stage.show();
    }

    @Override
    public void stop() {
        if (controlador != null) controlador.detener();
    }

    public static void main(String[] args) {
        launch(args);
    }
}
