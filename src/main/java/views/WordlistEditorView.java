package views;

import common.SceneLoader;
import common.SubjectObserver;
import controllers.WordlistEditorController;
import javafx.scene.Parent;
import gameInterface.MainApp;
import model.WordList;

/**
 * Vue représentant l'éditeur des wordlistes
 */
public class WordlistEditorView implements SubjectObserver {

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
        WordList wl = new WordList();
        root = SceneLoader.loadFXML("collectionListEditor.fxml", new WordlistEditorController(mainApp, wl, true));
    }

    /**
     * Le constructeur avec wordlist si elle est sélectionnée
     * @param mainApp L'application principale
     */
    public WordlistEditorView(MainApp mainApp, WordList wordlist){
        this.wordList = wordlist;
        this.root = SceneLoader.loadFXML("collectionListEditor.fxml", new WordlistEditorController(mainApp, wordList, false));
    }

    public void update() {
        System.out.println("WordlistEditorView.update");
    }

    public Parent create() {
        return root;
    }

}

