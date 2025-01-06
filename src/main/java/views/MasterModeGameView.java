package views;

import common.SceneLoader;
import common.SubjectObserver;
import controllers.MasterModeGameController;
import gameInterface.MainApp;
import javafx.scene.Parent;
import model.Game;

public class MasterModeGameView implements SubjectObserver {

    public void update() {
        System.out.println("MasterModeGameView.update");
    }

    public static Parent create(MainApp mainApp, Game game) {
        return SceneLoader.loadFXML("masterModeGameView.fxml", new MasterModeGameController(mainApp, game));
    }
}

