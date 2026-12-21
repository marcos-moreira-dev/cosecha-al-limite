package com.mmdev.cosecha.presentacion;

import com.mmdev.cosecha.aplicacion.FabricaPartida;
import com.mmdev.cosecha.aplicacion.ServicioSimulacionArbol;
import com.mmdev.cosecha.dominio.Clima;
import com.mmdev.cosecha.dominio.EstadoPartida;
import com.mmdev.cosecha.dominio.EventoJuego;
import com.mmdev.cosecha.dominio.Manzana;
import com.mmdev.cosecha.dominio.ReglasPartida;
import com.mmdev.cosecha.infraestructura.CargadorRecursosFX;
import com.mmdev.cosecha.infraestructura.PreferenciasCliente;
import com.mmdev.cosecha.infraestructura.RelojMonotonico;
import com.mmdev.cosecha.infraestructura.RepositorioPreferencias;
import com.mmdev.cosecha.infraestructura.ReproductorAudioFX;
import com.mmdev.cosecha.presentacion.ui.BotonJuego;
import com.mmdev.cosecha.presentacion.ui.DialogoEstilizado;
import com.mmdev.cosecha.presentacion.ui.IconosSVG;
import javafx.animation.AnimationTimer;
import javafx.scene.Scene;
import javafx.scene.control.ButtonBar;
import javafx.scene.control.ButtonType;
import javafx.scene.control.Dialog;
import javafx.scene.control.Label;
import javafx.scene.input.KeyCode;
import javafx.scene.input.KeyEvent;
import javafx.scene.layout.VBox;
import javafx.stage.Window;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

/**
 * Controlador de presentación. Traduce clics, atajos y fotogramas de JavaFX a
 * casos de uso de la capa de aplicación, y convierte los eventos de dominio en
 * cambios visuales y sonoros. No decide reglas del juego: el clima, el puntaje,
 * la victoria, la derrota y el tiempo pertenecen al dominio y a aplicación.
 */
public final class ControladorJuegoFX {
    private static final String VERSION_APLICACION = "1.0.0";

    private final EscenaPrincipalView vista;
    private final FabricaPartida fabrica = new FabricaPartida();
    private final RelojMonotonico reloj = new RelojMonotonico();
    private final RepositorioPreferencias repoPrefs = new RepositorioPreferencias();
    private final CargadorRecursosFX recursos;
    private final ReproductorAudioFX audio;

    // Reglas editables para la PRÓXIMA partida. La partida activa conserva su propio snapshot.
    private ReglasPartida reglasProximaPartida = ReglasPartida.normal();
    private PreferenciasCliente preferencias;
    private ServicioSimulacionArbol simulacion;

    /** Instante de aparición de cada manzana visible, solo para animar su madurez. */
    private final Map<UUID, Long> aparicionMs = new HashMap<>();
    private long ultimoSpawnMs = 0L;
    private long ultimoFrameNs = 0L;

    // Desplazamiento del reloj de juego para que una pausa no consuma tiempo de partida.
    private long pausaIniciadaMs = 0L;
    private long tiempoPausadoTotalMs = 0L;

    private boolean partidaActiva = false;
    private boolean primeraPartida = true;
    private boolean ayudaAbierta = false;
    private boolean pausadaAntesDeAyuda = false;
    private AnimationTimer loop;

    public ControladorJuegoFX(EscenaPrincipalView vista, CargadorRecursosFX recursos) {
        this.vista = vista;
        this.recursos = recursos;
        this.audio = new ReproductorAudioFX(recursos);
        this.preferencias = repoPrefs.cargar();

        vista.tablero().configurarDensidadLluvia(preferencias.densidadLluvia());
        audio.iniciar(preferencias);
        sincronizarEstadoAudioUI();

        configurarEventos();
        iniciarLoop();
    }

    public void registrarAtajos(Scene scene) {
        scene.addEventFilter(KeyEvent.KEY_PRESSED, e -> {
            if (e.getCode() == KeyCode.M) {
                alternarSilencio();
                e.consume();
            } else if (e.getCode() == KeyCode.P || e.getCode() == KeyCode.ESCAPE) {
                if (ayudaAbierta) {
                    cerrarAyuda();
                    e.consume();
                } else if (partidaActiva) {
                    alternarPausa();
                    e.consume();
                }
            }
        });
    }

    private void configurarEventos() {
        Runnable click = audio::reproducirClickMenu;

        // Portada
        BotonJuego.configurarAccion(vista.portada().btnIniciar(), click, this::iniciarNuevaPartida);
        BotonJuego.configurarAccion(vista.portada().btnConfig(), click, this::abrirConfiguracion);
        BotonJuego.configurarAccion(vista.portada().btnAyuda(), click, this::abrirAyuda);
        BotonJuego.configurarAccion(vista.portada().btnSalir(), click, this::salirAplicacion);

        // Pausa
        BotonJuego.configurarAccion(vista.pausa().btnReanudar(), click, this::alternarPausa);
        BotonJuego.configurarAccion(vista.pausa().btnReiniciar(), click, this::iniciarNuevaPartida);
        BotonJuego.configurarAccion(vista.pausa().btnConfig(), click, this::abrirConfiguracion);
        BotonJuego.configurarAccion(vista.pausa().btnMenu(), click, this::volverAlMenu);

        // Fin de partida
        BotonJuego.configurarAccion(vista.finPartida().btnReintentar(), click, this::iniciarNuevaPartida);
        BotonJuego.configurarAccion(vista.finPartida().btnMenu(), click, this::volverAlMenu);

        // Ayuda
        BotonJuego.configurarAccion(vista.comoJugar().btnCerrar(), click, this::cerrarAyuda);

        // Botones rápidos del HUD
        BotonJuego.configurarAccion(vista.hud().btnPausa(), click, this::alternarPausa);
        BotonJuego.configurarAccion(vista.hud().btnSilencio(), null, this::alternarSilencio);
        BotonJuego.configurarAccion(vista.hud().btnConfig(), click, this::abrirConfiguracion);
        BotonJuego.configurarAccion(vista.hud().btnMenu(), click, this::volverAlMenu);

        // Barra de menú superior
        vista.menuBarra().itemNuevaPartida().setOnAction(e -> {
            audio.reproducirClickMenu();
            iniciarNuevaPartida();
        });
        vista.menuBarra().itemPausar().setOnAction(e -> {
            audio.reproducirClickMenu();
            alternarPausa();
        });
        vista.menuBarra().itemMenuPrincipal().setOnAction(e -> {
            audio.reproducirClickMenu();
            volverAlMenu();
        });
        vista.menuBarra().itemConfig().setOnAction(e -> {
            audio.reproducirClickMenu();
            abrirConfiguracion();
        });
        vista.menuBarra().itemSalir().setOnAction(e -> salirAplicacion());
        vista.menuBarra().itemSilenciar().setOnAction(e -> {
            preferencias = preferencias.conSilenciado(vista.menuBarra().itemSilenciar().isSelected());
            repoPrefs.guardar(preferencias);
            audio.aplicarPreferencias(preferencias);
            sincronizarEstadoAudioUI();
        });
        vista.menuBarra().itemReglas().setOnAction(e -> {
            audio.reproducirClickMenu();
            abrirAyuda();
        });
        vista.menuBarra().itemAcerca().setOnAction(e -> {
            audio.reproducirClickMenu();
            mostrarAcercaDe();
        });
    }

    /** Reloj de juego en milisegundos: tiempo monotónico menos los intervalos en pausa. */
    private long ahoraJuegoMs() {
        long base = reloj.transcurridoMs();
        if (simulacion != null && simulacion.estadoPartida() == EstadoPartida.PAUSADA && pausaIniciadaMs > 0L) {
            return Math.max(0L, pausaIniciadaMs - tiempoPausadoTotalMs);
        }
        return Math.max(0L, base - tiempoPausadoTotalMs);
    }

    /** CU-01 · Iniciar una partida limpia con el snapshot de reglas para la próxima partida. */
    private void iniciarNuevaPartida() {
        // La música alterna automáticamente entre partidas; el jugador nunca elige la pista.
        if (!primeraPartida) {
            audio.alternarPista();
        }
        primeraPartida = false;

        this.simulacion = fabrica.crear(reglasProximaPartida);
        this.aparicionMs.clear();
        this.tiempoPausadoTotalMs = 0L;
        this.pausaIniciadaMs = 0L;
        this.ultimoSpawnMs = ahoraJuegoMs();
        this.partidaActiva = true;
        this.ayudaAbierta = false;

        vista.tablero().limpiarManzanas();
        vista.tablero().setLloviendo(false);
        audio.setLloviendo(false);
        audio.setPausado(false);

        vista.portada().ocultar();
        vista.pausa().ocultar();
        vista.finPartida().ocultar();
        vista.comoJugar().ocultar();
        vista.hud().setVisibleHud(true);
        vista.hud().setPartidaActiva(true);
        vista.hud().setPausada(false);
        vista.menuBarra().setPartidaActiva(true);
        vista.menuBarra().setPausada(false);
        vista.aplicarBlurFondo(false);
        actualizarHud(ahoraJuegoMs());
    }

    private void volverAlMenu() {
        this.partidaActiva = false;
        this.ayudaAbierta = false;
        this.aparicionMs.clear();
        vista.tablero().limpiarManzanas();
        vista.tablero().setLloviendo(false);
        audio.setLloviendo(false);
        audio.setPausado(false);

        vista.hud().setVisibleHud(false);
        vista.hud().setPartidaActiva(false);
        vista.hud().setPausada(false);
        vista.menuBarra().setPartidaActiva(false);
        vista.pausa().ocultar();
        vista.finPartida().ocultar();
        vista.comoJugar().ocultar();
        vista.aplicarBlurFondo(true, 6);
        vista.portada().mostrar();
    }

    private void alternarPausa() {
        if (simulacion == null || !partidaActiva) return;
        if (simulacion.estadoPartida() == EstadoPartida.EN_CURSO) {
            pausarJuego();
        } else if (simulacion.estadoPartida() == EstadoPartida.PAUSADA) {
            reanudarJuego();
        }
    }

    /** CU-06 · Pausar: se congela el reloj de juego, no el reloj monotónico real. */
    private void pausarJuego() {
        if (simulacion == null || simulacion.estadoPartida() != EstadoPartida.EN_CURSO) return;
        pausaIniciadaMs = reloj.transcurridoMs();
        simulacion.pausar();
        audio.setPausado(true);
        vista.hud().setPausada(true);
        vista.menuBarra().setPausada(true);
        vista.aplicarBlurFondo(true, 10);
        actualizarHud(ahoraJuegoMs());
        ReglasPartida r = simulacion.reglas();
        vista.pausa().mostrar(
                simulacion.puntajeTotal(),
                r.puntosParaGanar(),
                simulacion.caidasTotales(),
                r.maxCaidasPermitidas()
        );
    }

    /** CU-07 · Reanudar: se recupera el tiempo de pausa para que no descuente la partida. */
    private void reanudarJuego() {
        if (simulacion == null || simulacion.estadoPartida() != EstadoPartida.PAUSADA) return;
        if (pausaIniciadaMs > 0L) {
            tiempoPausadoTotalMs += (reloj.transcurridoMs() - pausaIniciadaMs);
            pausaIniciadaMs = 0L;
        }
        simulacion.reanudar();
        audio.setPausado(false);
        vista.hud().setPausada(false);
        vista.menuBarra().setPausada(false);
        vista.pausa().ocultar();
        vista.aplicarBlurFondo(false);
    }

    private void abrirAyuda() {
        if (ayudaAbierta) return;
        ayudaAbierta = true;
        pausadaAntesDeAyuda = (simulacion != null && simulacion.estadoPartida() == EstadoPartida.PAUSADA);
        if (partidaActiva && simulacion != null && simulacion.estadoPartida() == EstadoPartida.EN_CURSO) {
            pausaIniciadaMs = reloj.transcurridoMs();
            simulacion.pausar();
            audio.setPausado(true);
            vista.hud().setPausada(true);
            vista.menuBarra().setPausada(true);
        }
        vista.aplicarBlurFondo(true, 10);
        vista.comoJugar().mostrar();
    }

    private void cerrarAyuda() {
        if (!ayudaAbierta) return;
        ayudaAbierta = false;
        vista.comoJugar().ocultar();
        if (partidaActiva && simulacion != null && !pausadaAntesDeAyuda) {
            reanudarJuego();
        } else if (!partidaActiva && vista.portada().nodo().isVisible()) {
            vista.aplicarBlurFondo(true, 6);
        }
    }

    private void alternarSilencio() {
        preferencias = preferencias.conSilenciado(!preferencias.silenciado());
        repoPrefs.guardar(preferencias);
        audio.aplicarPreferencias(preferencias);
        sincronizarEstadoAudioUI();
        if (!preferencias.silenciado()) {
            audio.reproducirClickMenu();
        }
    }

    private void sincronizarEstadoAudioUI() {
        vista.menuBarra().setSilenciado(preferencias.silenciado());
        vista.hud().setSilenciado(preferencias.silenciado());
    }

    private void abrirConfiguracion() {
        boolean pausarTemporalmente = partidaActiva
                && simulacion != null
                && simulacion.estadoPartida() == EstadoPartida.EN_CURSO;
        if (pausarTemporalmente) {
            pausaIniciadaMs = reloj.transcurridoMs();
            simulacion.pausar();
            audio.setPausado(true);
        }

        Window owner = vista.nodo().getScene() != null ? vista.nodo().getScene().getWindow() : null;
        ConfiguracionDialogView.mostrar(owner, recursos, reglasProximaPartida, preferencias).ifPresent(res -> {
            this.reglasProximaPartida = res.reglas();
            this.preferencias = res.preferencias();
            repoPrefs.guardar(preferencias);
            vista.tablero().configurarDensidadLluvia(preferencias.densidadLluvia());
            audio.aplicarPreferencias(preferencias);
            sincronizarEstadoAudioUI();
            actualizarHud(ahoraJuegoMs());
        });

        if (pausarTemporalmente && !vista.pausa().nodo().isVisible()) {
            reanudarJuego();
        }
    }

    private void mostrarAcercaDe() {
        Window owner = vista.nodo().getScene() != null ? vista.nodo().getScene().getWindow() : null;
        Dialog<Void> dialog = new Dialog<>();
        dialog.setTitle("Acerca de — Cosecha al Límite");
        ButtonType cerrar = new ButtonType("Cerrar", ButtonBar.ButtonData.OK_DONE);
        dialog.getDialogPane().getButtonTypes().add(cerrar);

        DialogoEstilizado.aplicarTema(
                dialog, owner, recursos, IconosSVG.INFO,
                "Cosecha al Límite",
                "Versión " + VERSION_APLICACION + " · MMDevCo"
        );

        Label texto = new Label(
                "Un juego de reflejos sobre cosechar manzanas antes de que caigan.\n\n"
                        + "Recoger una manzana verde da pocos puntos; esperar a que madure da muchos más, "
                        + "pero el tiempo corre y la lluvia puede hacerlas caer antes.\n\n"
                        + "Hecho para disfrutar y para aprender cómo se construye un pequeño sistema de software."
        );
        texto.setWrapText(true);
        texto.setMaxWidth(390);
        texto.getStyleClass().add("texto-resumen");
        VBox box = new VBox(8, texto);
        box.setStyle("-fx-padding: 18 22 18 22;");
        dialog.getDialogPane().setContent(box);
        DialogoEstilizado.estilizarBotones(dialog.getDialogPane());
        dialog.showAndWait();
    }

    private void salirAplicacion() {
        detener();
        if (vista.nodo().getScene() != null && vista.nodo().getScene().getWindow() != null) {
            vista.nodo().getScene().getWindow().hide();
        }
    }

    /**
     * Bucle de presentación: alimenta de tiempo al caso de uso CU-04 y traduce
     * sus eventos. El intervalo entre manzanas viene de ReglasPartida; la
     * posición concreta dentro del follaje es una decisión de composición
     * visual de la vista.
     */
    private void iniciarLoop() {
        loop = new AnimationTimer() {
            @Override
            public void handle(long nowNs) {
                double dt = (ultimoFrameNs == 0L) ? 0.016 : (nowNs - ultimoFrameNs) / 1_000_000_000.0;
                ultimoFrameNs = nowNs;
                dt = Math.min(dt, 0.05);

                boolean animarEscenario = !partidaActiva
                        || simulacion == null
                        || simulacion.estadoPartida() == EstadoPartida.EN_CURSO;
                if (animarEscenario) {
                    vista.tablero().renderAnimacion(dt);
                }

                if (!partidaActiva || simulacion == null) return;
                if (simulacion.estadoPartida() != EstadoPartida.EN_CURSO) return;

                long ahoraMs = ahoraJuegoMs();
                ReglasPartida reglasActivas = simulacion.reglas();

                if (ahoraMs - ultimoSpawnMs >= reglasActivas.intervaloAparicionMs()) {
                    ultimoSpawnMs = ahoraMs;
                    double[] posicion = vista.tablero().elegirPosicionNormalizadaEnCopa();
                    List<EventoJuego> eventosAparicion =
                            simulacion.generarManzana(posicion[0], posicion[1], ahoraMs);
                    if (procesarEventos(eventosAparicion, ahoraMs)) {
                        actualizarHud(ahoraMs);
                        return;
                    }
                }

                List<EventoJuego> eventosTick = simulacion.avanzarTick(ahoraMs);
                if (procesarEventos(eventosTick, ahoraMs)) {
                    actualizarHud(ahoraMs);
                    return;
                }

                // Progreso visual de maduración: solo presentación; el estado real lo gobierna Manzana.
                for (Map.Entry<UUID, Long> entrada : aparicionMs.entrySet()) {
                    double progreso = (ahoraMs - entrada.getValue()) / (double) reglasActivas.tiempoMadurarMs();
                    vista.tablero().actualizarMadurez(entrada.getKey(), progreso);
                }
                actualizarHud(ahoraMs);
            }
        };
        loop.start();
    }

    /**
     * Traduce cada hecho de dominio a su efecto de presentación.
     * @return true si la partida terminó y debe detenerse el procesamiento del tick
     */
    private boolean procesarEventos(List<EventoJuego> eventos, long ahoraMs) {
        for (EventoJuego evento : eventos) {
            switch (evento) {
                case EventoJuego.ManzanaAparecio aparecio -> {
                    aparicionMs.put(aparecio.id(), ahoraMs);
                    vista.tablero().agregarManzana(
                            aparecio.id(), aparecio.x(), aparecio.y(), ControladorJuegoFX.this::cosechar);
                }
                case EventoJuego.ManzanaMaduro maduro -> {
                    // El color ya se interpola con el progreso; al llegar al 100 % se activa el halo.
                    vista.tablero().actualizarMadurez(maduro.id(), 1.0);
                }
                case EventoJuego.ClimaCambio cambio -> {
                    boolean lloviendo = (cambio.clima() == Clima.LLUVIA);
                    vista.tablero().setLloviendo(lloviendo);
                    audio.setLloviendo(lloviendo);
                }
                case EventoJuego.ManzanaCayo caida -> {
                    aparicionMs.remove(caida.id());
                    vista.tablero().caerManzana(caida.id());
                    audio.reproducirCaida();
                }
                case EventoJuego.ManzanaCosechada cosecha -> {
                    aparicionMs.remove(cosecha.id());
                    vista.tablero().cosecharManzana(cosecha.id(), cosecha.puntos());
                    audio.reproducirCosecha(cosecha.puntos() >= Manzana.PUNTOS_MADURA);
                }
                case EventoJuego.PartidaTerminada fin -> {
                    terminarPartida(fin);
                    return true;
                }
            }
        }
        return false;
    }

    /** CU-03 · El clic del jugador solo solicita cosechar; aplicación y dominio deciden el resto. */
    private void cosechar(UUID id) {
        if (simulacion == null || simulacion.estadoPartida() != EstadoPartida.EN_CURSO) return;
        long ahoraMs = ahoraJuegoMs();
        List<EventoJuego> eventos = simulacion.intentarCosechar(id);
        if (eventos.isEmpty()) return;
        procesarEventos(eventos, ahoraMs);
        actualizarHud(ahoraMs);
    }

    private void terminarPartida(EventoJuego.PartidaTerminada fin) {
        partidaActiva = false;
        vista.tablero().setLloviendo(false);
        audio.setLloviendo(false);
        audio.setPausado(false);
        vista.hud().setPartidaActiva(false);
        vista.menuBarra().setPartidaActiva(false);
        vista.aplicarBlurFondo(true, 12);

        if (fin.resultadoFinal() == EstadoPartida.GANADA) {
            audio.reproducirVictoria();
        } else {
            audio.reproducirDerrota();
        }
        vista.finPartida().mostrar(fin.resultadoFinal(), fin.motivo(), fin.puntajeTotal());
    }

    private void actualizarHud(long ahoraMs) {
        if (simulacion == null) return;
        ReglasPartida r = simulacion.reglas();
        long tiempoRestanteMs = Math.max(0L, r.duracionMaximaMs() - ahoraMs);
        vista.hud().actualizar(
                simulacion.puntajeTotal(),
                r.puntosParaGanar(),
                simulacion.caidasTotales(),
                r.maxCaidasPermitidas(),
                simulacion.clima(),
                tiempoRestanteMs
        );
    }

    public void detener() {
        if (loop != null) loop.stop();
        audio.detener();
    }
}
