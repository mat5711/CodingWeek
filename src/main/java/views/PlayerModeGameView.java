package views;


import common.SceneLoader;
import common.SubjectObserver;
import controllers.PlayerModeGameController;
import gameInterface.MainApp;
import javafx.scene.Parent;
import model.Game;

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
    private Parent root;

    /**
     * Constructeur par défaut
     * @param mainApp L'application principale
     * @param game Le jeu
     */
    public PlayerModeGameView(MainApp mainApp, Game game) {
        this.game = game;
        game.addObserver(this);

        root = SceneLoader.loadFXML("playerModeGameView.fxml", new PlayerModeGameController(mainApp, game));
    }

    public void update() {
        System.out.println("PlayerModeGameView.update");
    }

    public Parent create() {
        return root;
    }
}

