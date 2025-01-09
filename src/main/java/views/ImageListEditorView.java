package views;

import common.SceneLoader;
import common.SubjectObserver;
import common.sql.ImageDataManager;
import common.sql.StoredImage;
import controllers.ImageListEditorController;
import gameInterface.MainApp;
import javafx.fxml.FXML;
import javafx.scene.Parent;
import javafx.scene.control.ListView;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.GridPane;
import model.ImageList;

import java.io.ByteArrayInputStream;
import java.util.List;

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
        imageList = new ImageList();
        ImageDataManager.getInstance().addObserver(this);
        root = SceneLoader.loadFXML("imageListEditor.fxml", new ImageListEditorController(mainApp, imageList, true));
    }

    /**
     * Le constructeur avec wordlist si elle est sélectionnée
     * @param mainApp L'application principale
     */
    public ImageListEditorView(MainApp mainApp, ImageList imageList){
        this.imageList = imageList;
        ImageDataManager.getInstance().addObserver(this);
        root = SceneLoader.loadFXML("imageListEditor.fxml", new ImageListEditorController(mainApp, imageList, false));
    }

    public void update() {
        System.out.println("ImagelistEditorView.update");
    }

    public Parent create() {
        return root;
    }

}

