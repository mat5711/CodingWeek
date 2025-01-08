package controllers;

import common.JsonValidator;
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
import model.ImageList;
import model.WordList;
import utils.CollectionListManager;
import views.CollectionPickerView;
import views.WordlistEditorView;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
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
        for (String word : wordList.getItems()) {
            TextField textField = new TextField(word);
            collectionListListView.getItems().add(textField);
        }
        titleField.setText(wordList.getTitle());
        amountOfItemsLabel.setText(collectionListListView.getItems().size() + " words");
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
            String forcedFileName = fileToSave.getParent() + File.separator + wordList.getTitle() + ".json";
            wordList.saveCollection(forcedFileName);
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
            try{
                String jsonContent = new String(Files.readAllBytes(selectedFile.toPath()));
                if(JsonValidator.isValidJson(jsonContent)) {
                    WordList wl = WordList.loadWordList(selectedFile.getPath());
                    wordList = wl;
                    initialize();
                }
                else{
                    showAlertInvalidJSON();
                }
            }
            catch (IOException e){
                showAlertCantReadJSON();
            }
        }
    }

    @FXML
    void onSaveButtonClicked(ActionEvent event) {
        ArrayList<String> invalidWords = new ArrayList<>();
        ArrayList<String> words = new ArrayList<>();
        for(TextField textField :collectionListListView.getItems()){
            String word = textField.getText();
            words.add(word);
            if(!CollectionListManager.getInstance().isValidWord(word)){
                invalidWords.add(word);
            }
        }
        // Vérifie la validée des mots
        if(!invalidWords.isEmpty()){
            showInvalidWordAlert(invalidWords);
        }
        else{
            // Vérifie l'unicité des mots
            ArrayList<String> duplicates = wordList.getDuplicates();
            if(duplicates != null){
                showAlertDuplicateElement(duplicates);
            }
            else{
                // Vérifie l'unicité du titre
                updateTitle();
                if(justCreated && CollectionListManager.getInstance().containCollectionListWithThisTitle(wordList.getTitle())){
                    showAlertInvalidTitle();
                }
                // Si toutes les vérifications ont été passées
                else{
                    justCreated = false;
                    wordList.setItems(words);
                    wordList.saveCollection();
                    CollectionListManager.getInstance().loadAllCollectionLists();
                }
            }
        }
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
