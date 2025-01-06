package views;


import common.SceneLoader;
import common.SubjectObserver;
import controllers.PlayerModeGameController;
import gameInterface.MainApp;
import javafx.scene.Parent;
import model.Game;

public class PlayerModeGameView implements SubjectObserver {

    public void update() {
        System.out.println("PlayerModeGameView.update");
    }

    public static Parent create(MainApp mainApp, Game game) {
        return SceneLoader.loadFXML("playerModeGameView.fxml", new PlayerModeGameController(mainApp, game));
    }
}

