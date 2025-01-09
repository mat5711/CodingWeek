package controllers;

import common.sql.DataManager;
import gameInterface.MainApp;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.Alert;
import javafx.scene.control.ListView;
import javafx.scene.control.TextField;
import javafx.event.ActionEvent;
import model.Observable;
import model.WordList;

import java.util.ArrayList;
import java.util.List;

/**
 * Associé à la vue WordlistEditor.fxml, ce contrôleur permet de gérer l'édition des listes de mots.
 * - Ajouter un mot (manuel)
 * - Ajouter des mots (importer depuis un fichier texte)
 * - Supprimer un mot
 * - Modifier un mot
 */
public class WordlistEditorController extends CollectionListEditorController{

    private WordList wordList;

    @FXML
    protected ListView<TextField> collectionListListView;

    public WordlistEditorController(MainApp mainApp, WordList wordList, boolean justCreated) {
        super(mainApp,justCreated);
        this.wordList = wordList;
        updateTitle();
    }

    /**
     * Met à jour le titre selon ce qui est dans le TextField correspondant
     */
    private void updateTitle(){
        if(titleField != null) {
            wordList.setTitle(titleField.getText());
            titleField.setText(wordList.getTitle());
        }
    }

    @FXML
    public void initialize() {
        // Initialisation de la liste des mots
        for (String word : wordList.getWords()) {
            TextField textField = new TextField(word);
            collectionListListView.getItems().add(textField);
        }
        titleField.setText(wordList.getTitle());
        amountOfItemsLabel.setText(collectionListListView.getItems().size() + " words");
    }

    @FXML
    void onSaveButtonClicked(ActionEvent event) {
        wordList.setTitle(titleField.getText());
        ArrayList<String> words = new ArrayList<>();
        for(TextField textField : collectionListListView.getItems()) {
            words.add(textField.getText());
        }
        wordList.setWords(words);
        DataManager.getInstance().save(wordList);
    }

    /**
     * Ouvre une fenêtre d'alerte affichant qu'il est impossible de sauvegarder la wordlist
     * car il y a des mots incorrects dans la liste
     */
    private void showInvalidWordAlert(List<String> invalidWords) {
        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.setTitle("Mots invalides");
        alert.setHeaderText("La collection contient des mots invalides");
        StringBuilder builder = new StringBuilder();
        builder.append("Impossible de sauvegarder la collection car les mots suivants sont invalides:\n");
        for(String word : invalidWords){
            builder.append(word).append("\n");
        }
        alert.setContentText(builder.toString());
        alert.showAndWait();
    }

    @FXML
    void onTitleModified(ActionEvent event) {
        wordList.setTitle(collectionListListView.getSelectionModel().getSelectedItem().getText());
    }


}
