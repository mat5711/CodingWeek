package controllers;

import gameInterface.MainApp;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.ListView;
import model.WordList;
import utils.WordListManager;
import views.WordlistEditorView;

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
        wordlistNamesListView.getItems().clear();
        for (String word : WordListManager.getInstance().getTitles()) {
            wordlistNamesListView.getItems().add(word);
        }
        wordlistNamesListView.getSelectionModel().selectFirst();
    }

    @FXML
    public void onExit(ActionEvent event) {
        System.exit(0);
    }

    @FXML
    public void onPreviousPage(ActionEvent event) {
        mainApp.setSceneContent(views.MainMenuView.create(mainApp));
    }

    /**
     * Permet de récupèrer la WordList qui est sélectionné
     * @return La WordList sélectionné
     */
    public WordList getSelectedWordlist() {
        String selectedList = wordlistNamesListView.getSelectionModel().getSelectedItem();
        return WordListManager.getInstance().getWordList(selectedList);
    }

    @FXML
    void onDeleteListClicked(ActionEvent event) {
        WordList wordList = getSelectedWordlist();
        WordListManager.getInstance().deleteWordList(wordList);
    }

    @FXML
    void onEditListClicked(ActionEvent event) {
        WordList wordList = getSelectedWordlist();
        WordlistEditorView wordlistEditorView = new WordlistEditorView(mainApp, wordList);
        mainApp.setSceneContent(wordlistEditorView.create());
    }

    @FXML
    void onNewListClicked(ActionEvent event) {
        WordlistEditorView wordlistEditorView = new WordlistEditorView(mainApp);

        mainApp.setSceneContent(wordlistEditorView.create());
    }
}
