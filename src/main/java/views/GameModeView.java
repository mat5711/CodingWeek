package views;


import common.SceneLoader;
import controllers.GameModeController;
import controllers.MainMenuController;
import gameInterface.MainApp;
import javafx.scene.Parent;

public class GameModeView {

    public static Parent create(MainApp mainApp) {
        return SceneLoader.loadFXML("GameMode.fxml", new GameModeController(mainApp));
    }
}

