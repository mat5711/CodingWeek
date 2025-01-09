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

    @FXML
    private ListView<ImageView> listContainer;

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
        try{
            listContainer.getItems().clear();
            List<Long> ids = imageList.getIds();
            System.out.println("Ids: "+ids);
            for(Long id : ids){
                StoredImage storedImage = ImageDataManager.getInstance().getImage(id);
                if(storedImage != null){
                    ByteArrayInputStream bis = new ByteArrayInputStream(storedImage.getData());
                    Image image = new Image(bis);
                    ImageView imageView = new ImageView(image);
                    imageView.setFitWidth(20);
                    imageView.setFitHeight(20);
                    imageView.setPreserveRatio(true);
                    listContainer.getItems().add(imageView);
                }
            }
        }
        catch(Exception e){
            e.printStackTrace();
        }
        System.out.println("ImagelistEditorView.update");
    }

    public Parent create() {
        return root;
    }

}

