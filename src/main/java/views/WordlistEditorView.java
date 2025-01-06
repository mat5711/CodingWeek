package views;

import common.SceneLoader;
import common.SubjectObserver;
import controllers.MasterModeGameController;
import controllers.WordlistEditorController;
import javafx.scene.Parent;
import gameInterface.MainApp;
import model.Game;
import model.WordList;
import model.WordListManager;

import java.util.ArrayList;
import java.util.List;

/**
 * Vue représentant l'éditeur des wordlistes
 */
public class WordlistEditorView implements SubjectObserver {

    /**
     * Le jeu
     */
    private WordListManager wordListManager = WordListManager.getInstance();

    /**
     * Si une wordlist est sélectionnée, elle sera dedans
     */
    private WordList wordList = null;

    /**
     * Le parent
     */
    private Parent root;

    /**
     * Le constructeur sans wordlist sélectionnée, on en créée une par défaut alors
     * @param mainApp L'application principale
     */
    public WordlistEditorView(MainApp mainApp){
        wordListManager.addObserver(this);
        WordList wl = new WordList("Changer nom");
        root = SceneLoader.loadFXML("wordListEditor.fxml", new WordlistEditorController(mainApp, wl));
    }

    /**
     * Le constructeur avec wordlist si elle est sélectionnée
     * @param mainApp L'application principale
     */
    public WordlistEditorView(MainApp mainApp, WordList wordlist){
        wordListManager.addObserver(this);
        root = SceneLoader.loadFXML("wordListEditor.fxml", new WordlistEditorController(mainApp, wordlist));
    }

    public void update() {
        System.out.println("WordlistEditorView.update");
    }

    public Parent create() {
        return root;
    }

}

