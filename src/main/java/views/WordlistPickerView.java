package views;

import common.SceneLoader;
import common.SubjectObserver;
import controllers.WordlistPickerController;
import gameInterface.MainApp;
import javafx.scene.Parent;
import javafx.scene.control.ListView;
import model.WordListManager;

import java.util.ArrayList;
import java.util.List;

public class WordlistPickerView implements SubjectObserver {

    private WordListManager wordListManager = WordListManager.getInstance();

    /**
     * Le parent
     */
    private Parent root;

    public WordlistPickerView(MainApp mainApp) {
        WordListManager.getInstance().addObserver(this);
        root = SceneLoader.loadFXML("wordlistPicker.fxml", new WordlistPickerController(mainApp));
    }

    public void update() {
        System.out.println("WordlistPickerView.update");
        // get the listview
        ListView<String> wordlistNamesListView = (ListView<String>) root.lookup("#wordlistNamesListView");
        wordlistNamesListView.getItems().clear();
        wordlistNamesListView.getItems().addAll(WordListManager.getInstance().getTitles());
    }

    public Parent create() {
        return root;
    }
}

