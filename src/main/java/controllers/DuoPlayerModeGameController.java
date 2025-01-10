package controllers;

import common.PopupUtil;
import gameInterface.MainApp;
import javafx.application.Platform;
import javafx.beans.value.ChangeListener;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.geometry.HPos;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.geometry.VPos;
import javafx.scene.Node;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.stage.FileChooser;
import javafx.util.Pair;
import model.*;
import views.PlayerModeGameView;

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.ObjectOutputStream;
import java.util.List;
import java.util.Optional;

public class DuoPlayerModeGameController {


    private MainApp mainApp;
    private DuoGame game;



    public DuoPlayerModeGameController(MainApp mainApp, DuoGame game) {
        this.mainApp = mainApp;
        this.game = game;
    }

    @FXML
    MenuItem saveMenuEntry;


    @FXML
    TextField hintToSend;

    @FXML
    ComboBox<Integer> countToSend;

    @FXML
    AnchorPane mainPane;

    @FXML
    Label amountRemainingCards1;

    @FXML
    Label amountRemainingCards2;

    @FXML
    Label remainingTurns;

    @FXML
    Label currentTurn;

    @FXML
    public void initialize() {
        // en duo pas de sauvegarde
        saveMenuEntry.setDisable(true);

        DuoGameGrid grid = game.getGrid();
        GridPane gameGridPane = new GridPane();
        gameGridPane.setId("gameGridPane");

        final double CARD_RATIO = 0.75; // height = width * 1.5

        ChangeListener<Number> sizeListener = (obs, oldVal, newVal) -> {
            Platform.runLater(() -> {
                double availableWidth = mainPane.getWidth() - (gameGridPane.getPadding().getLeft() + gameGridPane.getPadding().getRight());
                double availableHeight = mainPane.getHeight() - (gameGridPane.getPadding().getTop() + gameGridPane.getPadding().getBottom());

                // Soustraire l'espace pour les gaps
                availableWidth -= gameGridPane.getHgap() * (grid.getCols() - 1);
                availableHeight -= gameGridPane.getVgap() * (grid.getRows() - 1);

                // Calculer la taille optimale des cartes
                double cardWidth = Math.min(
                        availableWidth / grid.getCols(),
                        availableHeight / (grid.getRows() * CARD_RATIO)
                );
                double cardHeight = cardWidth * CARD_RATIO;

                // Mettre à jour la taille de toutes les cartes
                for (Node node : gameGridPane.getChildren()) {
                    if (node instanceof AnchorPane) {
                        AnchorPane card = (AnchorPane) node;
                        card.setPrefWidth(cardWidth);
                        card.setPrefHeight(cardHeight);
                        card.setMaxWidth(cardWidth);
                        card.setMaxHeight(cardHeight);
                        card.setMinWidth(0);  // Permettre la réduction
                        card.setMinHeight(0); // Permettre la réduction
                    }
                }
            });
        };

// Configurer le GridPane
        for (int i = 0; i < grid.getCols(); i++) {
            ColumnConstraints cc = new ColumnConstraints();
            cc.setHalignment(HPos.CENTER);
            cc.setFillWidth(true);
            gameGridPane.getColumnConstraints().add(cc);
        }

        for (int i = 0; i < grid.getRows(); i++) {
            RowConstraints rc = new RowConstraints();
            rc.setValignment(VPos.CENTER);
            rc.setFillHeight(true);
            gameGridPane.getRowConstraints().add(rc);
        }

        createWordCards(grid,gameGridPane);


// Ajouter les listeners de redimensionnement
        mainPane.widthProperty().addListener(sizeListener);
        mainPane.heightProperty().addListener(sizeListener);

// Ajouter le GridPane au mainPane
        AnchorPane.setTopAnchor(gameGridPane, 0.0);
        AnchorPane.setBottomAnchor(gameGridPane, 0.0);
        AnchorPane.setLeftAnchor(gameGridPane, 0.0);
        AnchorPane.setRightAnchor(gameGridPane, 0.0);
        mainPane.getChildren().add(gameGridPane);

// Déclencher le calcul initial des tailles
        Platform.runLater(() -> sizeListener.changed(null, null, mainPane.getWidth()));

        for (int i = 1; i <= grid.getRows() * grid.getCols(); i++) {
            countToSend.getItems().add(i);
        }

        game.notifyObservers();
    }

    /**
     * Crée les cartes pour le mode mot
     */
    private void createWordCards(DuoGameGrid grid,GridPane gameGridPane) {
        for (int i = 0; i < grid.getRows(); i++) {
            for (int j = 0; j < grid.getCols(); j++) {
                try {
                    FXMLLoader loader = new FXMLLoader(getClass().getResource("/views/wordCardStyle.fxml"));
                    AnchorPane cardRoot = loader.load();
                    WordCardController wordCardController = loader.getController();
                    wordCardController.setCardText(grid.getCell(i, j).getWord());

                    GridPane.setHalignment(cardRoot, HPos.CENTER);
                    GridPane.setValignment(cardRoot, VPos.CENTER);

                    final int row = i;
                    final int col = j;

                    // on click on card
                    cardRoot.setOnMouseClicked(event -> {
                        askVerification(row, col);

                    });

                    gameGridPane.add(cardRoot, j, i);
                } catch (IOException e) {
                    e.printStackTrace();
                }
            }
        }
    }


    @FXML
    public void onHintSend() {
        String hintText = hintToSend.getText();
        //System.out.println("countToSend.getValue() = " + countToSend.getValue());
        Integer count = countToSend.getValue();

        if (hintText.isEmpty() || count == null) {
            PopupUtil.basicInformation("Veuillez entrer un indice et un nombre de mots à deviner.");
            return;
        }

        game.sendCurrentHint(hintText, count);
        game.notifyObservers();

    }



    /**
     * A chaque clic sur une case, un joueur a deux choix : si la carte est un assassin,  le update fera l'affaire
     * si la carte est neutre, fin de tour mais il faut forcément envoyer un indice, le demander
     */
    public void askVerification(int row, int col) {

        if (game.isFirstTurn()) {
            PopupUtil.basicInformation("Vous devez d'abord envoyer un indice pour commencer à jouer.");
            return;
        }

        Integer verified = game.onPlayerClicked(row, col);
        game.notifyObservers();

        if (verified != null && verified == 0) {
            // La carte est mal choisie, et elle est neutre pour la personne qui l'avait sélectionnée
//            PopupUtil.showAcceptDialog("Mauvais choix", "La carte était neutre, le tour est consommé !", "La personne qui joue change.", confirmed1 -> {
//                   // prompt for hint
//                    game.notifyObservers();
//
//            });
            // prompt for an hint and a number of words
            Optional<Pair<String, Integer>> hintAndCount;
            while (true) {
            hintAndCount = PopupUtil.hintAndCountPopup(game);
            if (hintAndCount.isPresent()) {
                    Pair<String, Integer> hintAndCountPair = hintAndCount.get();
                    game.sendCurrentHint(hintAndCountPair.getKey(), hintAndCountPair.getValue());
                    game.notifyObservers();
                    return;
                }
            }
        }
    }

    /**
     * Affiche les règles du jeu
     */
    @FXML
    public void onRulesMenuClicked() {
        PopupUtil.basicInformation("Règles du jeu en mode DUO : \n\nL'objectif est de faire deviner vos cartes vertes à l'autre joueur. \n\n" +
                "Pour cela, vous devez donner un indice qui peut être en rapport avec plusieurs mots, et le nombre de mots à deviner. \n\n" +
                "Attention, si vous tombez sur une carte noire, vous avez perdu la partie. \n\n" +
                "Si vous tombez sur une carte neutre, votre tour est terminé. \n\n" +
                "Bonne chance !");
    }

    /**
     * Permet de sauvegarder la partie dans un fichier
     */
    @FXML
    public void saveGameClicked() {
        FileChooser fileChooser = new FileChooser();
        fileChooser.setTitle("Save Game");
        fileChooser.getExtensionFilters().add(new FileChooser.ExtensionFilter("Game Files", "*.game"));
        File file = fileChooser.showSaveDialog(mainApp.getPrimaryStage());
        if (file != null) {
            try (ObjectOutputStream out = new ObjectOutputStream(new FileOutputStream(file))) {
                out.writeObject(game);
                PopupUtil.basicInformation("Game saved successfully.");
            } catch (IOException e) {
                e.printStackTrace();
                PopupUtil.basicInformation("Failed to save the game.");
            }
        }
    }

    public void onDisplayKeyClicked() {
        /*List<List<CardType>> key = game.getActiveKey();
        Dialog<Void> dialog = new Dialog<>();
        dialog.setTitle("Clé du jeu");
        dialog.setHeaderText("Affichage de la clé du jeu");

        ButtonType closeButtonType = new ButtonType("Fermer", ButtonBar.ButtonData.CANCEL_CLOSE);
        dialog.getDialogPane().getButtonTypes().addAll(closeButtonType);

        GridPane gridPane = new GridPane();
        gridPane.setHgap(10);
        gridPane.setVgap(10);
        gridPane.setPadding(new Insets(20, 150, 10, 10));

        DuoGameGrid grid = game.getGrid();
        for (int i = 0; i < grid.getRows(); i++) {
            for (int j = 0; j < grid.getCols(); j++) {
                Label label = new Label();
                label.setPrefSize(50, 50);
                label.setStyle("-fx-background-color: " + InterfaceConfiguration.getShared().getStringColorBasedOnCardType(key.get(i).get(j)) + "; -fx-border-color: black;");
                gridPane.add(label, j, i);
            }
        }

        dialog.getDialogPane().setContent(gridPane);
        dialog.showAndWait();*/

        Dialog<Void> dialog = new Dialog<>();
        dialog.setTitle("Clé du jeu");

        dialog.setHeaderText(null);

        // Créer un Label personnalisé pour le header
        Label headerLabel = new Label("Affichage de la clé du jeu");
        headerLabel.setStyle("""
        -fx-font-family: "Codename Coder Free 4F";
        -fx-font-size: 16px;
        -fx-text-fill: #2C3E50;
        -fx-font-weight: bold;
        -fx-padding: 10;
        -fx-background-color: #ECF0F1;
        -fx-border-color: #BDC3C7;
        -fx-border-width: 0 0 1 0; /* Ligne inférieure */
    """);

        // Créer la grille
        GridPane gridPane = new GridPane();
        gridPane.setHgap(10);
        gridPane.setVgap(10);
        gridPane.setPadding(new Insets(20, 20, 20, 20)); // Ajouter des marges autour de la grille
        gridPane.setAlignment(Pos.CENTER); // Centrer la grille

        List<List<CardType>> key = game.getActiveKey();
        DuoGameGrid grid = game.getGrid();
        for (int i = 0; i < grid.getRows(); i++) {
            for (int j = 0; j < grid.getCols(); j++) {
                Label label = new Label();
                label.setPrefSize(50, 50);

                String cardStyle = "";



                String greenCardStyle = """
                -fx-border-color: #d2ff7e;
                -fx-background-color: #9bf929;
                -fx-border-width: 10;
                -fx-border-radius: 5;
                -fx-background-radius: 10;
                -fx-effect: dropshadow(three-pass-box, rgba(0,0,0,0.2), 10, 0, 0, 0);
                -fx-padding: 5;
            """;

                String whiteCardStyle = """
                -fx-border-color: #F7E0C4;
                -fx-background-color: #F4D8B5;
                -fx-border-width: 10;
                -fx-border-radius: 5;
                -fx-background-radius: 10;
                -fx-effect: dropshadow(three-pass-box, rgba(0,0,0,0.2), 10, 0, 0, 0);
                -fx-padding: 5;
            """;

                String blackCardStyle = """
                -fx-border-color: #949494;
                -fx-background-color: #5D5D5D;
                -fx-border-width: 10;
                -fx-border-radius: 5;
                -fx-background-radius: 10;
                -fx-effect: dropshadow(three-pass-box, rgba(0,0,0,0.2), 10, 0, 0, 0);
                -fx-padding: 5;
            """;

                switch (InterfaceConfiguration.getShared().getStringColorBasedOnCardType(key.get(i).get(j))) {
                    case "green":
                        cardStyle = greenCardStyle;
                        break;

                    case "white":
                        cardStyle = whiteCardStyle;
                        break;
                    case "black":
                        cardStyle = blackCardStyle;
                }

                label.setStyle(cardStyle);
                gridPane.add(label, j, i);
            }
        }

        // Ajouter un conteneur principal
        VBox contentBox = new VBox(10);
        contentBox.setPadding(new Insets(20)); // Marges autour du contenu
        contentBox.setAlignment(Pos.CENTER); // Centrer tout le contenu
        contentBox.getChildren().addAll(headerLabel, gridPane);

        dialog.getDialogPane().setContent(contentBox);

        ButtonType closeButtonType = new ButtonType("Fermer", ButtonBar.ButtonData.CANCEL_CLOSE);
        dialog.getDialogPane().getButtonTypes().addAll(closeButtonType);

        String defaultStyle = """
        -fx-font-family: "Codename Coder Free 4F";
        -fx-text-fill: black;
        -fx-border: 2px;
        -fx-cursor: pointer;
        -fx-border-radius: 8px;
        -fx-background-color: rgba(0, 0, 0, 0.1);
    """;
        String hoverStyle = """
        -fx-font-family: "Codename Coder Free 4F";
        -fx-text-fill: black;
        -fx-border: 2px;
        -fx-cursor: hand;
        -fx-border-radius: 8px;
        -fx-background-color: rgba(0, 0, 0, 0.2);
    """;

        dialog.getDialogPane().lookupButton(closeButtonType).setStyle(defaultStyle);
        dialog.getDialogPane().lookupButton(closeButtonType).setOnMouseEntered(event ->
                dialog.getDialogPane().lookupButton(closeButtonType).setStyle(hoverStyle)
        );
        dialog.getDialogPane().lookupButton(closeButtonType).setOnMouseExited(event ->
                dialog.getDialogPane().lookupButton(closeButtonType).setStyle(defaultStyle)
        );

        dialog.showAndWait();

    }

    @FXML
    public void onBackToMenuClicked() {
        game.getObservators().clear();
        mainApp.setSceneContent(views.MainMenuView.create(mainApp));
    }

}
