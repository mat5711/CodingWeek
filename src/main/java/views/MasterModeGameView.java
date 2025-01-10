package views;

import common.PopupUtil;
import common.SceneLoader;
import common.SubjectObserver;
import controllers.MasterModeGameController;
import gameInterface.MainApp;
import javafx.application.Platform;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.control.Label;
import javafx.scene.control.ListCell;
import javafx.scene.control.ListView;
import javafx.scene.layout.GridPane;
import model.*;

import javax.smartcardio.Card;
import java.util.List;
import java.util.TimerTask;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;

/**
 * Vue représentant le jeu lorsque c'est au tour des maitres de jouer
 */
public class MasterModeGameView implements SubjectObserver {

    /**
     * Le jeu !
     */
    private Game game;

    private GridPane gameGridPane;


    /**
     * Le parent
     */
    private Parent root = null;

    private MainApp mainApp;


    /**
     * Le constructeur par défaut
     *
     * @param mainApp L'application principale
     * @param game    Le jeu
     */
    public MasterModeGameView(MainApp mainApp, Game game) {
        this.mainApp = mainApp;
        this.game = game;
        // remove any observe that is of MasterModeGameViewClass
        game.removeObserverByClass(this.getClass());
        game.removeObserverByClass(PlayerModeGameView.class);
        game.addObserver(this);
        root = SceneLoader.loadFXML("masterModeGameView.fxml", new MasterModeGameController(mainApp, game));


        if (game.getParameters().getHourglassSpy() != null) {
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
            game.getParameters().getHourglassSpy().setTickingTask(updateTimeRemainingLabel, 500);
        }
    }

    public void update() {
        if (!game.isSpyTurn()) {
            game.removeObserver(this);


            return;
        }


        if (root == null) {
            return;
        }

        Game.GameOverResult gameOver = game.isGameOver();
        if (gameOver != null) {
            // finito
            game.removeObserver(this);

            //PopupUtil.basicInformation("Fin de partie\n\n" + gameOver.message());
            GameOverView gameOverView = new GameOverView(mainApp, gameOver.message());
            mainApp.setSceneContent(gameOverView.create());

            return;

        }

        GridPane gameGridPane = (GridPane) root.lookup("#gameGridPane");
        if (gameGridPane != null) {
            // Couleur des cartes déjà choisies
            for (List<GameCard> row : game.getGrid().getGrid()) {
                for (GameCard gameCard : row) {
                    if (gameCard.getIsChosen() != null) {
                        int rowNumber = gameCard.getRow();
                        int colNumber = gameCard.getCol();
                        // change the color of the border of the button
                        //String newColor = InterfaceConfiguration.getShared().getStringColorBasedOnCardType(gameCard.getCardType());
                        //gameGridPane.getChildren().get(rowNumber * game.getGrid().getCols() + colNumber).setStyle("-fx-background-color: "+newColor+";");
                        String color = InterfaceConfiguration.getShared().getStringColorBasedOnCardType(gameCard.getCardType());
                        String cardClass = color + "-card";


                        Node button = gameGridPane.getChildren().get(rowNumber * game.getGrid().getCols() + colNumber);

                        // Effacez toutes les classes CSS existantes et ajoutez la nouvelle classe
                        button.getStyleClass().removeAll("red-card", "blue-card"); // Retirer d'autres classes si nécessaire
                        button.getStyleClass().add(cardClass);
                    }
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

        // Temps restant si nécessaire
//        Hourglass hourglass = game.getHourglass();
//        if (hourglass != null) {
//            int timeRemaining = hourglass.getRemainingTime();
//            Label timeRemainingLabel = (Label) root.lookup("#timeRemaining");
//            Platform.runLater(() -> timeRemainingLabel.setText(timeRemaining + " sec"));
//        }

        if (game.isTimeElapsed()) {
            game.switchPlayingTeam();
            PopupUtil.informTimeElapsed("Temps écoulé, c'est maintenant à l'équipe " + game.getPlayingTeam().getId() + " de jouer");
            // stop the scheduler

            game.spyTurn(false);
        }

        // stats on the left :
        //je mets en commentaires les labels que j'ai supprimé du fxml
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

        // affichage de qui joue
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
                currentTurnLabel.setText("Espion " + game.getPlayingTeam().getColor());
            });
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

    public Parent create() {
        return root;
    }
}

