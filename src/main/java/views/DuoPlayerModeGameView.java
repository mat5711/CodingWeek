package views;


import common.SceneLoader;
import common.SubjectObserver;
import controllers.DuoPlayerModeGameController;
import gameInterface.MainApp;
import javafx.application.Platform;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.control.Label;
import javafx.scene.control.ListCell;
import javafx.scene.control.ListView;
import javafx.scene.layout.GridPane;
import model.*;

import model.DuoGameCard;

import java.util.List;

/**
 * Vue représentant la vue du jeu lorsque c'est au joueur qui doit trouver les mots à trouver
 */
public class DuoPlayerModeGameView implements SubjectObserver {

    /**
     * Le jeu
     */
    private DuoGame game;

    /**
     * Le parent
     */
    private Parent root;



    private DuoPlayerModeGameController playerModeGameController;

    private MainApp mainApp;

    /**
     * Constructeur par défaut
     * @param mainApp L'application principale
     * @param game Le jeu
     */
    public DuoPlayerModeGameView(MainApp mainApp, DuoGame game) {
        this.game = game;
        this.mainApp = mainApp;
        game.removeObserverByClass(this.getClass());
        game.removeObserverByClass(MasterModeGameView.class);
        game.addObserver(this);

        playerModeGameController = new DuoPlayerModeGameController(mainApp, game);
        root = SceneLoader.loadFXML("duoPlayerModeGameView.fxml", playerModeGameController);



    }

    public void update() {


        if (root == null) {
            return;
        }

        // check fin de jeu
        DuoGame.GameOverResult gameOver = game.isGameOver();
        if (gameOver != null && gameOver.isOver()) {
            // finito
            game.removeObserver(this);
            //PopupUtil.basicInformation("Fin de partie\n\n" + gameOver.message());
            //System.out.println("Fin de partie\n\n" + gameOver.message());
            GameOverView gameOverView = new GameOverView(mainApp, gameOver.message());
            mainApp.setSceneContent(gameOverView.create());
            return;

        }

        GridPane gameGridPane = (GridPane) root.lookup("#gameGridPane");

        //System.out.println("DuoPlayerModeGameView.update");

        // Cartes déjà jouées


        for (List<DuoGameCard> row : game.getGrid().getGrid()) {
            for (DuoGameCard gameCard : row) {
                if (gameCard.getIsChosen() != null && gameCard.getIsChosen() >= 0) {
                    // si verte
                    int rowNumber = gameCard.getRow();
                    int colNumber = gameCard.getCol();
                    // change the color of the border of the button

                    String cardClass = "green-card";


                    Node button = gameGridPane.getChildren().get(rowNumber * game.getGrid().getCols() + colNumber);

                    // Effacez toutes les classes CSS existantes et ajoutez la nouvelle classe
                    button.getStyleClass().removeAll("green-card"); // Retirer d'autres classes si nécessaire
                    button.getStyleClass().add(cardClass);

//                    String newColor = InterfaceConfiguration.getShared().getStringColorBasedOnCardType(gameCard.getCardType());
//                    gameGridPane.getChildren().get(rowNumber * game.getGrid().getCols() + colNumber).setStyle("-fx-border-color: "+newColor+";");

                }
            }

            // mettre à jour joueur actuel
            Label currentTurnLabel = (Label) root.lookup("#currentTurn");
            if (currentTurnLabel != null) {


                Platform.runLater(() -> {
                    currentTurnLabel.setText("Equipe " + game.getNumberPlayingPlayer());


                    // fit the text size so that it is not wrapped
                    //currentTurnLabel.setStyle("-fx-font-size: " + (currentTurnLabel.getWidth() / currentTurnLabel.getText().length()) + "px;");
                });
            }

            // tours restants
            Label remainingTurnsLabel = (Label) root.lookup("#remainingTurns");
            if (remainingTurnsLabel != null) {
                Platform.runLater(() -> {
                    remainingTurnsLabel.setText(game.getRemainingTurns() + "");
                    // fit the text size so that it is not wrapped
                    //remainingTurnsLabel.setStyle("-fx-font-size: " + (remainingTurnsLabel.getWidth() / remainingTurnsLabel.getText().length()) + "px;");
                });
            }
        }


        ListView<String> hintHistory = (ListView<String>) root.lookup("#hintHistory");
        if (hintHistory != null) {
            hintHistory.setCellFactory(param -> new ListCell<String>() {
                @Override
                protected void updateItem(String item, boolean empty) {
                    super.updateItem(item, empty);
                    if (empty || item == null) {
                        setText(null);
                        setStyle("");
                    } else {
                        setText(item);

                        // Exemple : deux nuances de bleu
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
            Platform.runLater(() -> {
                hintHistory.getItems().clear();
                hintHistory.getItems().addAll(game.getHintHistory());
            });
        }

//        ListView<String> hintHistory = (ListView<String>) root.lookup("#hintHistory");
//        if (hintHistory != null) {
//            hintHistory.setCellFactory(param -> new ListCell<String>() {
//                @Override
//                protected void updateItem(String item, boolean empty) {
//                    super.updateItem(item, empty);
//
//                    if (empty || item == null) {
//                        setText(null);
//                        setStyle("");
//                    } else {
//                        setText(item);
//                        int index = getIndex();
//                        // Par exemple : bleu foncé / bleu clair
//                        if (index % 2 == 0) {
//                            setStyle("-fx-background-color: #028299; -fx-text-fill: white;");
//                        } else {
//                            setStyle("-fx-background-color: #04B5CD; -fx-text-fill: black;");
//                        }
//                    }
//                }
//            });
//            Platform.runLater(() -> {
//                hintHistory.getItems().clear();
//                hintHistory.getItems().addAll(game.getHintHistory());
//            });
//        }
//







        // Mettre à jour l'indice et le nombre de mot à deviner
//        Label hintLabel = (Label) root.lookup("#hintLabel");
//        if (hintLabel != null) {
//            Platform.runLater(() -> hintLabel.setText(game.getCurrentHint()));
//        } else {
//            System.out.println("Label hintLabel not found");
//        }
//
//        Label amountOfWords = (Label) root.lookup("#amountOfWords");
//        if (amountOfWords != null) {
//            Platform.runLater(() -> amountOfWords.setText(game.getCurrentHintCount() + ""));
//        } else {
//            System.out.println("Label amountOfWords not found");
//        }



        // stats on the left :

        // si c'est à l'IA de jouer, alors la faire jouer
        if (game.getAIAsSecondPlayer() && game.getNumberPlayingPlayer() == 2) {
            //System.out.println("IA joue");
            game.playAsAI();
            update();
        }


    }
    public Parent create() {
        return root;
    }
}



