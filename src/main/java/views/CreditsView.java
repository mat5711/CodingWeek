package views;


import common.Observer;
import common.SceneLoader;
import controllers.CreditsController;
import javafx.scene.Parent;
import gameInterface.MainApp;

public class CreditsView implements Observer {

    public void update() {
        System.out.println("CreditsView.update");
    }

    public static Parent create(MainApp mainApp) {
        // Charge le fichier FXML et associe le contrôleur
        return SceneLoader.loadFXML("Credits.fxml", new CreditsController(mainApp));
    }
}

