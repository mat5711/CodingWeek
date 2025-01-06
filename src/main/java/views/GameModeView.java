package views;


import common.Observer;
import common.SceneLoader;
import controllers.GameModeController;
import controllers.MainMenuController;
import gameInterface.MainApp;
import javafx.scene.Parent;

public class GameModeView implements Observer {

    public void update() {
        System.out.println("GameModeView.update");
    }

    public static Parent create(MainApp mainApp) {
        return SceneLoader.loadFXML("GameMode.fxml", new GameModeController(mainApp));
    }
}

