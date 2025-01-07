package views;

import common.PopupUtil;
import common.SceneLoader;
import common.SubjectObserver;
import controllers.MasterModeGameController;
import gameInterface.MainApp;
import javafx.application.Platform;
import javafx.scene.Parent;
import javafx.scene.control.Label;
import javafx.scene.layout.GridPane;
import model.Game;
import model.GameCard;
import model.Hourglass;
import model.InterfaceConfiguration;

import java.util.List;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;

/**
 * Vue représentant le jeu lorsque c'est au tour des maitres de jouer
 */
public class MasterModeGameView implements SubjectObserver {

    /**
     * Le jeu
     */
    private Game game;

    private GridPane gameGridPane;


    /**
     * Le parent
     */
    private Parent root = null;

    /**
     * Pour mettre à jour l'affichage du temps restant
     */
    private ScheduledExecutorService scheduler;



    /**
     * Le constructeur par défaut
     * @param mainApp L'application principale
     * @param game Le jeu
     */
    public MasterModeGameView(MainApp mainApp, Game game) {
        this.game = game;
        // remove any observe that is of MasterModeGameViewClass
        game.removeObserverByClass(this.getClass());
        game.removeObserverByClass(PlayerModeGameView.class);
        game.addObserver(this);
        root = SceneLoader.loadFXML("masterModeGameView.fxml", new MasterModeGameController(mainApp, game));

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

        GridPane gameGridPane = (GridPane) root.lookup("#gameGridPane");
        if (gameGridPane != null) {
            // Couleur des cartes déjà choisies
            for (List<GameCard> row : game.getGrid().getGrid()) {
                for (GameCard gameCard : row) {
                    if (gameCard.getIsChosen() != null) {
                        int rowNumber = gameCard.getRow();
                        int colNumber = gameCard.getCol();
                        // change the color of the border of the button
                        String newColor = InterfaceConfiguration.getShared().getStringColorBasedOnCardType(gameCard.getCardType());
                        gameGridPane.getChildren().get(rowNumber * game.getGrid().getCols() + colNumber).setStyle("-fx-background-color: "+newColor+";");

                    }
                }
            }

        }


        // Temps restant si nécessaire
        Hourglass hourglass = game.getHourglass();
        if (hourglass != null) {
            int timeRemaining = hourglass.getRemainingTime();
            Label timeRemainingLabel = (Label) root.lookup("#timeRemaining");
            Platform.runLater(() -> timeRemainingLabel.setText(timeRemaining + " sec"));
        }

        if (game.isTimeElapsed()) {
            game.switchPlayingTeam();
            PopupUtil.informTimeElapsed("Temps écoulé, c'est maintenant à l'équipe " + game.getPlayingTeam() + " de jouer");
            // stop the scheduler
            game.spyTurn();
        }

    }

    public Parent create() {
        return root;
    }
}

