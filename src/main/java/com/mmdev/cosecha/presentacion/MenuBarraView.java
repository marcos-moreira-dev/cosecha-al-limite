package com.mmdev.cosecha.presentacion;

import com.mmdev.cosecha.presentacion.ui.IconosSVG;
import javafx.scene.control.CheckMenuItem;
import javafx.scene.control.Menu;
import javafx.scene.control.MenuBar;
import javafx.scene.control.MenuItem;
import javafx.scene.control.SeparatorMenuItem;
import javafx.scene.input.KeyCode;
import javafx.scene.input.KeyCodeCombination;
import javafx.scene.input.KeyCombination;

public final class MenuBarraView {
    private final MenuBar menuBar = new MenuBar();
    private final MenuItem itemNuevaPartida = new MenuItem("Nueva partida");
    private final MenuItem itemPausar = new MenuItem("Pausar");
    private final MenuItem itemMenuPrincipal = new MenuItem("Volver al menú");
    private final MenuItem itemConfig = new MenuItem("Configuración...");
    private final MenuItem itemSalir = new MenuItem("Salir");

    private final CheckMenuItem itemSilenciar = new CheckMenuItem("Silenciar todo");

    private final MenuItem itemReglas = new MenuItem("Cómo jugar");
    private final MenuItem itemAcerca = new MenuItem("Acerca de");

    public MenuBarraView() {
        itemNuevaPartida.setGraphic(IconosSVG.menu(IconosSVG.PLAY, 14));
        itemNuevaPartida.setAccelerator(new KeyCodeCombination(KeyCode.N, KeyCombination.CONTROL_DOWN));

        itemPausar.setGraphic(IconosSVG.menu(IconosSVG.PAUSA, 14));
        itemPausar.setDisable(true);

        itemMenuPrincipal.setGraphic(IconosSVG.menu(IconosSVG.MENU, 14));
        itemMenuPrincipal.setDisable(true);

        itemConfig.setGraphic(IconosSVG.menu(IconosSVG.CONFIG, 14));
        itemConfig.setAccelerator(new KeyCodeCombination(KeyCode.COMMA, KeyCombination.CONTROL_DOWN));

        itemSalir.setGraphic(IconosSVG.menu(IconosSVG.SALIR, 14));
        itemSalir.setAccelerator(new KeyCodeCombination(KeyCode.Q, KeyCombination.CONTROL_DOWN));

        Menu menuJuego = new Menu("Juego");
        menuJuego.getItems().addAll(
                itemNuevaPartida,
                itemPausar,
                itemMenuPrincipal,
                new SeparatorMenuItem(),
                itemConfig,
                new SeparatorMenuItem(),
                itemSalir
        );

        itemSilenciar.setGraphic(IconosSVG.menu(IconosSVG.VOLUMEN_OFF, 14));

        Menu menuAudio = new Menu("Audio");
        menuAudio.getItems().add(itemSilenciar);

        itemReglas.setGraphic(IconosSVG.menu(IconosSVG.AYUDA, 14));
        itemReglas.setAccelerator(new KeyCodeCombination(KeyCode.F1));

        itemAcerca.setGraphic(IconosSVG.menu(IconosSVG.INFO, 14));

        Menu menuAyuda = new Menu("Ayuda");
        menuAyuda.getItems().addAll(itemReglas, itemAcerca);

        menuBar.getMenus().addAll(menuJuego, menuAudio, menuAyuda);
    }

    public MenuBar nodo() { return menuBar; }
    public MenuItem itemNuevaPartida() { return itemNuevaPartida; }
    public MenuItem itemPausar() { return itemPausar; }
    public MenuItem itemMenuPrincipal() { return itemMenuPrincipal; }
    public MenuItem itemConfig() { return itemConfig; }
    public CheckMenuItem itemSilenciar() { return itemSilenciar; }
    public MenuItem itemSalir() { return itemSalir; }
    public MenuItem itemReglas() { return itemReglas; }
    public MenuItem itemAcerca() { return itemAcerca; }

    public void setPartidaActiva(boolean activa) {
        itemPausar.setDisable(!activa);
        itemMenuPrincipal.setDisable(!activa);
        if (!activa) {
            itemPausar.setText("Pausar");
            itemPausar.setGraphic(IconosSVG.menu(IconosSVG.PAUSA, 14));
        }
    }

    public void setPausada(boolean pausada) {
        itemPausar.setText(pausada ? "Reanudar" : "Pausar");
        itemPausar.setGraphic(IconosSVG.menu(pausada ? IconosSVG.PLAY : IconosSVG.PAUSA, 14));
    }

    public void setSilenciado(boolean silenciado) {
        itemSilenciar.setSelected(silenciado);
        itemSilenciar.setGraphic(IconosSVG.menu(silenciado ? IconosSVG.VOLUMEN_OFF : IconosSVG.VOLUMEN_ON, 14));
    }
}
