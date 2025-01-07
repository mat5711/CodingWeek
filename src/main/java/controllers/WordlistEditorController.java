package controllers;

import common.PopupUtil;
import gameInterface.MainApp;
import javafx.fxml.FXML;
import javafx.scene.control.Alert;
import javafx.scene.control.Label;
import javafx.scene.control.ListView;
import javafx.scene.control.TextField;
import javafx.event.ActionEvent;
import javafx.stage.FileChooser;
import javafx.stage.Stage;
import model.WordList;
import utils.WordListManager;
import views.WordlistPickerView;

import java.io.File;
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

    @FXML
    private ListView<TextField> wordListListView;

    @FXML
    private TextField titleField;

    @FXML
    private Label amountOfWordsLabel;

    public WordlistEditorController(MainApp mainApp, WordList wordList) {
        this.mainApp = mainApp;
        this.wordList = wordList;
        updateTitle();
        WordListManager.getInstance().addWordlist(wordList);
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
        amountOfWordsLabel.setText(wordListListView.getItems().size() + " words");
    }


    /**
     * Ajoute un textfield vide à la liste actuelle
     * @param event
     */
    @FXML
    void onAddButtonClicked(ActionEvent event) {
        TextField textField = new TextField();
        wordListListView.getItems().add(textField);
        amountOfWordsLabel.setText(wordListListView.getItems().size() + " words");
    }

    @FXML
    void onExportButtonClicked(ActionEvent event) {
        updateTitle();
        Stage stage = (Stage) ((javafx.scene.Node) event.getSource()).getScene().getWindow();
        FileChooser fileChooser = new FileChooser();
        fileChooser.setTitle("Sauvegarder un fichier");
        fileChooser.getExtensionFilters().addAll(
                new FileChooser.ExtensionFilter("Fichiers json", "*.json")
        );
        fileChooser.setInitialFileName(wordList.getTitle()+".json");
        File fileToSave = fileChooser.showSaveDialog(stage);
        if (fileToSave != null) {
            wordList.saveWordListInDirectory(fileToSave.getPath());
        }
    }

    @FXML
    void onImportButtonClicked(ActionEvent event) {
        Stage stage = (Stage) ((javafx.scene.Node) event.getSource()).getScene().getWindow();
        FileChooser fileChooser = new FileChooser();
        fileChooser.setTitle("Importer une wordlist");
        fileChooser.getExtensionFilters().addAll(
                new FileChooser.ExtensionFilter("Fichiers JSON", "*.json")
        );
        File selectedFile = fileChooser.showOpenDialog(stage);
        if(selectedFile != null) {
            WordList wl = WordList.loadWordList(selectedFile.getPath());
            WordListManager.getInstance().addWordlist(wl);
            wordList = wl;
            initialize();
        }
    }

    @FXML
    void onRemoveButtonClicked(ActionEvent event) {
        TextField selectedTextField = wordListListView.getSelectionModel().getSelectedItem();
        wordListListView.getItems().remove(selectedTextField);
        amountOfWordsLabel.setText(wordListListView.getItems().size() + " words");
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
            updateTitle();
            wordList.setWords(words);
            wordList.saveWordList();
            WordListManager.getInstance().loadAllSavedWordlists();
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
        //if (PopupUtil.sureToContinue()) {
        //    WordlistPickerView wordlistPickerView = new WordlistPickerView(mainApp);
        //    mainApp.setSceneContent(wordlistPickerView.create());
        //}

        PopupUtil.showConfirmationDialog("Confirmation", "Êtes-vous sûr ?", "Voulez-vous continuer ? Les données non sauvegardées seront perdues.", confirmed -> {
            if (confirmed) {
                WordlistPickerView wordlistPickerView = new WordlistPickerView(mainApp);
                mainApp.setSceneContent(wordlistPickerView.create());
            }
        });

    }
}
