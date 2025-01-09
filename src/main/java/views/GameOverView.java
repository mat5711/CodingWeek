package views;

import common.GameModes;
import common.SceneLoader;
import controllers.GameOverController;
import controllers.SettingsController;
import gameInterface.MainApp;
import javafx.scene.Parent;


public class GameOverView {

    private MainApp mainApp;

    private Parent root;

    public GameOverView(MainApp mainApp, String customMessage) {
        this.mainApp = mainApp;
        root = SceneLoader.loadFXML("gameOver.fxml", new GameOverController(mainApp, customMessage));
    }

    public Parent create() {
        return root;
    }
}
