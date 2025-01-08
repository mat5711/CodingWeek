package views;

import common.SceneLoader;
import common.SubjectObserver;
import controllers.CollectionPickerController;
import gameInterface.MainApp;
import javafx.scene.Parent;
import javafx.scene.control.ListView;
import model.WordList;
import utils.CollectionListManager;

public class CollectionPickerView implements SubjectObserver {

    private CollectionListManager collectionListManager = CollectionListManager.getInstance();

    /**
     * Le parent
     */
    private Parent root;

    public CollectionPickerView(MainApp mainApp) {
        CollectionListManager.getInstance().addObserver(this);
        root = SceneLoader.loadFXML("collectionPicker.fxml", new CollectionPickerController(mainApp));
    }

    public void update() {
        System.out.println("CollectionPickerView.update");
        ListView<String> collectionlistNamesListView = (ListView<String>) root.lookup("#collectionNamesListView");
        collectionlistNamesListView.getItems().clear();
        for (String title : CollectionListManager.getInstance().getTitles()){
            if (CollectionListManager.getInstance().getCollection(title) instanceof WordList) {
                collectionlistNamesListView.getItems().add("<Mots> " + title);
            } else {
                collectionlistNamesListView.getItems().add("<Images> " + title);
            }
        }
    }

    public Parent create() {
        return root;
    }
}

