package views;


import common.SceneLoader;
import controllers.CreditsController;
import javafx.scene.Parent;
import gameInterface.MainApp;

public class CreditsView {

    public static Parent create(MainApp mainApp) {
        // Charge le fichier FXML et associe le contrôleur
        return SceneLoader.loadFXML("Credits.fxml", new CreditsController(mainApp));
    }
}

