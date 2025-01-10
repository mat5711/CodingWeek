package controllers;

import common.PopupUtil;
import common.WordChecker;
import gameInterface.MainApp;
import javafx.application.Platform;
import javafx.beans.value.ChangeListener;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.geometry.HPos;
import javafx.geometry.Pos;
import javafx.geometry.VPos;
import javafx.scene.Node;
import javafx.scene.control.*;
import javafx.scene.control.Button;
import javafx.scene.control.Dialog;
import javafx.scene.control.Label;
import javafx.scene.control.MenuItem;
import javafx.scene.control.TextField;
import javafx.scene.image.ImageView;
import javafx.scene.layout.*;
import javafx.stage.FileChooser;
import model.*;
import views.PlayerModeGameView;
import javafx.geometry.Insets;

import java.awt.*;
import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.ObjectOutputStream;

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
    MenuItem saveMenuEntry;

    @FXML
    ImageView hourglassImageView;

    @FXML
    AnchorPane mainPane;

    @FXML
    TextField hintToSend;

    @FXML
    ComboBox<Integer> countToSend;

    @FXML
    Button sendToPlayersButton;

    /*
    @FXML
    public void initialize() {
        // si il y a un sablier, on ne peut pas sauvegarder
        saveMenuEntry.setDisable(game.getParameters().getReflexionTimeIntPlayer() != null || game.getParameters().getReflexionTimeIntSpy() != null);

        //hourglassImageView.setImage(new Image(getClass().getResource("/assets/sablier.jpg").toString()));

        // Récupération de la grille (logique du jeu)
        GameGrid grid = game.getGrid();

        // Dans la méthode initialize()
        GridPane gameGridPane = new GridPane();
        gameGridPane.setId("gameGridPane");

// Ratio hauteur/largeur souhaité pour les cartes
        final double CARD_RATIO = 0.75; // height = width * 1.5

// Listener pour le redimensionnement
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
                        try {
                            ImageView guessCard = (ImageView) card.lookup("#guessCard");
                            if (guessCard != null) {
                                guessCard.fitHeightProperty().bind(card.heightProperty());
                                guessCard.fitWidthProperty().bind(card.widthProperty());
                            }

                        } catch (ClassCastException e) {
                            // blk
                        }
                        card.setMinWidth(0);  // Permettre la réduction
                        card.setMinHeight(0); // Permettre la réduction
                    }
                }
            });
        };

     */

    @FXML
    public void initialize() {
        // si il y a un sablier, on ne peut pas sauvegarder
        saveMenuEntry.setDisable(game.getParameters().getReflexionTimeIntPlayer() != null || game.getParameters().getReflexionTimeIntSpy() != null);
        //hourglassImageView.setImage(new Image(getClass().getResource("/assets/sablier.jpg").toString()));

        GameGrid grid = game.getGrid();
        GridPane gameGridPane = new GridPane();
        gameGridPane.setId("gameGridPane");

// Ratio hauteur/largeur souhaité pour les cartes
        final double CARD_RATIO = 0.75; // par ex. height = width * 0.75

// Listener pour le redimensionnement
        ChangeListener<Number> sizeListener = (obs, oldVal, newVal) -> {
            Platform.runLater(() -> {
                double availableWidth = mainPane.getWidth()
                        - (gameGridPane.getPadding().getLeft() + gameGridPane.getPadding().getRight());
                double availableHeight = mainPane.getHeight()
                        - (gameGridPane.getPadding().getTop() + gameGridPane.getPadding().getBottom());

                availableWidth -= gameGridPane.getHgap() * (grid.getCols() - 1);
                availableHeight -= gameGridPane.getVgap() * (grid.getRows() - 1);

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
                        card.setMinWidth(0);
                        card.setMinHeight(0);


                        if (!card.getChildren().isEmpty() && card.getChildren().get(0) instanceof ImageView) {
                            ImageView imgView = (ImageView) card.getChildren().get(0);

                            // Préserver le ratio de l'image pour ne pas la déformer
                            imgView.setPreserveRatio(true);


                            imgView.fitWidthProperty().bind(card.widthProperty());

                            // Pour être sûr que l'ImageView occupe toute la place disponible
                            AnchorPane.setTopAnchor(imgView, 0.0);
                            AnchorPane.setBottomAnchor(imgView, 0.0);
                            AnchorPane.setLeftAnchor(imgView, 0.0);
                            AnchorPane.setRightAnchor(imgView, 0.0);

                        }
                    }
                }
            });
        };

        mainPane.widthProperty().addListener(sizeListener);
        mainPane.heightProperty().addListener(sizeListener);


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

        // Créer et ajouter les cartes
        if(game.isWordModeOn()){
            createWordCards(grid, gameGridPane);
        }
        else{
            createImageCards(grid, gameGridPane);
        }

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

        // Fill combo box with numbers from 1 to max grid size
        for (int i = 1; i <= grid.getRows() * grid.getCols(); i++) {
            countToSend.getItems().add(i);
        }

        game.notifyObservers();

    }

    /**
     * Crée les différentes cartes en mode de jeu mot
     */
    public void createWordCards(GameGrid grid, GridPane gameGridPane) {
        for (int i = 0; i < grid.getRows(); i++) {
            for (int j = 0; j < grid.getCols(); j++) {
                try {
                    FXMLLoader loader = new FXMLLoader(getClass().getResource("/views/wordCardStyle.fxml"));
                    AnchorPane cardRoot = loader.load();
                    WordCardController wordCardController = loader.getController();
                    wordCardController.setCardText(grid.getCell(i, j).getWord());

                    GridPane.setHalignment(cardRoot, HPos.CENTER);
                    GridPane.setValignment(cardRoot, VPos.CENTER);
                    gameGridPane.add(cardRoot, j, i);
                } catch (IOException e) {
                    e.printStackTrace();
                }
            }
        }
    }

    /**
     * Crée les différentes cartes en mode de jeu mot
     */
    public void createImageCards(GameGrid grid, GridPane gameGridPane) {
        for (int i = 0; i < grid.getRows(); i++) {
            for (int j = 0; j < grid.getCols(); j++) {
                try {
                    FXMLLoader loader = new FXMLLoader(getClass().getResource("/views/imageCardStyle.fxml"));
                    AnchorPane cardRoot = loader.load();
                    ImageCardController imageCardController = loader.getController();
                    imageCardController.setCardImage(grid.getImageCell(i, j));

                    GridPane.setHalignment(cardRoot, HPos.CENTER);
                    GridPane.setValignment(cardRoot, VPos.CENTER);
                    gameGridPane.add(cardRoot, j, i);
                } catch (IOException e) {
                    e.printStackTrace();
                }
            }
        }
    }


    @FXML
    public void onPlayerTurnClicked() {

        String hintText = hintToSend.getText();
        if(!WordChecker.isValidWord(hintText)){
            PopupUtil.basicInformation("L'indice est invalide !");
            return;
        }
        //System.out.println("countToSend.getValue() = " + countToSend.getValue());
        Integer count = countToSend.getValue();

        if (hintText.isEmpty() || count == null) {
            PopupUtil.basicInformation("Veuillez entrer un indice et un nombre de mots à deviner.");
            return;
        }

        game.setCurrentHint(hintText, count);
        game.playerTurn(true);
        PlayerModeGameView playerModeGameView = new PlayerModeGameView(mainApp, game);
        mainApp.setSceneContent(playerModeGameView.create());
        game.notifyObservers();


    }

    @FXML
    void onDisplayKeyClicked() {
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

        GameGrid grid = game.getGrid();
        for (int i = 0; i < grid.getRows(); i++) {
            for (int j = 0; j < grid.getCols(); j++) {
                CardType type = null;
                if (game.isWordModeOn()) {
                    type = grid.getCell(i, j).getCardType();
                } else {
                    type = grid.getImageCell(i, j).getCardType();
                }
                Label label = new Label();
                label.setPrefSize(50, 50);

                String cardStyle = "";

                String redCardStyle = """
                -fx-border-color: #FFB87E;
                -fx-background-color: #F97829;
                -fx-border-width: 10;
                -fx-border-radius: 5;
                -fx-background-radius: 10;
                -fx-effect: dropshadow(three-pass-box, rgba(0,0,0,0.2), 10, 0, 0, 0);
                -fx-padding: 5;
            """;

                String blueCardStyle = """
                -fx-border-color: #AAE3EA;
                -fx-background-color: #04B5CD;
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

                switch (InterfaceConfiguration.getShared().getStringColorBasedOnCardType(type)) {
                    case "blue":
                        cardStyle = blueCardStyle;
                        break;
                    case "red":
                        cardStyle = redCardStyle;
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


    public boolean getIsPrompting() {
        return isPrompting;
    }


    /**
     * Affiche les règles du jeu
     */
    @FXML
    public void onRulesMenuClicked() {
        PopupUtil.basicInformation("Règles du jeu : \n\nLe but du jeu est de trouver tous les mots de votre équipe avant l'équipe adverse.\n" +
                "Les espions doivent donner un indice et le nombre de mots à deviner, tandis que les joueurs doivent deviner les mots.\n" +
                "Attention, il y a des cartes neutres et une carte assassin. Bonne chance !");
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

    @FXML
    public void onBackToMenuClicked() {
        // stop hourglass if present, remove all observers
        Hourglass currentHourglass = game.getHourglass();
        if (currentHourglass != null) {
            currentHourglass.stop();
        }
        game.getObservators().clear();
        mainApp.setSceneContent(views.MainMenuView.create(mainApp));
    }

}
