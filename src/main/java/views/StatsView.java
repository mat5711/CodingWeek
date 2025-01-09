package views;

import common.GameModes;
import common.SceneLoader;
import controllers.SettingsController;
import controllers.StatsController;
import gameInterface.MainApp;
import javafx.fxml.FXML;
import javafx.scene.Parent;
import javafx.scene.control.Button;


public class StatsView {

    private MainApp mainApp;

    private Parent root;




    public StatsView(MainApp mainApp) {
        this.mainApp = mainApp;
        root = SceneLoader.loadFXML("statsView.fxml", new StatsController(mainApp));
    }

    public Parent create() {
        return root;
    }
}
