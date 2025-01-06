package views;

import common.SceneLoader;
import controllers.SettingsController;
import javafx.scene.Parent;
import gameInterface.MainApp;


public class SettingsView {
    public static Parent create(MainApp mainApp) {
        return SceneLoader.loadFXML("Settings.fxml", new SettingsController(mainApp));
    }
}
