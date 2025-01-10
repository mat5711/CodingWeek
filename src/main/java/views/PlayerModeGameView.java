package views;


import common.PopupUtil;
import common.SceneLoader;
import common.SubjectObserver;
import controllers.PlayerModeGameController;
import gameInterface.MainApp;
import javafx.application.Platform;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.control.ListCell;
import javafx.scene.control.ListView;
import javafx.scene.layout.GridPane;
import model.*;
import javafx.scene.control.Label;

import java.util.List;
import java.util.TimerTask;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;

/**
 * Vue représentant la vue du jeu lorsque c'est au joueur qui doit trouver les mots à trouver
 */
public class PlayerModeGameView implements SubjectObserver {

    /**
     * Le jeu
     */
    private Game game;

    /**
     * Le parent
     */
    private Parent root = null;



    private PlayerModeGameController playerModeGameController;

    private MainApp mainApp;

    /**
     * Constructeur par défaut
     * @param mainApp L'application principale
     * @param game Le jeu
     */
    public PlayerModeGameView(MainApp mainApp, Game game) {
        this.game = game;
        this.mainApp = mainApp;
        game.removeObserverByClass(this.getClass());
        game.removeObserverByClass(MasterModeGameView.class);
        game.addObserver(this);

        playerModeGameController = new PlayerModeGameController(mainApp, game);
        root = SceneLoader.loadFXML("playerModeGameView.fxml", playerModeGameController);

        // Run every 0.5sec update() for the hourglass
        if (game.getParameters().getHourglassPlayer() != null) {
            TimerTask updateTimeRemainingLabel = new TimerTask() {
                @Override
                public void run() {
                    Platform.runLater(() -> {
                        Label timeRemainingLabel = (Label) root.lookup("#timeRemaining");
                        if (timeRemainingLabel != null) {
                            Hourglass hourglass = game.getHourglass();
                            if (hourglass != null) {
                                //System.out.println("updated label time remaining : label = " + timeRemainingLabel + " hourglass = " + hourglass);
                                int timeRemaining = hourglass.getRemainingTime();
                                timeRemainingLabel.setText(timeRemaining + " sec");
                            }
                        }
                    });
                }
            };
            game.getParameters().getHourglassPlayer().setTickingTask(updateTimeRemainingLabel, 500);
        }

        // l'historique des indices
        ListView<String> hintHistory = (ListView<String>) root.lookup("#hintHistory");
        if (hintHistory != null) {

            // 1) Définir la cell factory pour l'alternance de couleur
            hintHistory.setCellFactory(param -> new ListCell<String>() {
                @Override
                protected void updateItem(String item, boolean empty) {
                    super.updateItem(item, empty);
                    if (empty || item == null) {
                        setText(null);
                        setStyle("");
                    } else {
                        setText(item);

                        // Exemple : deux nuances dans les tons beiges
                        int index = getIndex();
                        if (index % 2 == 0) {
                            // Ligne paire
                            setStyle("-fx-background-color: #F7E0C4; -fx-text-fill: #000000;");
                        } else {
                            // Ligne impaire
                            setStyle("-fx-background-color: #F4D8B5; -fx-text-fill: #595958;");
                        }
                    }
                }
            });

            // 2) Ajouter (ou rafraîchir) les items
            Platform.runLater(() -> {
                hintHistory.getItems().clear();
                hintHistory.getItems().addAll(game.getHintHistory());
            });
        }



    }

    public void update() {
        if (game.isSpyTurn()) {
            game.removeObserver(this);

            return;
        }



        if (root == null) {
            return;
        }

        // check fin de jeu
        Game.GameOverResult gameOver = game.isGameOver();
        if (gameOver != null) {
            // finito
            game.removeObserver(this);
            game.endGame();
            //PopupUtil.basicInformation("Fin de partie\n\n" + gameOver.message());
            if (gameOver.isVictory()) {
                GameWonView gameWonView = new GameWonView(mainApp, gameOver.message());
                mainApp.setSceneContent(gameWonView.create());
            } else {
                GameOverView gameOverView = new GameOverView(mainApp, gameOver.message());
                mainApp.setSceneContent(gameOverView.create());
            }
            return;

        }

        GridPane gameGridPane = (GridPane) root.lookup("#gameGridPane");

        //System.out.println("PlayerModeGameView.update");

        // Cartes déjà jouées





        // mettre à jour les cartes déjà jouées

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
        }

            for (List<GameImageCard> rowImage : game.getGrid().getImagesGrid()) {
                for (GameImageCard gameCard : rowImage) {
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
            }
            // mettre à jour joueur actuel
                //System.out.println("tentative update");
            Label currentTurnLabel = (Label) root.lookup("#currentTurn");
            if (currentTurnLabel != null) {
                //System.out.println("updated label : label = " + currentTurnLabel + " currentTurn = " + currentTurnLabel);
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
                    currentTurnLabel.setText("Equipe " + game.getPlayingTeam().getColor());
                });
            }




        // Mettre à jour l'indice et le nombre de mot à deviner
//        Label hintLabel = (Label) root.lookup("#hintLabel");
//        if (hintLabel != null) {
//            Platform.runLater(() -> hintLabel.setText(game.getCurrentHint()));
//        } else {
//            System.out.println("Label hintLabel not found");
//        }

//        Label amountOfWords = (Label) root.lookup("#amountOfWords");
//        if (amountOfWords != null) {
//            Platform.runLater(() -> amountOfWords.setText(game.getCurrentHintCount() + ""));
//        } else {
//            System.out.println("Label amountOfWords not found");
//        }

        // mettre à jour l'affichage du temps restant
        Hourglass hourglass = game.getHourglass();
        if (hourglass != null) {
            int timeRemaining = hourglass.getRemainingTime();
            Label timeRemainingLabel = (Label) root.lookup("#timeRemaining");
            Platform.runLater(() -> timeRemainingLabel.setText(timeRemaining + " sec"));
        }

        // si temps écoulé
        if (game.isTimeElapsed()) {
            playerModeGameController.onEndTurnClicked();
            PopupUtil.informTimeElapsed("Temps écoulé, c'est maintenant à l'équipe " + game.getPlayingTeam().getId() + " de jouer");
            // stop the scheduler
        }

        // stats on the left :
        //Pareil, je mets en commentaires les labels retirés du fxml
        //Label amountStackCard1 = (Label) root.lookup("#amountStackCard1");
        //Label amountFoundCards1 = (Label) root.lookup("#amountFoundCards1");
        Label amountRemainingCards1 = (Label) root.lookup("#amountRemainingCards1");
        //Label amountStackCard2 = (Label) root.lookup("#amountStackCard2");
        //Label amountFoundCards2 = (Label) root.lookup("#amountFoundCards2");
        Label amountRemainingCards2 = (Label) root.lookup("#amountRemainingCards2");

        if (amountRemainingCards1 != null && amountRemainingCards2 != null) {

            int blueAgents = game.getGrid().getBlueAgents();
            int redAgents = game.getGrid().getRedAgents();

            if (game.isWordModeOn()) {

                int revealedBlue = game.getGrid().getRevealedCards(CardType.BLUE_AGENT).size();
                int revealedRed = game.getGrid().getRevealedCards(CardType.RED_AGENT).size();
                Platform.runLater(
                        () -> {
                            amountRemainingCards1.setText(blueAgents - revealedBlue + "");
                            amountRemainingCards2.setText(redAgents - revealedRed + "");
                        }
                );
            } else {
                int revealedBlue = game.getGrid().getRevealedImageCards(CardType.BLUE_AGENT).size();
                int revealedRed = game.getGrid().getRevealedImageCards(CardType.RED_AGENT).size();

                Platform.runLater(
                        () -> {
                            amountRemainingCards1.setText(blueAgents - revealedBlue + "");
                            amountRemainingCards2.setText(redAgents - revealedRed + "");
                        }
                );
            }


        }
    }



    public Parent create() {
        return root;
    }
}

