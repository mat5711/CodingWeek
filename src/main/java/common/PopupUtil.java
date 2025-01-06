package common;

import javafx.scene.control.*;
import javafx.scene.layout.GridPane;
import javafx.util.Pair;
import javafx.geometry.Insets;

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
        return showConfirmationDialog("Confirmation", "Are you sure?", "Do you want to continue? Unsaved data will be lost.");
    }


    /**
     * Utilisée lors du tour des espions pour entrer un indice et le nombre de mots à deviner
     * @param playingTeam Le numéro de l'équipe à qui c'est le tour
     * @return Une paire contenant l'indice et le nombre de mots à deviner
     */
    public static Optional<Pair<String, Integer>> hintAndCountPopup(int playingTeam) {
        Dialog<Pair<String, Integer>> dialog = new Dialog<>();
        dialog.setTitle("Tour des joueurs de l'équipe " + playingTeam);
        dialog.setHeaderText("Entrez un indice et le nombre de mots à deviner");

        ButtonType confirmButtonType = new ButtonType("Confirmer", ButtonBar.ButtonData.OK_DONE);
        dialog.getDialogPane().getButtonTypes().addAll(confirmButtonType, ButtonType.CANCEL);

        GridPane grid = new GridPane();
        grid.setHgap(10);
        grid.setVgap(10);
        grid.setPadding(new Insets(20, 150, 10, 10));

        TextField hint = new TextField();
        hint.setPromptText("Indice");
        TextField wordCount = new TextField();
        wordCount.setPromptText("Nombre de mots");

        grid.add(new Label("Indice:"), 0, 0);
        grid.add(hint, 1, 0);
        grid.add(new Label("Nombre de mots:"), 0, 1);
        grid.add(wordCount, 1, 1);

        dialog.getDialogPane().setContent(grid);

        dialog.setResultConverter(dialogButton -> {
            if (dialogButton == confirmButtonType) {
                try {
                    int count = Integer.parseInt(wordCount.getText());
                    return new Pair<>(hint.getText(), count);
                } catch (NumberFormatException e) {
                    return null;
                }
            }
            return null;
        });

        return dialog.showAndWait();
    }
}