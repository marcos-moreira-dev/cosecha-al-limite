package com.mmdev.cosecha.presentacion;

import com.mmdev.cosecha.dominio.Clima;
import com.mmdev.cosecha.dominio.ReglasPartida;
import com.mmdev.cosecha.presentacion.ui.BotonJuego;
import com.mmdev.cosecha.presentacion.ui.IconosSVG;
import com.mmdev.cosecha.presentacion.ui.PildoraHud;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.image.Image;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;

import java.util.Locale;

/**
 * Barra superior de información de partida. Muestra solo datos útiles para el
 * jugador: avance hacia la meta, descuidos, clima y tiempo restante.
 */
public final class HudOverlayView {
    private static final long UMBRAL_TIEMPO_URGENTE_MS = 15_000L;

    private final HBox contenedor = new HBox();
    private final PildoraHud pildoraPuntos;
    private final PildoraHud pildoraCaidas;
    private final PildoraHud pildoraClima;
    private final PildoraHud pildoraTiempo;

    private final Button btnPausa;
    private final Button btnSilencio;
    private final Button btnConfig;
    private final Button btnMenu;

    public HudOverlayView(Image iconoManzanaMadura, ReglasPartida reglas) {
        contenedor.getStyleClass().add("hud-bar");
        contenedor.setAlignment(Pos.CENTER_LEFT);

        pildoraPuntos = new PildoraHud(
                IconosSVG.FRUTO_RESPALDO, "COSECHA", "0 / " + reglas.puntosParaGanar(), true, "pildora-puntos");
        pildoraPuntos.setIconoNodo(IconosSVG.sprite(iconoManzanaMadura, 24, IconosSVG.FRUTO_RESPALDO));

        pildoraCaidas = new PildoraHud(
                IconosSVG.GOTA, "CAÍDAS", "0 / " + reglas.maxCaidasPermitidas(), false, "pildora-caidas-ok");

        pildoraClima = new PildoraHud(IconosSVG.SOL, "CLIMA", "Soleado", false, "pildora-clima-soleado");

        pildoraTiempo = new PildoraHud(
                IconosSVG.RELOJ, "TIEMPO", formatearTiempo(reglas.duracionMaximaMs()), false,
                "pildora-tiempo-normal");

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        btnPausa = BotonJuego.crearIconoHud(IconosSVG.PAUSA, "Pausar / Reanudar (P o Esc)");
        btnSilencio = BotonJuego.crearIconoHud(IconosSVG.VOLUMEN_ON, "Silenciar / Activar audio (M)");
        btnConfig = BotonJuego.crearIconoHud(IconosSVG.CONFIG, "Configuración (Ctrl+,)");
        btnMenu = BotonJuego.crearIconoHud(IconosSVG.MENU, "Volver al menú principal");

        HBox accionesRapidas = new HBox(7, btnPausa, btnSilencio, btnConfig, btnMenu);
        accionesRapidas.setAlignment(Pos.CENTER_RIGHT);

        contenedor.getChildren().addAll(
                pildoraPuntos.nodo(),
                pildoraCaidas.nodo(),
                pildoraClima.nodo(),
                pildoraTiempo.nodo(),
                spacer,
                accionesRapidas
        );
        setPartidaActiva(false);
    }

    public HBox nodo() { return contenedor; }
    public Button btnPausa() { return btnPausa; }
    public Button btnSilencio() { return btnSilencio; }
    public Button btnConfig() { return btnConfig; }
    public Button btnMenu() { return btnMenu; }

    public void setVisibleHud(boolean visible) {
        contenedor.setVisible(visible);
        contenedor.setManaged(visible);
    }

    public void setPartidaActiva(boolean activa) {
        btnPausa.setDisable(!activa);
        btnMenu.setDisable(!activa);
    }

    public void setPausada(boolean pausada) {
        BotonJuego.actualizarIcono(btnPausa, pausada ? IconosSVG.PLAY : IconosSVG.PAUSA, 16);
    }

    public void setSilenciado(boolean silenciado) {
        BotonJuego.actualizarIcono(btnSilencio, silenciado ? IconosSVG.VOLUMEN_OFF : IconosSVG.VOLUMEN_ON, 16);
    }

    public void actualizar(
            int puntos,
            int meta,
            int caidas,
            int maxCaidas,
            Clima clima,
            long tiempoRestanteMs
    ) {
        pildoraPuntos.setValor(puntos + " / " + meta);
        pildoraPuntos.setProgreso(meta <= 0 ? 0.0 : puntos / (double) meta);

        pildoraCaidas.setValor(caidas + " / " + maxCaidas);
        double ratioCaidas = maxCaidas <= 0 ? 0.0 : caidas / (double) maxCaidas;
        if (ratioCaidas >= 0.8) {
            pildoraCaidas.reemplazarClaseEstado("pildora-caidas-critica", "pildora-caidas-ok", "pildora-caidas-alerta");
        } else if (ratioCaidas >= 0.5) {
            pildoraCaidas.reemplazarClaseEstado("pildora-caidas-alerta", "pildora-caidas-ok", "pildora-caidas-critica");
        } else {
            pildoraCaidas.reemplazarClaseEstado("pildora-caidas-ok", "pildora-caidas-alerta", "pildora-caidas-critica");
        }

        if (clima == Clima.LLUVIA) {
            pildoraClima.setIcono(IconosSVG.LLUVIA);
            pildoraClima.setValor("Lluvia");
            pildoraClima.reemplazarClaseEstado("pildora-clima-lluvia", "pildora-clima-soleado");
        } else {
            pildoraClima.setIcono(IconosSVG.SOL);
            pildoraClima.setValor("Soleado");
            pildoraClima.reemplazarClaseEstado("pildora-clima-soleado", "pildora-clima-lluvia");
        }

        long restanteSeguroMs = Math.max(0L, tiempoRestanteMs);
        pildoraTiempo.setValor(formatearTiempo(restanteSeguroMs));
        if (restanteSeguroMs <= UMBRAL_TIEMPO_URGENTE_MS) {
            pildoraTiempo.reemplazarClaseEstado(
                    "pildora-tiempo-urgente", "pildora-tiempo-normal", "pildora-tiempo-urgente");
        } else {
            pildoraTiempo.reemplazarClaseEstado(
                    "pildora-tiempo-normal", "pildora-tiempo-normal", "pildora-tiempo-urgente");
        }
    }

    /** Formatea milisegundos restantes como m:ss redondeando hacia arriba el segundo en curso. */
    static String formatearTiempo(long milisegundos) {
        long segundosTotales = Math.max(0L, (milisegundos + 999L) / 1000L);
        long minutos = segundosTotales / 60L;
        long segundos = segundosTotales % 60L;
        return String.format(Locale.ROOT, "%d:%02d", minutos, segundos);
    }
}
