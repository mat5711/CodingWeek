package views;

import common.SceneLoader;
import common.SubjectObserver;
import controllers.MasterModeGameController;
import controllers.WordlistEditorController;
import javafx.scene.Parent;
import gameInterface.MainApp;
import model.Game;
import model.WordList;

import java.util.ArrayList;
import java.util.List;

/**
 * Vue représentant l'éditeur des wordlistes
 */
public class WordlistEditorView implements SubjectObserver {

    /**
     * Le jeu
     */
    private Game game;

    /**
     * Le parent
     */
    private Parent root;

    /**
     * Le constructeur par défaut
     * @param mainApp L'application principale
     * @param game Le jeu
     */
    public WordlistEditorView(MainApp mainApp, Game game){
        this.game = game;
        game.addObserver(this);
        root = SceneLoader.loadFXML("masterModeGameView.fxml", new MasterModeGameController(mainApp, game));
    }

    public void update() {
        System.out.println("WordlistEditorView.update");
    }

    public static Parent create(MainApp mainApp) {
        WordList wl = new WordList("Changer nom");
        // Charge le fichier FXML et associe le contrôleur
        return SceneLoader.loadFXML("wordListEditor.fxml", new WordlistEditorController(mainApp, wl));
    }

    public static Parent create(MainApp mainApp, WordList wordList) {
        // Charge le fichier FXML et associe le contrôleur
        return SceneLoader.loadFXML("wordListEditor.fxml", new WordlistEditorController(mainApp, wordList));
    }
}

