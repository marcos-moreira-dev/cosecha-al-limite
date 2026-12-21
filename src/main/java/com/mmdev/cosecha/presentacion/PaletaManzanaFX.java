package com.mmdev.cosecha.presentacion;

import javafx.scene.image.Image;
import javafx.scene.image.PixelReader;
import javafx.scene.image.PixelWriter;
import javafx.scene.image.WritableImage;
import javafx.scene.paint.Color;

public final class PaletaManzanaFX {
    private static final int NIVELES = 21;
    private final Image[] frames;

    public PaletaManzanaFX(Image baseVerde) {
        if (baseVerde == null || baseVerde.getWidth() <= 0 || baseVerde.getHeight() <= 0) {
            this.frames = new Image[0];
            return;
        }
        this.frames = new Image[NIVELES];
        int w = (int) Math.round(baseVerde.getWidth());
        int h = (int) Math.round(baseVerde.getHeight());
        PixelReader pr = baseVerde.getPixelReader();

        for (int i = 0; i < NIVELES; i++) {
            double t = i / (double) (NIVELES - 1);
            frames[i] = (i == 0 || pr == null) ? baseVerde : generarFrame(pr, w, h, t);
        }
    }

    private Image generarFrame(PixelReader pr, int w, int h, double progreso01) {
        WritableImage wi = new WritableImage(w, h);
        PixelWriter pw = wi.getPixelWriter();

        // Suavizado para transición agradable verde -> amarillo dorado -> rojo intenso
        double t = progreso01 * progreso01 * (3 - 2 * progreso01);
        double targetHue = 5.0; // Rojo manzana madura

        for (int y = 0; y < h; y++) {
            for (int x = 0; x < w; x++) {
                int argb = pr.getArgb(x, y);
                int a = (argb >>> 24) & 0xFF;
                if (a == 0) {
                    pw.setArgb(x, y, 0);
                    continue;
                }
                Color c = pr.getColor(x, y);
                double hue = c.getHue();       // 0..360
                double sat = c.getSaturation(); // 0..1
                double bri = c.getBrightness(); // 0..1

                // Máscara suave sobre el cuerpo verde-amarillo (hue ~46..90, sat > 0.22)
                // Deja intacta la hoja (hue ~106) y el tallo marrón (hue ~27)
                double peso = pesoCuerpoManzana(hue, sat, y / (double) h);
                if (peso <= 0.001) {
                    pw.setArgb(x, y, argb);
                    continue;
                }

                double factor = peso * t;
                // Interpola por el camino corto hacia el rojo pasando por dorado
                double nuevoHue = hue + (targetHue - hue) * factor;
                if (nuevoHue < 0) nuevoHue += 360.0;
                double nuevaSat;
                if (bri > 0.84) {
                    // Mantener los brillos especulares limpios y rosados/blancos naturales
                    nuevaSat = sat * (1.0 - 0.55 * factor);
                } else {
                    nuevaSat = Math.min(0.95, sat * (1.0 + 0.58 * factor));
                }
                double nuevoBri = bri * (1.0 - 0.08 * factor);

                Color out = Color.hsb(nuevoHue, nuevaSat, nuevoBri, c.getOpacity());
                pw.setColor(x, y, out);
            }
        }
        return wi;
    }

    private static double pesoCuerpoManzana(double hue, double sat, double yRel) {
        // Excluir zona superior de hoja/tallo si está muy arriba y desaturada
        if (yRel < 0.28 && sat < 0.30) return 0.0;
        if (sat < 0.22) return 0.0;

        // Núcleo de la manzana: hue 54..84 (cuerpo observado ~68-70°), transición suave en bordes
        double pHue;
        if (hue >= 52.0 && hue <= 84.0) {
            pHue = 1.0;
        } else if (hue >= 40.0 && hue < 52.0) {
            pHue = (hue - 40.0) / 12.0;
        } else if (hue > 84.0 && hue <= 94.0) {
            pHue = (94.0 - hue) / 10.0;
        } else {
            return 0.0;
        }

        double pSat = Math.min(1.0, (sat - 0.22) / 0.14);
        return pHue * pSat;
    }

    public boolean disponible() {
        return frames.length > 0;
    }

    public Image frame(double progreso01) {
        if (frames.length == 0) return null;
        double t = Math.max(0.0, Math.min(1.0, progreso01));
        int idx = (int) Math.round(t * (frames.length - 1));
        return frames[idx];
    }
}
