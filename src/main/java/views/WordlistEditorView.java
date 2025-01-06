package views;


import common.SceneLoader;
import controllers.CreditsController;
import controllers.WordlistEditorController;
import javafx.scene.Parent;
import gameInterface.MainApp;

import java.util.ArrayList;
import java.util.List;

public class WordlistEditorView {

    public static Parent create(MainApp mainApp) {
        // Charge le fichier FXML et associe le contrôleur
        return SceneLoader.loadFXML("wordlistEditor.fxml", new WordlistEditorController(mainApp, new ArrayList<>(List.of("mot1", "mot2", "mot3"))));
    }
}

