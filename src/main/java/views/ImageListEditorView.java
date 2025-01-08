package views;

import common.SceneLoader;
import common.SubjectObserver;
import controllers.ImageListEditorController;
import controllers.WordlistEditorController;
import gameInterface.MainApp;
import javafx.scene.Parent;
import model.CollectionList;
import model.ImageList;
import model.WordList;
import utils.CollectionListManager;

/**
 * Vue représentant l'éditeur des wordlistes
 */
public class ImageListEditorView implements SubjectObserver {

    /**
     * Le jeu
     */
    private CollectionListManager collectionListManager = CollectionListManager.getInstance();

    /**
     * Si une wordlist est sélectionnée, elle sera dedans
     */
    private ImageList imageList = null;

    /**
     * Le parent
     */
    private Parent root;

    /**
     * Le constructeur sans wordlist sélectionnée, on en créée une par défaut alors
     * @param mainApp L'application principale
     */
    public ImageListEditorView(MainApp mainApp){
        collectionListManager.addObserver(this);
        ImageList il = new ImageList("Changer nom");
        root = SceneLoader.loadFXML("collectionListEditor.fxml", new ImageListEditorController(mainApp, il, true));
    }

    /**
     * Le constructeur avec wordlist si elle est sélectionnée
     * @param mainApp L'application principale
     */
    public ImageListEditorView(MainApp mainApp, CollectionList collection){
        collectionListManager.addObserver(this);
        imageList = (ImageList) collection;
        root = SceneLoader.loadFXML("collectionListEditor.fxml", new ImageListEditorController(mainApp, imageList, false));
    }

    public void update() {
        System.out.println("ImagelistEditorView.update");
    }

    public Parent create() {
        return root;
    }

}

