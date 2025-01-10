package views;

import common.SceneLoader;
import common.SubjectObserver;
import controllers.GameModeController;
import gameInterface.MainApp;
import javafx.scene.Parent;

public class GameModeView implements SubjectObserver {


    public void update() {
        //System.out.println("GameModeView.update");
    }

    public static Parent create(MainApp mainApp) {
        return SceneLoader.loadFXML("GameMode.fxml", new GameModeController(mainApp));
    }
}

