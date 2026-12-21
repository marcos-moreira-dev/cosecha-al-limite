package com.mmdev.cosecha.presentacion;

import javafx.animation.Animation;
import javafx.animation.FadeTransition;
import javafx.animation.ParallelTransition;
import javafx.animation.RotateTransition;
import javafx.animation.ScaleTransition;
import javafx.animation.TranslateTransition;
import javafx.scene.Cursor;
import javafx.scene.effect.DropShadow;
import javafx.scene.image.ImageView;
import javafx.scene.layout.StackPane;
import javafx.scene.paint.Color;
import javafx.scene.shape.Circle;
import javafx.util.Duration;

import java.util.UUID;

public final class NodoManzanaFX {
    private static final double TAMANO_BASE = 46.0;

    private final UUID id;
    private final double uArbol;
    private final double vArbol;
    private final PaletaManzanaFX paleta;
    private final StackPane contenedor = new StackPane();
    private final Circle haloMadura = new Circle(23);
    private final Circle respaldoColor = new Circle(17);
    private final ImageView sprite = new ImageView();
    private final DropShadow sombra = new DropShadow();

    private ScaleTransition pulsoMadura;
    private boolean yaMadura = false;
    private boolean interactiva = true;

    public NodoManzanaFX(UUID id, double uArbol, double vArbol, PaletaManzanaFX paleta, Runnable alClic) {
        this.id = id;
        this.uArbol = uArbol;
        this.vArbol = vArbol;
        this.paleta = paleta;

        contenedor.setPrefSize(TAMANO_BASE, TAMANO_BASE);
        contenedor.setMinSize(TAMANO_BASE, TAMANO_BASE);
        contenedor.setMaxSize(TAMANO_BASE, TAMANO_BASE);
        contenedor.setCursor(Cursor.HAND);

        haloMadura.setFill(Color.rgb(255, 224, 102, 0.28));
        haloMadura.setStroke(Color.rgb(255, 232, 130, 0.85));
        haloMadura.setStrokeWidth(1.6);
        haloMadura.setVisible(false);

        sombra.setRadius(8);
        sombra.setOffsetY(3);
        sombra.setColor(Color.rgb(10, 22, 12, 0.55));
        sprite.setEffect(sombra);

        if (paleta != null && paleta.disponible()) {
            sprite.setImage(paleta.frame(0.0));
            sprite.setFitWidth(TAMANO_BASE);
            sprite.setFitHeight(TAMANO_BASE);
            sprite.setPreserveRatio(true);
            sprite.setSmooth(true);
            contenedor.getChildren().addAll(haloMadura, sprite);
        } else {
            respaldoColor.setFill(Color.web("#4caf50"));
            respaldoColor.setStroke(Color.web("#143622"));
            respaldoColor.setStrokeWidth(1.6);
            contenedor.getChildren().addAll(haloMadura, respaldoColor);
        }

        contenedor.setOnMouseClicked(e -> {
            if (interactiva) alClic.run();
        });
        contenedor.setOnMouseEntered(e -> {
            if (!interactiva) return;
            contenedor.setScaleX(1.16);
            contenedor.setScaleY(1.16);
            sombra.setRadius(13);
            sombra.setColor(Color.rgb(255, 235, 150, 0.72));
        });
        contenedor.setOnMouseExited(e -> {
            if (!interactiva) return;
            contenedor.setScaleX(1.0);
            contenedor.setScaleY(1.0);
            sombra.setRadius(8);
            sombra.setColor(Color.rgb(10, 22, 12, 0.55));
        });

        animarAparicion();
    }

    private void animarAparicion() {
        contenedor.setScaleX(0.15);
        contenedor.setScaleY(0.15);
        ScaleTransition pop = new ScaleTransition(Duration.millis(220), contenedor);
        pop.setToX(1.0);
        pop.setToY(1.0);
        pop.play();
    }

    public UUID id() { return id; }
    public double uArbol() { return uArbol; }
    public double vArbol() { return vArbol; }
    public StackPane nodo() { return contenedor; }
    public boolean estaMadura() { return yaMadura; }

    public void posicionar(double centroX, double centroY) {
        contenedor.setLayoutX(centroX - TAMANO_BASE / 2.0);
        contenedor.setLayoutY(centroY - TAMANO_BASE / 2.0);
    }

    public double centroX() {
        return contenedor.getLayoutX() + TAMANO_BASE / 2.0;
    }

    public double centroY() {
        return contenedor.getLayoutY() + TAMANO_BASE / 2.0;
    }

    public void actualizarMadurez(double progreso01) {
        double t = Math.max(0.0, Math.min(1.0, progreso01));
        if (paleta != null && paleta.disponible()) {
            sprite.setImage(paleta.frame(t));
        } else {
            respaldoColor.setFill(Color.web("#4caf50").interpolate(Color.web("#d62828"), t));
        }

        if (t >= 1.0 && !yaMadura) {
            yaMadura = true;
            haloMadura.setVisible(true);
            pulsoMadura = new ScaleTransition(Duration.millis(560), haloMadura);
            pulsoMadura.setFromX(0.92);
            pulsoMadura.setFromY(0.92);
            pulsoMadura.setToX(1.22);
            pulsoMadura.setToY(1.22);
            pulsoMadura.setAutoReverse(true);
            pulsoMadura.setCycleCount(Animation.INDEFINITE);
            pulsoMadura.play();
        }
    }

    public void animarCosecha(Runnable alTerminar) {
        interactiva = false;
        detenerPulso();
        ScaleTransition st = new ScaleTransition(Duration.millis(170), contenedor);
        st.setToX(1.42);
        st.setToY(1.42);
        FadeTransition ft = new FadeTransition(Duration.millis(170), contenedor);
        ft.setToValue(0.0);
        ParallelTransition pt = new ParallelTransition(st, ft);
        pt.setOnFinished(e -> alTerminar.run());
        pt.play();
    }

    public void animarCaida(double sueloY, Runnable alTerminar) {
        interactiva = false;
        detenerPulso();
        double deltaY = Math.max(90.0, sueloY - centroY());
        TranslateTransition tt = new TranslateTransition(Duration.millis(480), contenedor);
        tt.setByY(deltaY);
        RotateTransition rt = new RotateTransition(Duration.millis(480), contenedor);
        rt.setByAngle(Math.random() < 0.5 ? 85 : -85);
        FadeTransition ft = new FadeTransition(Duration.millis(480), contenedor);
        ft.setFromValue(1.0);
        ft.setToValue(0.0);
        ParallelTransition pt = new ParallelTransition(tt, rt, ft);
        pt.setOnFinished(e -> alTerminar.run());
        pt.play();
    }

    public void detenerPulso() {
        if (pulsoMadura != null) {
            pulsoMadura.stop();
            pulsoMadura = null;
        }
    }
}
