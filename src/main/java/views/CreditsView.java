package views;


import common.SceneLoader;
import common.SubjectObserver;
import controllers.CreditsController;
import javafx.scene.Parent;
import gameInterface.MainApp;

public class CreditsView implements SubjectObserver {

    public void update() {
        //System.out.println("CreditsView.update");
    }

    public static Parent create(MainApp mainApp) {
        // Charge le fichier FXML et associe le contrôleur
        return SceneLoader.loadFXML("Credits.fxml", new CreditsController(mainApp));
    }
}

