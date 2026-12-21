package com.mmdev.cosecha.presentacion;

import com.mmdev.cosecha.infraestructura.CargadorRecursosFX;
import javafx.animation.FadeTransition;
import javafx.animation.ParallelTransition;
import javafx.animation.TranslateTransition;
import javafx.geometry.Rectangle2D;
import javafx.scene.canvas.Canvas;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.control.Label;
import javafx.scene.effect.GaussianBlur;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.image.PixelReader;
import javafx.scene.layout.Pane;
import javafx.scene.layout.StackPane;
import javafx.scene.paint.Color;
import javafx.scene.shape.Ellipse;
import javafx.scene.shape.Rectangle;
import javafx.scene.transform.Rotate;
import javafx.util.Duration;

import java.util.*;
import java.util.function.Consumer;

public final class TableroArbolView {
    private record Gota(double x, double y, double velocidad, double largo) {}
    private record PuntoFollaje(double u, double v) {}

    private final StackPane raiz = new StackPane();
    private final Pane capaEscenario = new Pane();
    private final ImageView cieloSoleado = new ImageView();
    private final ImageView cieloLluvia = new ImageView();
    private final Rectangle filtroAtmosfera = new Rectangle();
    private final ImageView pastizal = new ImageView();
    private final Ellipse sombraTronco = new Ellipse();
    private final ImageView arbolView = new ImageView();
    private final Rotate brisaArbol = new Rotate(0);

    private final Pane capaManzanas = new Pane();
    private final Pane capaPopups = new Pane();
    private final Canvas capaLluvia = new Canvas(960, 600);

    private final Map<UUID, NodoManzanaFX> nodos = new HashMap<>();
    private final List<Gota> gotas = new ArrayList<>();
    private final List<PuntoFollaje> puntosFollaje = new ArrayList<>();
    private final Random random = new Random();
    private final PaletaManzanaFX paletaManzana;

    private FadeTransition transicionCielo;
    private boolean lloviendo = false;
    private double faseBrisa = 0.0;

    // Geometría actual del árbol dentro del tablero para mantener manzanas ancladas al redimensionar
    private double arbolX = 0;
    private double arbolY = 0;
    private double arbolW = 0;
    private double arbolH = 0;

    public TableroArbolView(CargadorRecursosFX recursos, PaletaManzanaFX paletaCompartida) {
        recursos.imagenEscalado("/assets/images/cielo_soleado.jpg", 1600, 1060).ifPresent(cieloSoleado::setImage);
        recursos.imagenEscalado("/assets/images/nubes_lluvia.jpg", 1400, 935).ifPresent(cieloLluvia::setImage);
        recursos.imagenEscalado("/assets/images/pastizal.png", 1400, 940).ifPresent(pastizal::setImage);
        Optional<Image> arbolOpt = recursos.imagenEscalado("/assets/images/arbol.png", 1200, 650);
        arbolOpt.ifPresent(img -> {
            arbolView.setImage(img);
            muestrearFollaje(img);
        });

        if (paletaCompartida != null) {
            this.paletaManzana = paletaCompartida;
        } else {
            Image manzanaBase = recursos.imagenEscalado("/assets/images/manzana_verde.png", 96, 96).orElse(null);
            this.paletaManzana = new PaletaManzanaFX(manzanaBase);
        }

        cieloSoleado.setSmooth(true);
        cieloLluvia.setSmooth(true);
        cieloLluvia.setOpacity(0.0);
        pastizal.setSmooth(true);
        arbolView.setSmooth(true);
        arbolView.setPreserveRatio(true);
        arbolView.getTransforms().add(brisaArbol);

        filtroAtmosfera.setFill(Color.rgb(255, 240, 195, 0.05));
        filtroAtmosfera.setMouseTransparent(true);

        sombraTronco.setFill(Color.rgb(12, 24, 10, 0.42));
        sombraTronco.setEffect(new GaussianBlur(16));
        sombraTronco.setMouseTransparent(true);

        capaEscenario.getChildren().addAll(cieloSoleado, cieloLluvia, filtroAtmosfera, pastizal, sombraTronco, arbolView);
        capaEscenario.setMouseTransparent(true);

        capaPopups.setMouseTransparent(true);
        capaLluvia.widthProperty().bind(raiz.widthProperty());
        capaLluvia.heightProperty().bind(raiz.heightProperty());
        capaLluvia.setMouseTransparent(true);

        raiz.getChildren().addAll(capaEscenario, capaManzanas, capaPopups, capaLluvia);
        raiz.setMinSize(480, 320);

        raiz.widthProperty().addListener((obs, o, n) -> relayoutEscenario());
        raiz.heightProperty().addListener((obs, o, n) -> relayoutEscenario());

        configurarDensidadLluvia(160);
    }

    public StackPane nodo() { return raiz; }

    private void muestrearFollaje(Image arbolImg) {
        puntosFollaje.clear();
        PixelReader pr = arbolImg.getPixelReader();
        if (pr == null) return;
        int w = (int) Math.round(arbolImg.getWidth());
        int h = (int) Math.round(arbolImg.getHeight());
        int paso = Math.max(8, w / 90);

        for (int y = (int) (h * 0.10); y < (int) (h * 0.68); y += paso) {
            for (int x = (int) (w * 0.14); x < (int) (w * 0.86); x += paso) {
                Color c = pr.getColor(x, y);
                // Píxeles opacos claramente verdes de la copa (evita tronco y bordes transparentes)
                if (c.getOpacity() > 0.90 && c.getGreen() > c.getRed() * 1.10 && c.getGreen() > c.getBlue() * 1.18) {
                    // Verificar vecindad sólida para que la manzana no quede en el borde del cielo
                    int nx = Math.min(w - 1, x + paso);
                    int px = Math.max(0, x - paso);
                    int ny = Math.min(h - 1, y + paso);
                    int py = Math.max(0, y - paso);
                    if (pr.getColor(nx, y).getOpacity() > 0.85
                            && pr.getColor(px, y).getOpacity() > 0.85
                            && pr.getColor(x, ny).getOpacity() > 0.85
                            && pr.getColor(x, py).getOpacity() > 0.85) {
                        puntosFollaje.add(new PuntoFollaje(x / (double) w, y / (double) h));
                    }
                }
            }
        }
    }

    private PuntoFollaje elegirPosicionEnCopa() {
        if (puntosFollaje.isEmpty()) {
            return new PuntoFollaje(0.24 + random.nextDouble() * 0.52, 0.18 + random.nextDouble() * 0.36);
        }
        // Intentar separar las manzanas entre sí para que la copa luzca natural
        for (int intento = 0; intento < 18; intento++) {
            PuntoFollaje cand = puntosFollaje.get(random.nextInt(puntosFollaje.size()));
            boolean muyCerca = false;
            for (NodoManzanaFX n : nodos.values()) {
                double dx = cand.u() - n.uArbol();
                double dy = cand.v() - n.vArbol();
                if (dx * dx + dy * dy < 0.0042) {
                    muyCerca = true;
                    break;
                }
            }
            if (!muyCerca) return cand;
        }
        return puntosFollaje.get(random.nextInt(puntosFollaje.size()));
    }

    /**
     * Propone una coordenada normalizada [0,1] dentro del follaje visible.
     * Es una decisión de composición visual: el controlador la entrega como
     * dato al caso de uso de generación para que la identidad y la posición
     * de la manzana tengan una sola fuente y no se elijan dos veces.
     */
    public double[] elegirPosicionNormalizadaEnCopa() {
        PuntoFollaje punto = elegirPosicionEnCopa();
        return new double[] { punto.u(), punto.v() };
    }

    private void relayoutEscenario() {
        double w = raiz.getWidth();
        double h = raiz.getHeight();
        if (w <= 0 || h <= 0) return;

        aplicarCover(cieloSoleado, w, h);
        aplicarCover(cieloLluvia, w, h);
        filtroAtmosfera.setWidth(w);
        filtroAtmosfera.setHeight(h);

        // Pastizal: mostrar la franja inferior de colinas (34% inferior del PNG) con proporción natural
        Image imgPast = pastizal.getImage();
        if (imgPast != null && imgPast.getHeight() > 0) {
            double altoPastizal = Math.max(120, h * 0.34);
            double vpY = imgPast.getHeight() * 0.64;
            double vpH = imgPast.getHeight() - vpY;
            double vpW = imgPast.getWidth();
            double escala = Math.max(w / vpW, altoPastizal / vpH);
            double recorteW = Math.min(vpW, w / escala);
            double recorteX = (vpW - recorteW) / 2.0;

            pastizal.setViewport(new Rectangle2D(recorteX, vpY, recorteW, vpH));
            pastizal.setFitWidth(w);
            pastizal.setFitHeight(altoPastizal);
            pastizal.setLayoutX(0);
            pastizal.setLayoutY(h - altoPastizal);
        }

        // Árbol: recortar el óvalo plano de la base (último 3.2%) y añadir sombra suave al suelo
        Image imgArbol = arbolView.getImage();
        if (imgArbol != null && imgArbol.getWidth() > 0 && imgArbol.getHeight() > 0) {
            double recorteAlto = imgArbol.getHeight() * 0.968;
            arbolView.setViewport(new Rectangle2D(0, 0, imgArbol.getWidth(), recorteAlto));

            double ratio = imgArbol.getWidth() / recorteAlto;
            double maxH = h * 0.89;
            double maxW = w * 0.94;
            arbolW = maxW;
            arbolH = arbolW / ratio;
            if (arbolH > maxH) {
                arbolH = maxH;
                arbolW = arbolH * ratio;
            }
            arbolX = (w - arbolW) / 2.0;
            arbolY = h - arbolH - h * 0.055;

            arbolView.setFitWidth(arbolW);
            arbolView.setFitHeight(arbolH);
            arbolView.setLayoutX(arbolX);
            arbolView.setLayoutY(arbolY);

            sombraTronco.setCenterX(arbolX + arbolW * 0.50);
            sombraTronco.setCenterY(arbolY + arbolH * 0.992);
            sombraTronco.setRadiusX(arbolW * 0.14);
            sombraTronco.setRadiusY(Math.max(8, arbolH * 0.022));

            brisaArbol.setPivotX(arbolW * 0.50);
            brisaArbol.setPivotY(arbolH * 0.96);
        } else {
            arbolX = w * 0.1;
            arbolY = h * 0.08;
            arbolW = w * 0.8;
            arbolH = h * 0.84;
        }

        for (NodoManzanaFX n : nodos.values()) {
            posicionarNodoEnArbol(n);
        }
    }

    private void posicionarNodoEnArbol(NodoManzanaFX nodo) {
        double px = arbolX + nodo.uArbol() * arbolW;
        double py = arbolY + (nodo.vArbol() / 0.968) * arbolH;
        nodo.posicionar(px, py);
    }

    private static void aplicarCover(ImageView view, double targetW, double targetH) {
        Image img = view.getImage();
        if (img == null || img.getWidth() <= 0 || img.getHeight() <= 0) return;
        double iw = img.getWidth();
        double ih = img.getHeight();
        double targetRatio = targetW / targetH;
        double imgRatio = iw / ih;

        double vw, vh, vx, vy;
        if (imgRatio > targetRatio) {
            vh = ih;
            vw = ih * targetRatio;
            vx = (iw - vw) / 2.0;
            vy = 0;
        } else {
            vw = iw;
            vh = iw / targetRatio;
            vx = 0;
            vy = (ih - vh) / 2.0;
        }
        view.setViewport(new Rectangle2D(vx, vy, vw, vh));
        view.setFitWidth(targetW);
        view.setFitHeight(targetH);
        view.setLayoutX(0);
        view.setLayoutY(0);
    }

    public void configurarDensidadLluvia(int cantidad) {
        gotas.clear();
        double w = Math.max(960, raiz.getWidth());
        double h = Math.max(600, raiz.getHeight());
        for (int i = 0; i < cantidad; i++) {
            gotas.add(new Gota(
                    random.nextDouble() * w,
                    random.nextDouble() * h,
                    360 + random.nextDouble() * 280,
                    12 + random.nextDouble() * 14
            ));
        }
    }

    public void setLloviendo(boolean lloviendo) {
        if (this.lloviendo == lloviendo && transicionCielo == null) return;
        this.lloviendo = lloviendo;

        if (transicionCielo != null) transicionCielo.stop();
        transicionCielo = new FadeTransition(Duration.millis(850), cieloLluvia);
        transicionCielo.setToValue(lloviendo ? 1.0 : 0.0);
        transicionCielo.play();

        filtroAtmosfera.setFill(lloviendo
                ? Color.rgb(24, 42, 62, 0.24)
                : Color.rgb(255, 240, 195, 0.05));

        if (!lloviendo) {
            GraphicsContext gc = capaLluvia.getGraphicsContext2D();
            gc.clearRect(0, 0, capaLluvia.getWidth(), capaLluvia.getHeight());
        }
    }

    public void agregarManzana(UUID id, double xNormalizada, double yNormalizada, Consumer<UUID> onCosechar) {
        if (arbolW <= 0 || arbolH <= 0) relayoutEscenario();
        NodoManzanaFX nodo = new NodoManzanaFX(
                id, xNormalizada, yNormalizada, paletaManzana, () -> onCosechar.accept(id));
        posicionarNodoEnArbol(nodo);
        nodos.put(id, nodo);
        capaManzanas.getChildren().add(nodo.nodo());
    }

    public void actualizarMadurez(UUID id, double progreso01) {
        NodoManzanaFX nodo = nodos.get(id);
        if (nodo != null) nodo.actualizarMadurez(progreso01);
    }

    public void cosecharManzana(UUID id, int puntos) {
        NodoManzanaFX nodo = nodos.remove(id);
        if (nodo == null) return;
        double x = nodo.centroX();
        double y = nodo.centroY();
        boolean madura = puntos >= 10;
        mostrarPopup(madura ? "+" + puntos + " ¡Madura!" : "+" + puntos, x, y,
                madura ? "popup-puntos-madura" : "popup-puntos-verde");
        nodo.animarCosecha(() -> capaManzanas.getChildren().remove(nodo.nodo()));
    }

    public void caerManzana(UUID id) {
        NodoManzanaFX nodo = nodos.remove(id);
        if (nodo == null) return;
        double sueloY = Math.max(200.0, raiz.getHeight() - 32.0);
        mostrarPopup("¡Cayó!", nodo.centroX(), nodo.centroY(), "popup-fallo");
        nodo.animarCaida(sueloY, () -> capaManzanas.getChildren().remove(nodo.nodo()));
    }

    private void mostrarPopup(String texto, double x, double y, String claseCss) {
        Label lbl = new Label(texto);
        lbl.getStyleClass().add(claseCss);
        lbl.setLayoutX(x - 36);
        lbl.setLayoutY(y - 18);
        capaPopups.getChildren().add(lbl);

        TranslateTransition tt = new TranslateTransition(Duration.millis(720), lbl);
        tt.setByY(-46);
        FadeTransition ft = new FadeTransition(Duration.millis(720), lbl);
        ft.setFromValue(1.0);
        ft.setToValue(0.0);

        ParallelTransition pt = new ParallelTransition(tt, ft);
        pt.setOnFinished(e -> capaPopups.getChildren().remove(lbl));
        pt.play();
    }

    public void limpiarManzanas() {
        for (NodoManzanaFX n : nodos.values()) {
            n.detenerPulso();
        }
        nodos.clear();
        capaManzanas.getChildren().clear();
        capaPopups.getChildren().clear();
    }

    public void renderAnimacion(double dtSegundos) {
        // Sutil brisa en el árbol (más viva cuando llueve)
        faseBrisa += dtSegundos * (lloviendo ? 2.4 : 1.0);
        double amplitud = lloviendo ? 1.15 : 0.35;
        brisaArbol.setAngle(Math.sin(faseBrisa) * amplitud);

        if (!lloviendo) return;
        double w = capaLluvia.getWidth();
        double h = capaLluvia.getHeight();
        if (w <= 0 || h <= 0) return;

        GraphicsContext gc = capaLluvia.getGraphicsContext2D();
        gc.clearRect(0, 0, w, h);
        gc.setStroke(Color.rgb(205, 232, 255, 0.56));
        gc.setLineWidth(1.5);

        for (int i = 0; i < gotas.size(); i++) {
            Gota g = gotas.get(i);
            double ny = g.y + g.velocidad * dtSegundos;
            double nx = g.x - 88 * dtSegundos;
            if (ny > h || nx < -20) {
                ny = -random.nextDouble() * 40;
                nx = random.nextDouble() * (w + 120);
            }
            gotas.set(i, new Gota(nx, ny, g.velocidad, g.largo));
            gc.strokeLine(nx, ny, nx - g.largo * 0.25, ny + g.largo);
        }
    }
}
