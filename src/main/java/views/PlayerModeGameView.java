package views;


import common.Observer;
import common.SceneLoader;
import controllers.GameModeController;
import controllers.PlayerModeGameController;
import gameInterface.MainApp;
import javafx.scene.Parent;
import model.Game;

public class PlayerModeGameView implements Observer {

    public void update() {
        System.out.println("PlayerModeGameView.update");
    }

    public static Parent create(MainApp mainApp, Game game) {
        return SceneLoader.loadFXML("playerModeGameView.fxml", new PlayerModeGameController(mainApp, game));
    }
}

