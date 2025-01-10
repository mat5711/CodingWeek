package views;

import common.SubjectObserver;
import gameInterface.MainApp;
import common.SceneLoader;
import controllers.MainMenuController;
import javafx.scene.Parent;

public class MainMenuView implements SubjectObserver {

    public void update() {
        //System.out.println("MainMenuView.update");
    }

    public static Parent create(MainApp mainApp) {
        return SceneLoader.loadFXML("MainMenu.fxml", new MainMenuController(mainApp));
    }
}

