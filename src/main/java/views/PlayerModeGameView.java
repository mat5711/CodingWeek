package views;


import common.SceneLoader;
import common.SubjectObserver;
import controllers.PlayerModeGameController;
import gameInterface.MainApp;
import javafx.scene.Parent;
import model.Game;

public class PlayerModeGameView implements SubjectObserver {

    private Game game;
    private Parent root;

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

