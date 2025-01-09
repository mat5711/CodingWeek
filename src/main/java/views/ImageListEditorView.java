package views;

import common.SceneLoader;
import common.SubjectObserver;
import controllers.ImageListEditorController;
import gameInterface.MainApp;
import javafx.scene.Parent;
import model.ImageList;

/**
 * Vue représentant l'éditeur des wordlistes
 */
public class ImageListEditorView implements SubjectObserver {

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
        ImageList il = new ImageList();
        root = SceneLoader.loadFXML("collectionListEditor.fxml", new ImageListEditorController(mainApp, il, true));
    }

    /**
     * Le constructeur avec wordlist si elle est sélectionnée
     * @param mainApp L'application principale
     */
    public ImageListEditorView(MainApp mainApp, ImageList imageList){
        this.imageList = imageList;
        root = SceneLoader.loadFXML("collectionListEditor.fxml", new ImageListEditorController(mainApp, imageList, false));
    }

    public void update() {
        System.out.println("ImagelistEditorView.update");
    }

    public Parent create() {
        return root;
    }

}

