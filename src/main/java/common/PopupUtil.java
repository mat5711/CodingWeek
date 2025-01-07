package common;

import javafx.scene.control.Alert;
import javafx.scene.control.ButtonType;
import java.util.Optional;

public class PopupUtil {

    public static boolean showConfirmationDialog(String title, String header, String content) {
        Alert alert = new Alert(Alert.AlertType.CONFIRMATION);
        alert.setTitle(title);
        alert.setHeaderText(header);
        alert.setContentText(content);

        Optional<ButtonType> result = alert.showAndWait();
        return result.isPresent() && result.get() == ButtonType.OK;
    }

    public static  boolean sureToContinue() {
        return showConfirmationDialog("Confirmation", "Êtes-vous sûr ?", "Voulez-vous continuer ? Les données non sauvegardées seront perdues.");
    }
}