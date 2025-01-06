package views;

import common.SceneLoader;
import common.SubjectObserver;
import controllers.MasterModeGameController;
import gameInterface.MainApp;
import javafx.scene.Parent;
import model.Game;
import model.GameCard;

import java.util.List;

/**
 * Vue représentant le jeu lorsque c'est au tour des maitres de jouer
 */
public class MasterModeGameView implements SubjectObserver {

    /**
     * Le jeu
     */
    private Game game;

    /**
     * Le parent
     */
    private Parent root;

    /**
     * Le constructeur par défaut
     * @param mainApp L'application principale
     * @param game Le jeu
     */
    public MasterModeGameView(MainApp mainApp, Game game) {
        this.game = game;
        game.addObserver(this);
        root = SceneLoader.loadFXML("masterModeGameView.fxml", new MasterModeGameController(mainApp, game));
    }

    public void update() {
        System.out.println("MasterModeGameView.update");

    }

    public Parent create() {
        return root;
    }
}

