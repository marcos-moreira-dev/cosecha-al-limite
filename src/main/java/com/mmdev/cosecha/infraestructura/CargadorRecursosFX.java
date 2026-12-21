package com.mmdev.cosecha.infraestructura;

import javafx.scene.image.Image;
import javafx.scene.text.Font;

import java.io.InputStream;
import java.net.URL;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

/**
 * Cargador centralizado con caché en memoria y degradación segura para recursos del classpath.
 * Memoriza también los resultados vacíos (null) para no repetir lecturas fallidas de disco/JAR.
 */
public final class CargadorRecursosFX {
    private final Map<String, Image> imagenes = new HashMap<>();
    private final Map<String, Font> fuentes = new HashMap<>();

    public Optional<Image> imagen(String rutaClasspath) {
        return imagenEscalado(rutaClasspath, 0, 0);
    }

    public Optional<Image> imagenEscalado(String rutaClasspath, double maxAncho, double maxAlto) {
        String key = rutaClasspath + "@" + (int) maxAncho + "x" + (int) maxAlto;
        if (imagenes.containsKey(key)) {
            return Optional.ofNullable(imagenes.get(key));
        }
        try (InputStream is = getClass().getResourceAsStream(rutaClasspath)) {
            if (is == null) {
                imagenes.put(key, null);
                return Optional.empty();
            }
            Image img = (maxAncho > 0 || maxAlto > 0)
                    ? new Image(is, maxAncho, maxAlto, true, true)
                    : new Image(is);
            imagenes.put(key, img);
            return Optional.of(img);
        } catch (Exception ex) {
            imagenes.put(key, null);
            return Optional.empty();
        }
    }

    public Optional<Font> cargarFuente(String rutaClasspath, double tamano) {
        String key = rutaClasspath + "@" + tamano;
        if (fuentes.containsKey(key)) {
            return Optional.ofNullable(fuentes.get(key));
        }
        try (InputStream is = getClass().getResourceAsStream(rutaClasspath)) {
            if (is == null) {
                fuentes.put(key, null);
                return Optional.empty();
            }
            Font f = Font.loadFont(is, tamano);
            fuentes.put(key, f);
            return Optional.ofNullable(f);
        } catch (Exception ignored) {
            fuentes.put(key, null);
            return Optional.empty();
        }
    }

    public Optional<URL> url(String rutaClasspath) {
        return Optional.ofNullable(getClass().getResource(rutaClasspath));
    }
}
