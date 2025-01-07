package views;


import common.PopupUtil;
import common.SceneLoader;
import common.SubjectObserver;
import controllers.PlayerModeGameController;
import gameInterface.MainApp;
import javafx.application.Platform;
import javafx.scene.Parent;
import javafx.scene.layout.GridPane;
import model.*;
import javafx.scene.control.Label;

import java.util.List;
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


    /**
     * Pour mettre à jour l'affichage du temps restant
     */
    private ScheduledExecutorService scheduler;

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
        scheduler = Executors.newScheduledThreadPool(1);

        // Schedule the update method to run every 0.5 seconds
        scheduler.scheduleAtFixedRate(this::update, 0, 500, TimeUnit.MILLISECONDS);

    }

    public void update() {
        if (!game.getObservators().contains(this)) {
            scheduler.shutdown();
            return;
        }

        if (root == null) {
            return;
        }

        // check fin de jeu
        Game.GameOverResult gameOver = game.isGameOver();
        if (gameOver != null) {
            scheduler.shutdown();
            // finito
            String message;
            if (gameOver.isDraw()) {
                message = "Match nul !";
            } else {
                message = "L'équipe " + gameOver.winningTeam().getId() + " a gagné !";
            }
            PopupUtil.showConfirmationDialog("Fin de partie", message, "Confirmez lorsque vous avez terminé.", confirmed -> {
                if (confirmed) {
                    System.out.println("PlayerModeGameController.onEndTurnClicked and checked");
                    mainApp.setSceneContent(views.MainMenuView.create(mainApp));
                }
            });
            return;
        }

        GridPane gameGridPane = (GridPane) root.lookup("#gameGridPane");

        System.out.println("PlayerModeGameView.update");

        // Cartes déjà jouées


        for (List<GameCard> row : game.getGrid().getGrid()) {
            for (GameCard gameCard : row) {
                if (gameCard.getIsChosen() != null) {
                    int rowNumber = gameCard.getRow();
                    int colNumber = gameCard.getCol();
                    // change the color of the border of the button
                    String newColor = InterfaceConfiguration.getShared().getStringColorBasedOnCardType(gameCard.getCardType());
                    gameGridPane.getChildren().get(rowNumber * game.getGrid().getCols() + colNumber).setStyle("-fx-border-color: "+newColor+";");

                }
            }
        }



        // Mettre à jour l'indice et le nombre de mot à deviner
        Label hintLabel = (Label) root.lookup("#hintLabel");
        Label amountOfWordsLabel = (Label) root.lookup("#amountOfWords");
        hintLabel.setText(game.getCurrentHint());
        amountOfWordsLabel.setText(game.getCurrentHintCount() + "");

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
            scheduler.shutdown();
        }
    }

    public Parent create() {
        return root;
    }
}

