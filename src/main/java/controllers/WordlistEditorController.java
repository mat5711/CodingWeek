package controllers;

import common.PopupUtil;
import common.WordChecker;
import common.sql.DataManager;
import common.sql.ImageDataManager;
import gameInterface.MainApp;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.Alert;
import javafx.scene.control.ListView;
import javafx.scene.control.TextField;
import javafx.event.ActionEvent;
import model.ImageList;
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
    protected ListView<TextField> wordListListView;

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
            wordListListView.getItems().add(textField);
        }
        titleField.setText(wordList.getTitle());
        amountOfItemsLabel.setText(wordListListView.getItems().size() + " words");
    }

    /**
     * Vérifie la validité des mots dans la wordlists
     * @return Vrai si tous les mots de la wordlists sont corrects, faux sinon
     */
    private boolean checkWordsValidity() {
        ArrayList<String> invalidWords = new ArrayList<>();
        for (TextField textField : wordListListView.getItems()) {
            if (!WordChecker.isValidWord(textField.getText())) {
                invalidWords.add(textField.getText());
            }
        }
        if (!invalidWords.isEmpty()) {
            StringBuilder builder = new StringBuilder();
            builder.append("Sauvegarde impossible car les mots suivants sont incorrects: \n");
            for (String word : invalidWords) {
                builder.append("-" + word + "\n");
            }
            PopupUtil.basicInformation(builder.toString());
            return false;
        }
        else{
            return true;
        }
    }

    @FXML
    void onSaveButtonClicked(ActionEvent event) {
        String title = titleField.getText();
        if(alreadyContainThisTitle()){
            showAlertInvalidTitle();
        }
        else{
            if(checkWordsValidity()){
                justCreated = false;
                wordList.setTitle(titleField.getText());
                ArrayList<String> words = new ArrayList<>();
                for(TextField textField : wordListListView.getItems()) {
                    words.add(textField.getText());
                }
                wordList.setWords(words);
                DataManager.getInstance().save(wordList);
            }
        }
    }

    @FXML
    void onRemoveButtonClicked(ActionEvent event) {
        TextField selectedTextField = wordListListView.getSelectionModel().getSelectedItem();
        wordListListView.getItems().remove(selectedTextField);
        amountOfItemsLabel.setText(wordListListView.getItems().size() + " words");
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
        wordList.setTitle(wordListListView.getSelectionModel().getSelectedItem().getText());
    }

    /**
     * Ajoute un textfield vide à la liste actuelle
     * @param event
     */
    @FXML
    void onAddButtonClicked(ActionEvent event) {
        TextField textField = new TextField();
        textField.setId("collection-iterable-textfield");
        wordListListView.getItems().add(textField);
        amountOfItemsLabel.setText(wordListListView.getItems().size() + " words");
    }
}
