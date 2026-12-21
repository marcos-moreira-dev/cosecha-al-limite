package com.mmdev.cosecha.infraestructura;

import javafx.animation.KeyFrame;
import javafx.animation.KeyValue;
import javafx.animation.Timeline;
import javafx.scene.media.AudioClip;
import javafx.scene.media.Media;
import javafx.scene.media.MediaPlayer;
import javafx.util.Duration;

import java.net.URL;
import java.util.List;
import java.util.Optional;

/**
 * Adaptador de audio desacoplado sobre JavaFX Media/AudioClip.
 *
 * Decisiones de diseño:
 * - Las dos pistas de fondo alternan automáticamente (sin exigir al jugador elegir canción):
 *   al terminar una pista se reproduce la siguiente en ciclo continuo.
 * - Los ambientes de lluvia y viento usan MediaPlayer en bucle con transiciones suaves de volumen.
 * - Los SFX cortos usan AudioClip (WAV PCM pre-cargado) para disparo instantáneo sin latencia.
 * - Todos los MediaPlayer se detienen y liberan con stop()/dispose() al cerrar la aplicación.
 */
public final class ReproductorAudioFX {
    private static final List<String> PLAYLIST_MUSICA = List.of(
            "/assets/audio/bgm_chicken.mp3",
            "/assets/audio/bgm_monkeys.mp3"
    );

    private final CargadorRecursosFX recursos;

    private MediaPlayer musicaFondo;
    private MediaPlayer ambienteLluvia;
    private MediaPlayer ambienteViento;

    private AudioClip sfxMenu;
    private AudioClip sfxCaida;
    private AudioClip sfxVictoria;
    private AudioClip sfxDerrota;

    private int indicePista = 0;
    private Timeline fadeLluvia;
    private Timeline fadeViento;

    private double volumenMusica = 0.32;
    private double volumenEfectos = 0.72;
    private double volumenAmbiente = 0.35;
    private boolean silenciado = false;
    private boolean lloviendo = false;
    private boolean enPausa = false;

    public ReproductorAudioFX(CargadorRecursosFX recursos) {
        this.recursos = recursos;
        cargarEfectos();
    }

    private void cargarEfectos() {
        sfxMenu = cargarClip("/assets/audio/sfx_menu_click.wav");
        sfxCaida = cargarClip("/assets/audio/sfx_caida.wav");
        sfxVictoria = cargarClip("/assets/audio/sfx_victoria.wav");
        sfxDerrota = cargarClip("/assets/audio/sfx_derrota.wav");
    }

    private AudioClip cargarClip(String ruta) {
        try {
            Optional<URL> u = recursos.url(ruta);
            if (u.isEmpty()) return null;
            return new AudioClip(u.get().toExternalForm());
        } catch (Exception ignored) {
            return null;
        }
    }

    public void iniciar(PreferenciasCliente prefs) {
        this.volumenMusica = prefs.volumenMusica();
        this.volumenEfectos = prefs.volumenEfectos();
        this.volumenAmbiente = prefs.volumenAmbiente();
        this.silenciado = prefs.silenciado();

        indicePista = 0;
        reproducirPistaActual();
        iniciarAmbientes();
    }

    /** Alterna automáticamente a la otra pista musical (por ejemplo, al empezar una nueva partida). */
    public void alternarPista() {
        indicePista = (indicePista + 1) % PLAYLIST_MUSICA.size();
        reproducirPistaActual();
    }

    private void reproducirPistaActual() {
        detenerPlayer(musicaFondo);
        musicaFondo = null;

        String ruta = PLAYLIST_MUSICA.get(indicePista);
        Optional<URL> urlOpt = recursos.url(ruta);
        if (urlOpt.isEmpty()) return;

        try {
            Media media = new Media(urlOpt.get().toExternalForm());
            MediaPlayer mp = new MediaPlayer(media);
            mp.setMute(silenciado);
            mp.setVolume(volumenMusica * (enPausa ? 0.45 : 1.0));
            mp.setOnEndOfMedia(this::alternarPista);
            mp.setOnError(() -> {});
            mp.play();
            musicaFondo = mp;
        } catch (Exception ignored) {
            musicaFondo = null;
        }
    }

    private void iniciarAmbientes() {
        ambienteViento = crearLoopAmbiente("/assets/audio/amb_viento.mp3", volumenObjetivoViento());
        ambienteLluvia = crearLoopAmbiente("/assets/audio/amb_lluvia.mp3", 0.0);
    }

    private MediaPlayer crearLoopAmbiente(String ruta, double volumenInicial) {
        Optional<URL> urlOpt = recursos.url(ruta);
        if (urlOpt.isEmpty()) return null;
        try {
            Media media = new Media(urlOpt.get().toExternalForm());
            MediaPlayer mp = new MediaPlayer(media);
            mp.setCycleCount(MediaPlayer.INDEFINITE);
            mp.setMute(silenciado);
            mp.setVolume(volumenInicial);
            mp.setOnError(() -> {});
            mp.play();
            return mp;
        } catch (Exception ignored) {
            return null;
        }
    }

    public void aplicarPreferencias(PreferenciasCliente prefs) {
        this.volumenMusica = prefs.volumenMusica();
        this.volumenEfectos = prefs.volumenEfectos();
        this.volumenAmbiente = prefs.volumenAmbiente();
        this.silenciado = prefs.silenciado();

        aplicarAjustesMusica();
        aplicarAjustesAmbiente(true);
    }

    public void setLloviendo(boolean lloviendo) {
        if (this.lloviendo == lloviendo) return;
        this.lloviendo = lloviendo;
        aplicarAjustesAmbiente(true);
    }

    public void setPausado(boolean pausado) {
        if (this.enPausa == pausado) return;
        this.enPausa = pausado;
        aplicarAjustesMusica();
        aplicarAjustesAmbiente(true);
    }

    private void aplicarAjustesMusica() {
        if (musicaFondo == null) return;
        musicaFondo.setMute(silenciado);
        musicaFondo.setVolume(volumenMusica * (enPausa ? 0.45 : 1.0));
    }

    private void aplicarAjustesAmbiente(boolean conTransicion) {
        transicionarAmbiente(ambienteLluvia, volumenObjetivoLluvia(), conTransicion, true);
        transicionarAmbiente(ambienteViento, volumenObjetivoViento(), conTransicion, false);
    }

    private void transicionarAmbiente(MediaPlayer player, double objetivo, boolean animar, boolean esLluvia) {
        if (player == null) return;
        player.setMute(silenciado);
        Timeline prev = esLluvia ? fadeLluvia : fadeViento;
        if (prev != null) prev.stop();
        if (animar) {
            Timeline tl = new Timeline(new KeyFrame(Duration.millis(900),
                    new KeyValue(player.volumeProperty(), objetivo)));
            if (esLluvia) fadeLluvia = tl; else fadeViento = tl;
            tl.play();
        } else {
            player.setVolume(objetivo);
        }
    }

    private double volumenObjetivoLluvia() {
        if (!lloviendo || enPausa) return 0.0;
        return Math.min(1.0, volumenAmbiente * 0.95);
    }

    private double volumenObjetivoViento() {
        if (enPausa) return volumenAmbiente * 0.12;
        return lloviendo ? volumenAmbiente * 0.48 : volumenAmbiente * 0.22;
    }

    public void reproducirClickMenu() {
        reproducirClip(sfxMenu, volumenEfectos * 0.55, 1.0);
    }

    public void reproducirCosecha(boolean madura) {
        // No hay un archivo de sonido exclusivo para cosechar: se reutiliza el
        // clip de interfaz con distinto tono y ganancia (madura suena más agudo).
        double rate = madura ? 1.24 : 0.88;
        double gain = madura ? volumenEfectos * 0.65 : volumenEfectos * 0.45;
        reproducirClip(sfxMenu, gain, rate);
    }

    public void reproducirCaida() {
        reproducirClip(sfxCaida, volumenEfectos * 0.72, 0.96 + Math.random() * 0.08);
    }

    public void reproducirVictoria() {
        reproducirClip(sfxVictoria, Math.min(1.0, volumenEfectos * 0.85), 1.0);
    }

    public void reproducirDerrota() {
        reproducirClip(sfxDerrota, Math.min(1.0, volumenEfectos * 0.82), 1.0);
    }

    private void reproducirClip(AudioClip clip, double vol, double rate) {
        if (clip == null || silenciado || vol <= 0.001) return;
        try {
            clip.play(Math.max(0.0, Math.min(1.0, vol)), 0.0, rate, 0.0, 1);
        } catch (Exception ignored) {
            // Degradación segura si el dispositivo de audio no está disponible
        }
    }

    private static void detenerPlayer(MediaPlayer mp) {
        if (mp != null) {
            try {
                mp.stop();
                mp.dispose();
            } catch (Exception ignored) {
            }
        }
    }

    public void detener() {
        if (fadeLluvia != null) fadeLluvia.stop();
        if (fadeViento != null) fadeViento.stop();
        detenerPlayer(musicaFondo);
        detenerPlayer(ambienteLluvia);
        detenerPlayer(ambienteViento);
        musicaFondo = null;
        ambienteLluvia = null;
        ambienteViento = null;
    }
}
