package common;

import javafx.application.Platform;
import javafx.scene.control.*;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.GridPane;
import javafx.util.Pair;
import javafx.geometry.Insets;
import model.Team;

import java.util.Optional;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ExecutionException;
import java.util.function.Consumer;

public class PopupUtil {

    private static final String CSS_PATH = "/styles/Styles.css";

    // Appliquez le CSS aux alertes
    private static void applyCSS(Alert alert) {
        alert.getDialogPane().getStylesheets().add(PopupUtil.class.getResource(CSS_PATH).toExternalForm());
    }

    private static void setCustomImage(Alert alert) {
        Image image = new Image(PopupUtil.class.getResourceAsStream("/image/codeNameHead.png"));
        ImageView imageView = new ImageView(image);
        imageView.setFitWidth(40);
        imageView.setFitHeight(40);
        alert.setGraphic(imageView);
    }

    public static void showConfirmationDialog(String title, String header, String content, Consumer<Boolean> callback) {
        Platform.runLater(() -> {
            Alert alert = new Alert(Alert.AlertType.CONFIRMATION);
            alert.setTitle(title);
            alert.setHeaderText(header);
            alert.setContentText(content);
            applyCSS(alert);
            alert.setGraphic(null);
            setCustomImage(alert); // Ajouter une image personnalisée


            Optional<ButtonType> result = alert.showAndWait();
            boolean confirmed = result.isPresent() && result.get() == ButtonType.OK;
            callback.accept(confirmed);
        });
    }

    /**
     * N'a seulement un bouton "OK"
     * @param title
     * @param header
     * @param content
     * @param callback
     */
    public static void showAcceptDialog(String title, String header, String content, Consumer<Boolean> callback) {

        Platform.runLater(() -> {
            Alert alert = new Alert(Alert.AlertType.INFORMATION);
            alert.setTitle(title);
            alert.setHeaderText(header);
            alert.setContentText(content);
            applyCSS(alert);
            alert.setGraphic(null);
            setCustomImage(alert); // Ajouter une image personnalisée


            Optional<ButtonType> result = alert.showAndWait();
            boolean confirmed = result.isPresent() && result.get() == ButtonType.OK;
            callback.accept(confirmed);
        });
    }

    public static Optional<Pair<String, Integer>> hintAndCountPopup(Team playingTeam) {
        Dialog<Pair<String, Integer>> dialog = new Dialog<>();
        dialog.setTitle("Tour des joueurs de l'équipe " + playingTeam.getId());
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

        // Appliquer le CSS
        dialog.getDialogPane().getStylesheets().add(PopupUtil.class.getResource(CSS_PATH).toExternalForm());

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

    public static void informTimeElapsed(String message) {
        Platform.runLater(() -> {
            Alert alert = new Alert(Alert.AlertType.INFORMATION);
            alert.setTitle("Temps écoulé");
            alert.setHeaderText(null);
            alert.setContentText(message);
            applyCSS(alert); // Appliquez le CSS
            alert.showAndWait();
        });
    }

    public static void basicInformation(String message) {
        Platform.runLater(() -> {
            Alert alert = new Alert(Alert.AlertType.INFORMATION);
            alert.setTitle("Information");
            alert.setHeaderText(null);
            alert.setContentText(message);
            applyCSS(alert); // Appliquez le CSS
            alert.showAndWait();
        });
    }
}
