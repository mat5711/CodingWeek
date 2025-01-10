package controllers;

import common.PopupUtil;
import gameInterface.MainApp;
import javafx.application.Platform;
import javafx.beans.value.ChangeListener;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.geometry.HPos;
import javafx.geometry.VPos;
import javafx.scene.Node;
import javafx.scene.control.MenuItem;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.*;
import javafx.stage.FileChooser;
import model.Game;
import model.GameGrid;
import model.Hourglass;
import views.MasterModeGameView;

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.ObjectOutputStream;

public class PlayerModeGameController {


    private MainApp mainApp;
    private Game game;

    /**
     * Vrai si une fenêtre de dialogue est ouverte
     */
    private boolean isPrompting;

    public PlayerModeGameController(MainApp mainApp, Game game) {
        this.mainApp = mainApp;
        this.game = game;
        isPrompting = false;
    }

    @FXML
    ImageView hourglassImageView;

    @FXML
    MenuItem saveMenuEntry;

    @FXML
    AnchorPane mainPane;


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

        if(game.isWordModeOn()){
            createWordCards(grid,gameGridPane);
        }
        else{
            createImageCards(grid,gameGridPane);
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
        game.notifyObservers();
    }

    /**
     * Crée les cartes pour le mode mot
     */
    private void createWordCards(GameGrid grid,GridPane gameGridPane) {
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

    /**
     * Crée les cartes pour le mode image
     */
    private void createImageCards(GameGrid grid,GridPane gameGridPane) {
        for (int i = 0; i < grid.getRows(); i++) {
            for (int j = 0; j < grid.getCols(); j++) {
                try {
                    FXMLLoader loader = new FXMLLoader(getClass().getResource("/views/imageCardStyle.fxml"));
                    AnchorPane cardRoot = loader.load();
                    ImageCardController imageCardController = loader.getController();
                    imageCardController.setCardImage(grid.getImageCell(i, j));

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
    public void onEndTurnClicked() {
       // System.out.println("PlayerModeGameController.onEndTurnClicked");
        Hourglass currentHourglass = game.getHourglass();
        if (currentHourglass != null) {
            currentHourglass.pause();
        }

        //PopupUtil.showAcceptDialog("Tour des espions", "Passer aux espions", "Confirmez lorsque les espions ont l'ordinateur en main.", confirmed -> {

          //  if (confirmed) {
                // entre deux la partie a pu terminer
                if (game.isGameOver() != null) {
                    return;
                }
               // System.out.println("PlayerModeGameController.onEndTurnClicked and checked");
                game.switchPlayingTeam();
                game.spyTurn(true);
                MasterModeGameView masterModeGameView = new MasterModeGameView(mainApp, game);
                mainApp.setSceneContent(masterModeGameView.create());
                game.notifyObservers();
                return;
            //} else {
          //      System.out.println("PlayerModeGameController.onEndTurnClicked and not checked -> ON NE PEUT PAS ETRE LA");
            //}
        //});
    }


    public boolean getIsPrompting() {
        return isPrompting;
    }

    /**
     * A chaque clic sur une case, un joueur a deux choix : soit la valider, et sa vraie couleur est révélée.
     * Soit ils ne sont pas sûrs et rien ne se passent
     */
    public void askVerification(int row, int col) {
//        isPrompting = true;
//        PopupUtil.showConfirmationDialog("Vérification", "Vérifier la carte", "Confirmez lorsque vous avez vérifié la carte.", confirmed -> {
//            if (confirmed) {
//                System.out.println("PlayerModeGameController.askVerification and checked");
//                Integer verified = game.onPlayerClicked(row, col);
//                if (verified == null) {
//                    // La carte est mal choisie, on passe le tour
//                    PopupUtil.showConfirmationDialog("Mauvais choix", "La carte était à l'autre équipe", "Confirmez pour passer au tour suivant.", confirmed1 -> {
//                        if (confirmed1) {
//                            onEndTurnClicked();
//                            return;
//                        }
//                    });
//                }
//            }
//        });
//        isPrompting = false;
        // on change pour enlever du popup
        Integer verified = game.onPlayerClicked(row, col);
        if (verified == null) {
            // La carte est mal choisie, on passe le tour
            PopupUtil.showAcceptDialog("Mauvais choix", "La n'était pas de la couleur de votre équipe", "Confirmez pour passer au tour suivant.", confirmed1 -> {
                    onEndTurnClicked();
                    return;

            });
        }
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
