package views;



import gameInterface.MainApp;
import common.SceneLoader;
import controllers.MainMenuController;
import javafx.scene.Parent;
import javafx.scene.layout.Pane;

public class MainMenuView {

    public static Parent create(MainApp mainApp) {
        return SceneLoader.loadFXML("MainMenu.fxml", new MainMenuController(mainApp));
    }
}

