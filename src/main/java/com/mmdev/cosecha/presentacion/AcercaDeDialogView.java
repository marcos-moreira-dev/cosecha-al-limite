package com.mmdev.cosecha.presentacion;

import com.mmdev.cosecha.infraestructura.CargadorRecursosFX;
import com.mmdev.cosecha.presentacion.ui.DialogoEstilizado;
import com.mmdev.cosecha.presentacion.ui.IconosSVG;
import javafx.geometry.Pos;
import javafx.scene.control.ButtonBar;
import javafx.scene.control.ButtonType;
import javafx.scene.control.Dialog;
import javafx.scene.control.Label;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.scene.shape.Rectangle;
import javafx.stage.Window;

import java.util.Optional;

/**
 * Sección «Acerca de»: presenta al autor y el propósito del juego con el mismo
 * cuidado visual del resto de la aplicación, sin exponer detalles de implementación.
 */
public final class AcercaDeDialogView {
    public static final String VERSION = "1.1.0";
    private static final String RUTA_FOTO_AUTOR = "/assets/images/marcos-moreira.jpg";

    private AcercaDeDialogView() {
    }

    public static void mostrar(Window owner, CargadorRecursosFX recursos) {
        crearDialogo(owner, recursos).showAndWait();
    }

    static Dialog<Void> crearDialogo(Window owner, CargadorRecursosFX recursos) {
        Dialog<Void> dialog = new Dialog<>();
        dialog.setTitle("Acerca de — Cosecha al Límite");
        ButtonType cerrar = new ButtonType("Cerrar", ButtonBar.ButtonData.OK_DONE);
        dialog.getDialogPane().getButtonTypes().add(cerrar);

        DialogoEstilizado.aplicarTema(
                dialog,
                owner,
                recursos,
                IconosSVG.INFO,
                "Cosecha al Límite",
                "Versión " + VERSION + " · Un juego de Marcos Moreira"
        );

        HBox contenido = new HBox(20, tarjetaAutor(recursos), columnaProyecto());
        contenido.getStyleClass().add("acerca-contenido");
        contenido.setAlignment(Pos.TOP_LEFT);

        dialog.getDialogPane().setContent(contenido);
        dialog.getDialogPane().setPrefWidth(860);
        DialogoEstilizado.estilizarBotones(dialog.getDialogPane());
        return dialog;
    }

    private static VBox tarjetaAutor(CargadorRecursosFX recursos) {
        VBox tarjeta = new VBox(6);
        tarjeta.getStyleClass().add("acerca-autor");
        tarjeta.setMinWidth(244);
        tarjeta.setPrefWidth(244);
        tarjeta.setMaxWidth(244);
        tarjeta.setAlignment(Pos.TOP_LEFT);

        Label sobreMi = sobrelinea("SOBRE MÍ");
        StackPane marcoFoto = crearMarcoFoto(recursos);

        Label nombre = new Label("Marcos Moreira");
        nombre.getStyleClass().add("acerca-nombre");

        Label rol = new Label("Desarrollador de software");
        rol.getStyleClass().add("acerca-rol");

        Label biografia = new Label(
                "Soy Marcos Alejandro Moreira Merino. Trabajo con Java, Python, TypeScript "
                        + "y desarrollo web. Disfruto convertir ideas en productos claros y bien "
                        + "cuidados; Cosecha al Límite es mi proyecto personal.");
        biografia.setWrapText(true);
        biografia.getStyleClass().add("acerca-biografia");

        Label lugar = new Label("Guayaquil, Ecuador\n@marcos-moreira-dev");
        lugar.getStyleClass().add("acerca-dato-personal");

        tarjeta.getChildren().addAll(sobreMi, marcoFoto, nombre, rol, biografia, lugar);
        return tarjeta;
    }

    private static StackPane crearMarcoFoto(CargadorRecursosFX recursos) {
        StackPane marco = new StackPane();
        marco.getStyleClass().add("acerca-marco-foto");
        marco.setMaxSize(Region.USE_PREF_SIZE, Region.USE_PREF_SIZE);

        Optional<Image> foto = recursos.imagenEscalado(RUTA_FOTO_AUTOR, 480, 500);
        if (foto.isPresent()) {
            ImageView vista = new ImageView(foto.get());
            vista.setFitWidth(148);
            vista.setFitHeight(155);
            vista.setPreserveRatio(true);
            vista.setSmooth(true);
            Rectangle recorte = new Rectangle(148, 155);
            recorte.setArcWidth(26);
            recorte.setArcHeight(26);
            vista.setClip(recorte);
            marco.getChildren().add(vista);
        } else {
            Label iniciales = new Label("MM");
            iniciales.getStyleClass().add("acerca-iniciales");
            marco.getChildren().add(iniciales);
        }

        return marco;
    }

    private static VBox columnaProyecto() {
        VBox columna = new VBox(10);
        columna.getStyleClass().add("acerca-proyecto");
        columna.setMaxWidth(Double.MAX_VALUE);
        HBox.setHgrow(columna, Priority.ALWAYS);

        Label sobreProyecto = sobrelinea("SOBRE EL PROYECTO");

        Label titulo = new Label("Un juego pequeño, hecho con cuidado");
        titulo.getStyleClass().add("acerca-titulo");
        titulo.setWrapText(true);

        Label descripcion = new Label(
                "Cosecha al Límite es un juego de reflejos para Windows. Recoge las manzanas "
                        + "verdes para sumar 2 puntos o espera a que maduren para ganar 10. "
                        + "La lluvia puede adelantar su caída, así que cada decisión cuenta.");
        descripcion.setWrapText(true);
        descripcion.getStyleClass().add("acerca-texto");

        HBox datos = new HBox(
                9,
                crearDato("500", "puntos para ganar"),
                crearDato("120 s", "de partida"),
                crearDato("5", "caídas")
        );
        datos.setAlignment(Pos.CENTER_LEFT);

        Label proposito = new Label(
                "También es un proyecto educativo personal: una forma de mostrar que una idea "
                        + "sencilla puede convertirse en una experiencia completa cuando las reglas, "
                        + "el diseño y cada detalle se cuidan.");
        proposito.setWrapText(true);
        proposito.getStyleClass().add("acerca-proposito");

        Label pie = new Label(
                "Proyecto personal  ·  GitHub: marcos-moreira-dev/cosecha-al-limite");
        pie.getStyleClass().add("acerca-pie");
        pie.setWrapText(true);

        columna.getChildren().addAll(sobreProyecto, titulo, descripcion, datos, proposito, pie);
        return columna;
    }

    private static VBox crearDato(String valor, String etiqueta) {
        Label lblValor = new Label(valor);
        lblValor.getStyleClass().add("acerca-dato-valor");
        Label lblEtiqueta = new Label(etiqueta);
        lblEtiqueta.getStyleClass().add("acerca-dato-etiqueta");

        VBox dato = new VBox(0, lblValor, lblEtiqueta);
        dato.getStyleClass().add("acerca-dato");
        dato.setAlignment(Pos.CENTER);
        dato.setMaxWidth(Double.MAX_VALUE);
        HBox.setHgrow(dato, Priority.ALWAYS);
        return dato;
    }

    private static Label sobrelinea(String texto) {
        Label etiqueta = new Label(texto);
        etiqueta.getStyleClass().add("acerca-sobrelinea");
        return etiqueta;
    }
}
