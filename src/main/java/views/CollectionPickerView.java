package views;

import common.SceneLoader;
import common.SubjectObserver;
import common.sql.DataManager;
import common.sql.ImageDataManager;
import controllers.CollectionPickerController;
import gameInterface.MainApp;
import javafx.scene.Parent;
import javafx.scene.control.ListView;
import model.ImageList;
import model.WordList;

import java.sql.SQLException;

public class CollectionPickerView implements SubjectObserver {

    private DataManager dataManager = DataManager.getInstance();

    private ImageDataManager imageDataManager = ImageDataManager.getInstance();

    /**
     * Le parent
     */
    private Parent root;

    public CollectionPickerView(MainApp mainApp) {
        DataManager.getInstance().addObserver(this);
        ImageDataManager.getInstance().addObserver(this);
        root = SceneLoader.loadFXML("collectionPicker.fxml", new CollectionPickerController(mainApp));
    }

    public void update() {
        System.out.println("CollectionPickerView.update");
        ListView<String> wordNamesListView = (ListView<String>) root.lookup("#wordNamesListView");
        ListView<String> imageNamesListView = (ListView<String>) root.lookup("#imageNamesListView");
        wordNamesListView.getItems().clear();
        imageNamesListView.getItems().clear();
        for(WordList wordList : dataManager.getWordLists()) {
            wordNamesListView.getItems().add("<Mots> "+wordList.getTitle());
        }
        for(ImageList imageList : imageDataManager.getAllImageLists()){
            System.out.println("ImageList: "+imageList.getTitle());
            imageNamesListView.getItems().add("<Images> "+imageList.getTitle());
        }
    }

    public Parent create() {
        return root;
    }
}

