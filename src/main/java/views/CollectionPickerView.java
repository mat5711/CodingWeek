package views;

import common.SceneLoader;
import common.SubjectObserver;
import controllers.CollectionPickerController;
import gameInterface.MainApp;
import javafx.scene.Parent;
import javafx.scene.control.ListView;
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
        // get the listview
        ListView<String> wordlistNamesListView = (ListView<String>) root.lookup("#collectionNamesListView");
        wordlistNamesListView.getItems().clear();
        wordlistNamesListView.getItems().addAll(CollectionListManager.getInstance().getTitles());
    }

    public Parent create() {
        return root;
    }
}

