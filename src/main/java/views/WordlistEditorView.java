package views;

import common.SceneLoader;
import common.SubjectObserver;
import controllers.WordlistEditorController;
import javafx.scene.Parent;
import gameInterface.MainApp;
import model.CollectionList;
import model.WordList;
import utils.CollectionListManager;

/**
 * Vue représentant l'éditeur des wordlistes
 */
public class WordlistEditorView implements SubjectObserver {

    /**
     * Le jeu
     */
    private CollectionListManager collectionListManager = CollectionListManager.getInstance();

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
        collectionListManager.addObserver(this);
        WordList wl = new WordList("Changer nom");
        root = SceneLoader.loadFXML("collectionListEditor.fxml", new WordlistEditorController(mainApp, wl, true));
    }

    /**
     * Le constructeur avec wordlist si elle est sélectionnée
     * @param mainApp L'application principale
     */
    public WordlistEditorView(MainApp mainApp, CollectionList collection){
        collectionListManager.addObserver(this);
        wordList = (WordList) collection;
        root = SceneLoader.loadFXML("collectionListEditor.fxml", new WordlistEditorController(mainApp, wordList, false));
    }

    public void update() {
        System.out.println("WordlistEditorView.update");
    }

    public Parent create() {
        return root;
    }

}

