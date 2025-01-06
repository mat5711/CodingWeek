package views;


import common.Observer;
import common.SceneLoader;
import controllers.GameModeController;
import controllers.MasterModeGameController;
import gameInterface.MainApp;
import javafx.scene.Parent;
import model.Game;

public class MasterModeGameView implements Observer {

    public void update() {
        System.out.println("MasterModeGameView.update");
    }

    public static Parent create(MainApp mainApp, Game game) {
        return SceneLoader.loadFXML("masterModeGameView.fxml", new MasterModeGameController(mainApp, game));
    }
}

