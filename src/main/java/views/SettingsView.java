package views;

import common.GameModes;
import common.SceneLoader;
import controllers.SettingsController;
import javafx.scene.Parent;
import gameInterface.MainApp;


public class SettingsView {

    private MainApp mainApp;

    private Parent root;

    public SettingsView(MainApp mainApp, GameModes gameMode) {
        this.mainApp = mainApp;
        root = SceneLoader.loadFXML("Settings.fxml", new SettingsController(mainApp, gameMode));
    }

    public Parent create() {
        return root;
    }
}
