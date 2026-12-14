package cl.motorsur.util;

import javafx.scene.control.Alert;
import javafx.scene.control.ButtonType;
import javafx.stage.Window;

public final class Dialogos {
    private Dialogos() {}

    /** Asigna el dueño solo si la ventana ya tiene escena; si no, JavaFX lanza NullPointerException. */
    private static void asignarDueno(Alert a, Window owner) {
        if (owner != null && owner.getScene() != null) a.initOwner(owner);
    }

    public static void aviso(Window owner, String mensaje) {
        Alert a = new Alert(Alert.AlertType.WARNING, mensaje);
        asignarDueno(a, owner);
        a.setHeaderText(null);
        a.showAndWait();
    }

    public static void error(Window owner, String mensaje, Exception e) {
        Alert a = new Alert(Alert.AlertType.ERROR, mensaje + ": " + e.getMessage());
        asignarDueno(a, owner);
        a.setHeaderText(null);
        a.showAndWait();
    }

    public static boolean confirmar(Window owner, String mensaje) {
        Alert a = new Alert(Alert.AlertType.CONFIRMATION, mensaje, ButtonType.YES, ButtonType.NO);
        asignarDueno(a, owner);
        a.setHeaderText(null);
        return a.showAndWait().filter(b -> b == ButtonType.YES).isPresent();
    }
}
