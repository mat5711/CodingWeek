package controllers;

import gameInterface.MainApp;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.control.ListView;
import javafx.scene.control.TextField;
import model.WordList;
import utils.WordListManager;

import java.util.List;

/**
 * Associé à la vue WordlistEditor.fxml, ce contrôleur permet de gérer l'édition des listes de mots.
 * - Ajouter un mot (manuel)
 * - Ajouter des mots (importer depuis un fichier texte)
 * - Supprimer un mot
 * - Modifier un mot
 */
public class WordlistPickerController {
    private MainApp mainApp;

    public WordlistPickerController(MainApp mainApp) {
        this.mainApp = mainApp;
    }


    @FXML
    private ListView<String> wordlistNamesListView;

    @FXML
    public void initialize() {
        for (String word : WordListManager.getInstance().getTitles()) {
            wordlistNamesListView.getItems().add(word);
        }
    }

    @FXML
    public void onExit(ActionEvent event) {
        System.exit(0);
    }

    @FXML
    public void onPreviousPage(ActionEvent event) {
        mainApp.setSceneContent(views.MainMenuView.create(mainApp));
    }

    @FXML
    void onDeleteListClicked(ActionEvent event) {

    }

    @FXML
    void onEditListClicked(ActionEvent event) {
        String selectedList = wordlistNamesListView.getSelectionModel().getSelectedItem();
        WordList wordList = WordListManager.getInstance().getWordList(selectedList);
        mainApp.setSceneContent(views.WordlistEditorView.create(mainApp, wordList));
    }

    @FXML
    void onNewListClicked(ActionEvent event) {
        mainApp.setSceneContent(views.WordlistEditorView.create(mainApp));
    }
}
