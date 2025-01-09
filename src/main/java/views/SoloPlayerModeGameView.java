package views;


import common.SceneLoader;
import common.SubjectObserver;
import controllers.DuoPlayerModeGameController;
import gameInterface.MainApp;
import javafx.application.Platform;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.control.Label;
import javafx.scene.layout.GridPane;
import model.*;

import java.util.List;

/**
 * Vue représentant la vue du jeu lorsque c'est au joueur qui doit trouver les mots à trouver
 */
public class SoloPlayerModeGameView implements SubjectObserver {

    /**
     * Le jeu
     */
    private DuoGame game;

    /**
     * Le parent
     */
    private Parent root = null;



    private DuoPlayerModeGameController playerModeGameController;

    private MainApp mainApp;

    /**
     * Constructeur par défaut
     * @param mainApp L'application principale
     * @param game Le jeu
     */
    public SoloPlayerModeGameView(MainApp mainApp, DuoGame game) {
        this.game = game;
        this.mainApp = mainApp;
        game.removeObserverByClass(this.getClass());
        game.removeObserverByClass(MasterModeGameView.class);
        game.addObserver(this);

        playerModeGameController = new DuoPlayerModeGameController(mainApp, game);
        root = SceneLoader.loadFXML("playerModeGameView.fxml", playerModeGameController);



    }

    public void update() {


        if (root == null) {
            return;
        }

        // check fin de jeu
        DuoGame.GameOverResult gameOver = game.isGameOver();
        if (gameOver != null) {
            // finito
            game.removeObserver(this);
            game.endGame();
            //PopupUtil.basicInformation("Fin de partie\n\n" + gameOver.message());
            GameOverView gameOverView = new GameOverView(mainApp, gameOver.message());
            mainApp.setSceneContent(gameOverView.create());
            return;

        }

        GridPane gameGridPane = (GridPane) root.lookup("#gameGridPane");

        System.out.println("SoloPlayerModeGameView.update");

        // Cartes déjà jouées


        for (List<GameCard> row : game.getGrid().getGrid()) {
            for (GameCard gameCard : row) {
                if (gameCard.getIsChosen() != null) {
                    int rowNumber = gameCard.getRow();
                    int colNumber = gameCard.getCol();
                    // change the color of the border of the button


                    String color = InterfaceConfiguration.getShared().getStringColorBasedOnCardType(gameCard.getCardType());
                    String cardClass = color + "-card";


                    Node button = gameGridPane.getChildren().get(rowNumber * game.getGrid().getCols() + colNumber);

                    // Effacez toutes les classes CSS existantes et ajoutez la nouvelle classe
                    button.getStyleClass().removeAll("red-card", "blue-card"); // Retirer d'autres classes si nécessaire
                    button.getStyleClass().add(cardClass);

//                    String newColor = InterfaceConfiguration.getShared().getStringColorBasedOnCardType(gameCard.getCardType());
//                    gameGridPane.getChildren().get(rowNumber * game.getGrid().getCols() + colNumber).setStyle("-fx-border-color: "+newColor+";");

                }
            }

            // mettre à jour joueur actuel
            Label currentTurnLabel = (Label) root.lookup("#currentTurn");
            if (currentTurnLabel != null) {
                currentTurnLabel.getStyleClass().removeAll("blue-turn-label", "red-turn-label");
                Team currentTeam = game.getPlayingTeam();
                switch (currentTeam.getId()) {
                    case 1:
                        currentTurnLabel.getStyleClass().add("blue-turn-label");
                        break;
                    case 2:
                        currentTurnLabel.getStyleClass().add("red-turn-label");
                        break;
                }
                Platform.runLater(() -> {
                    currentTurnLabel.setText("Equipe " + game.getPlayingTeam().getId());
                    currentTurnLabel.setMaxWidth(Double.MAX_VALUE);
                    currentTurnLabel.setMaxHeight(Double.MAX_VALUE);

                    // fit the text size so that it is not wrapped
                    currentTurnLabel.setStyle("-fx-font-size: " + (currentTurnLabel.getWidth() / currentTurnLabel.getText().length()) + "px;");
                });
            }
        }



        // Mettre à jour l'indice et le nombre de mot à deviner
        Label hintLabel = (Label) root.lookup("#hintLabel");
        if (hintLabel != null) {
            Platform.runLater(() -> hintLabel.setText(game.getCurrentHint()));
        } else {
            System.out.println("Label hintLabel not found");
        }

        Label amountOfWords = (Label) root.lookup("#amountOfWords");
        if (amountOfWords != null) {
            Platform.runLater(() -> amountOfWords.setText(game.getCurrentHintCount() + ""));
        } else {
            System.out.println("Label amountOfWords not found");
        }



        // stats on the left :

        Label amountRemainingCards1 = (Label) root.lookup("#amountRemainingCards1");
        Label amountRemainingCards2 = (Label) root.lookup("#amountRemainingCards2");

        if (amountRemainingCards1 != null && amountRemainingCards2 != null) {

            int blueAgents = game.getGrid().getBlueAgents();
            int redAgents = game.getGrid().getRedAgents();

            int revealedBlue = game.getGrid().getRevealedCards(CardType.BLUE_AGENT).size();
            int revealedRed = game.getGrid().getRevealedCards(CardType.RED_AGENT).size();

            Platform.runLater(
                    () -> {
                        amountRemainingCards1.setText(blueAgents - revealedBlue + "");
                        amountRemainingCards2.setText(redAgents - revealedRed + "");
                    }
            );


        }
    }

    public Parent create() {
        return root;
    }
}

