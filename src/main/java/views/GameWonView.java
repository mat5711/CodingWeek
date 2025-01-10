package views;

import common.SceneLoader;
import controllers.GameOverController;
import controllers.GameWonController;
import gameInterface.MainApp;
import javafx.scene.Parent;


public class GameWonView {

    private MainApp mainApp;

    private Parent root;

    public GameWonView(MainApp mainApp, String customMessage) {
        this.mainApp = mainApp;
        root = SceneLoader.loadFXML("gameWon.fxml", new GameWonController(mainApp, customMessage));
    }

    public Parent create() {
        return root;
    }
}
