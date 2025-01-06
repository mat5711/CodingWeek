package views;


import common.Observer;
import common.SceneLoader;
import controllers.WordlistEditorController;
import controllers.WordlistPickerController;
import gameInterface.MainApp;
import javafx.scene.Parent;

import java.util.ArrayList;
import java.util.List;

public class WordlistPickerView implements Observer {

    public void update() {
        System.out.println("WordlistPickerView.update");
    }

    public static Parent create(MainApp mainApp) {
        // Charge le fichier FXML et associe le contrôleur

        return SceneLoader.loadFXML("wordlistPicker.fxml", new WordlistPickerController(mainApp, new ArrayList<>(List.of("liste1", "liste2", "liste3"))));
    }
}

