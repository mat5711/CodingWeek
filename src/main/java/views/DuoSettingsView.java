package views;

import common.GameModes;
import common.SceneLoader;
import controllers.DuoSettingsController;
import controllers.SettingsController;
import gameInterface.MainApp;
import javafx.scene.Parent;


public class DuoSettingsView {

    private MainApp mainApp;

    private Parent root;

    public DuoSettingsView(MainApp mainApp, GameModes gameMode) {
        this.mainApp = mainApp;
        root = SceneLoader.loadFXML("DuoSettings.fxml", new DuoSettingsController(mainApp, gameMode));
    }

    public Parent create() {
        return root;
    }
}
