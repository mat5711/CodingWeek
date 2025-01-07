package controllers;

import common.PopupUtil;
import gameInterface.MainApp;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.control.*;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.AnchorPane;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.Region;
import javafx.util.Pair;
import model.*;
import views.PlayerModeGameView;
import javafx.geometry.Insets;

import java.io.IOException;
import java.util.Optional;

public class MasterModeGameController {


    private MainApp mainApp;
    private Game game;

    /**
     * Vrai si une fenêtre de dialogue est ouverte
     */
    private boolean isPrompting;

    public MasterModeGameController(MainApp mainApp, Game game) {
        this.mainApp = mainApp;
        this.game = game;
        isPrompting = false;
    }

    @FXML
    ImageView hourglassImageView;

    @FXML
    AnchorPane mainPane;

    @FXML
    public void initialize() {
        hourglassImageView.setImage(new Image(getClass().getResource("/assets/sablier.jpg").toString()));

        // Récupération de la grille (logique du jeu)
        GameGrid grid = game.getGrid();

        // Création du GridPane
        GridPane gameGridPane = new GridPane();
        gameGridPane.setPrefSize(Region.USE_COMPUTED_SIZE, Region.USE_COMPUTED_SIZE);
        gameGridPane.setHgap(10);
        gameGridPane.setVgap(10);
        gameGridPane.setPadding(new Insets(20, 150, 10, 10));
        gameGridPane.setId("gameGridPane");

        // On ajoute ce GridPane dans votre conteneur principal (mainPane)
        mainPane.getChildren().add(gameGridPane);

        // Pour chaque cellule de la grille...
        for (int i = 0; i < grid.getRows(); i++) {
            for (int j = 0; j < grid.getCols(); j++) {

                try {
                    // 1. Charger le FXML de la carte
                    FXMLLoader loader = new FXMLLoader(getClass().getResource("/views/cardStyle.fxml"));
                    AnchorPane cardRoot = loader.load();  // cardRoot est le AnchorPane racine du Card.fxml

                    // 2. Récupérer le contrôleur associé
                    CardController cardController = loader.getController();

                    // 3. Définir le texte du label en fonction du mot de la grille
                    cardController.setCardText(grid.getCell(i, j).getWord());

                    // 4. Ajouter la carte (cardRoot) au GridPane
                    gameGridPane.add(cardRoot, j, i);

                } catch (IOException e) {
                    e.printStackTrace();
                }
            }
        }
        game.notifyObservers();

    }


    @FXML
    public void onPlayerTurnClicked() {

        isPrompting = true;
        Hourglass currentHourglasss = game.getHourglass();
        if (currentHourglasss != null) {
            currentHourglasss.pause();
        }
        Optional<Pair<String, Integer>> result = PopupUtil.hintAndCountPopup(game.getPlayingTeam());
        boolean present = false;
        result.ifPresentOrElse(hintAndCount -> {
            String hintText = hintAndCount.getKey();
            int count = hintAndCount.getValue();
            System.out.println("Indice: " + hintText + ", Nombre de mots: " + count);
            game.setCurrentHint(hintText, count);
            PlayerModeGameView playerModeGameView = new PlayerModeGameView(mainApp, game);
            game.playerTurn();
            mainApp.setSceneContent(playerModeGameView.create());
            game.notifyObservers();
        },
                () -> {
                    isPrompting = false;
                    if (currentHourglasss != null) {
                        currentHourglasss.resume();
                    }
                });


    }

    @FXML
    void onDisplayKeyClicked() {
        Dialog<Void> dialog = new Dialog<>();
        dialog.setTitle("Clé du jeu");
        dialog.setHeaderText("Affichage de la clé du jeu");

        ButtonType closeButtonType = new ButtonType("Fermer", ButtonBar.ButtonData.CANCEL_CLOSE);
        dialog.getDialogPane().getButtonTypes().addAll(closeButtonType);

        GridPane gridPane = new GridPane();
        gridPane.setHgap(10);
        gridPane.setVgap(10);
        gridPane.setPadding(new Insets(20, 150, 10, 10));

        GameGrid grid = game.getGrid();
        for (int i = 0; i < grid.getRows(); i++) {
            for (int j = 0; j < grid.getCols(); j++) {
                GameCard card = grid.getCell(i, j);
                Label label = new Label();
                label.setPrefSize(50, 50);
                label.setStyle("-fx-background-color: " + InterfaceConfiguration.getShared().getStringColorBasedOnCardType(card.getCardType()) + "; -fx-border-color: black;");
                gridPane.add(label, j, i);
            }
        }

        dialog.getDialogPane().setContent(gridPane);
        dialog.showAndWait();
    }

    public boolean getIsPrompting() {
        return isPrompting;
    }


}
