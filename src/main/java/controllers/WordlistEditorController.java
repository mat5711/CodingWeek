package controllers;

import common.PopupUtil;
import gameInterface.MainApp;
import javafx.fxml.FXML;
import javafx.scene.control.Alert;
import javafx.scene.control.Label;
import javafx.scene.control.ListView;
import javafx.scene.control.TextField;
import javafx.event.ActionEvent;
import model.WordList;
import utils.WordListManager;
import views.WordlistPickerView;

import java.util.ArrayList;
import java.util.List;

/**
 * Associé à la vue WordlistEditor.fxml, ce contrôleur permet de gérer l'édition des listes de mots.
 * - Ajouter un mot (manuel)
 * - Ajouter des mots (importer depuis un fichier texte)
 * - Supprimer un mot
 * - Modifier un mot
 */
public class WordlistEditorController {
    private MainApp mainApp;
    private WordList wordList;

    public WordlistEditorController(MainApp mainApp, WordList wordList) {
        this.mainApp = mainApp;
        this.wordList = wordList;
        if(titleField != null) {
            wordList.setTitle(titleField.getText());
        }
        WordListManager.getInstance().addWordlist(wordList);
    }


    @FXML
    private ListView<TextField> wordListListView;

    @FXML
    private TextField titleField;

    @FXML
    public void initialize() {
        // Initialisation de la liste des mots
        for (String word : wordList.getWords()) {
            TextField textField = new TextField(word);
            wordListListView.getItems().add(textField);
        }
    }

    @FXML
    private Label amountOfWordsLabel;


    /**
     * Ajoute un textfield vide à la liste actuelle
     * @param event
     */
    @FXML
    void onAddButtonClicked(ActionEvent event) {
        TextField textField = new TextField();
        wordListListView.getItems().add(textField);
    }

    @FXML
    void onExportButtonClicked(ActionEvent event) {
        wordList.saveWordList();
    }

    @FXML
    void onImportButtonClicked(ActionEvent event) {

    }

    @FXML
    void onRemoveButtonClicked(ActionEvent event) {
        TextField selectedTextField = wordListListView.getSelectionModel().getSelectedItem();
        wordListListView.getItems().remove(selectedTextField);
    }

    @FXML
    void onSaveButtonClicked(ActionEvent event) {
        List<String> invalidWords = new ArrayList<>();
        List<String> words = new ArrayList<>();
        for(TextField textField :wordListListView.getItems()){
            String word = textField.getText();
            words.add(word);
            if(!WordListManager.getInstance().isValidWord(word)){
                invalidWords.add(word);
            }
        }
        if(!invalidWords.isEmpty()){
            showInvalidWordAlert(invalidWords);
        }
        else{
            wordList.setTitle(titleField.getText());
            wordList.setWords(words);
            WordListManager.getInstance().updateWordList(wordList);
        }
    }

    /**
     * Ouvre une fenêtre d'alerte affichant qu'il est impossible de sauvegarder la wordlist
     * car il y a des mots incorrects dans la liste
     */
    private void showInvalidWordAlert(List<String> invalidWords) {
        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.setTitle("Mots invalides");
        alert.setHeaderText("La wordlist contient des mots invalides");
        StringBuilder builder = new StringBuilder();
        builder.append("Impossible de sauvegarder la liste car les mots suivants sont invalides:\n");
        for(String word : invalidWords){
            builder.append(word).append("\n");
        }
        alert.setContentText(builder.toString());
        alert.showAndWait();
    }

    @FXML
    void onTitleModified(ActionEvent event) {
        wordList.setTitle(wordListListView.getSelectionModel().getSelectedItem().getText());
    }

    @FXML
    void onBackButtonClicked(ActionEvent event) {
        if (PopupUtil.sureToContinue()) {
            WordlistPickerView wordlistPickerView = new WordlistPickerView(mainApp);
            mainApp.setSceneContent(wordlistPickerView.create());
        }

    }
}
