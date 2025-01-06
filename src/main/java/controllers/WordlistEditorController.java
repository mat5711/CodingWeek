package controllers;

import common.PopupUtil;
import gameInterface.MainApp;
import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.control.ListView;
import javafx.scene.control.TextField;
import javafx.event.ActionEvent;
import model.WordList;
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

    public WordlistEditorController(MainApp mainApp, WordList wordlist) {
        this.mainApp = mainApp;
        this.wordList = wordlist;
    }


    @FXML
    private ListView<TextField> wordListListView;

    @FXML
    public void initialize() {
        // Initialisation de la liste des mots
        //wordListListView.getItems().addAll(wordlistFields);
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

    }

    @FXML
    void onImportButtonClicked(ActionEvent event) {

    }

    @FXML
    void onRemoveButtonClicked(ActionEvent event) {

    }

    @FXML
    void onSaveButtonClicked(ActionEvent event) {

    }

    @FXML
    void onTitleModified(ActionEvent event) {

    }

    @FXML
    void onBackButtonClicked(ActionEvent event) {
        if (PopupUtil.sureToContinue()) {
            WordlistPickerView wordlistPickerView = new WordlistPickerView(mainApp);
            mainApp.setSceneContent(wordlistPickerView.create());
        }

    }
}
