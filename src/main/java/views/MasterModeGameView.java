package views;

import common.SceneLoader;
import common.SubjectObserver;
import controllers.MasterModeGameController;
import gameInterface.MainApp;
import javafx.scene.Parent;
import javafx.scene.layout.GridPane;
import model.Game;
import model.GameCard;
import model.InterfaceConfiguration;

import java.util.List;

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
     * Le constructeur par défaut
     * @param mainApp L'application principale
     * @param game Le jeu
     */
    public MasterModeGameView(MainApp mainApp, Game game) {
        System.out.println("Initialisation de MasterModeGameView");
        this.game = game;
        // remove any observe that is of MasterModeGameViewClass
        game.removeObserverByClass(this.getClass());
        game.addObserver(this);
        root = SceneLoader.loadFXML("masterModeGameView.fxml", new MasterModeGameController(mainApp, game));
        System.out.println("MasterModeGameView: root = "+root);
    }

    public void update() {
        if (root == null) {
            return;
        }

        GridPane gameGridPane = (GridPane) root.lookup("#gameGridPane");


        // Couleur des cartes déjà choisies
        for (List<GameCard> row : game.getGrid().getGrid()) {
            for (GameCard gameCard : row) {
                if (gameCard.getIsChosen()) {
                    int rowNumber = gameCard.getRow();
                    int colNumber = gameCard.getCol();
                    // change the color of the border of the button
                    String newColor = InterfaceConfiguration.getShared().getStringColorBasedOnCardType(gameCard.getCardType());
                    gameGridPane.getChildren().get(rowNumber * game.getGrid().getCols() + colNumber).setStyle("-fx-background-color: "+newColor+";");

                }
            }
        }

    }

    public Parent create() {
        return root;
    }
}

