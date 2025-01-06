package views;

import common.SceneLoader;
import common.SubjectObserver;
import controllers.MasterModeGameController;
import gameInterface.MainApp;
import javafx.scene.Parent;
import model.Game;

public class MasterModeGameView implements SubjectObserver {

    private Game game;
    private Parent root;
    public MasterModeGameView(MainApp mainApp, Game game) {
        this.game = game;
        game.addObserver(this);
        root = SceneLoader.loadFXML("masterModeGameView.fxml", new MasterModeGameController(mainApp, game));
    }

    public void update() {
        System.out.println("MasterModeGameView.update");
    }

    public Parent create() {
        return root;
    }
}

