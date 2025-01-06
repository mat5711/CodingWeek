package views;

import common.SceneLoader;
import common.SubjectObserver;
import controllers.WordlistEditorController;
import javafx.scene.Parent;
import gameInterface.MainApp;

import java.util.ArrayList;
import java.util.List;

public class WordlistEditorView implements SubjectObserver {

    public void update() {
        System.out.println("WordlistEditorView.update");
    }

    public static Parent create(MainApp mainApp) {
        // Charge le fichier FXML et associe le contrôleur
        return SceneLoader.loadFXML("wordListEditor.fxml", new WordlistEditorController(mainApp, new ArrayList<>(List.of("mot1", "mot2", "mot3"))));
    }
}

