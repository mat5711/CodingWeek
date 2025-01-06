package controllers;

import gameInterface.MainApp;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.control.ListView;
import javafx.scene.control.TextField;

import java.util.List;

/**
 * Associé à la vue WordlistEditor.fxml, ce contrôleur permet de gérer l'édition des listes de mots.
 * - Ajouter un mot (manuel)
 * - Ajouter des mots (importer depuis un fichier texte)
 * - Supprimer un mot
 * - Modifier un mot
 */
public class WordlistPickerController {
    List<String> worlistNames;
    private MainApp mainApp;

    public WordlistPickerController(MainApp mainApp, List<String> worlistNames) {
        this.worlistNames = worlistNames;
        this.mainApp = mainApp;
    }


    @FXML
    private ListView<String> wordlistNamesListView;

    @FXML
    public void initialize() {
        // Initialisation de la liste des mots
        //wordListListView.getItems().addAll(wordlistFields);
        for (String word : worlistNames) {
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

    }

    @FXML
    void onNewListClicked(ActionEvent event) {
        mainApp.setSceneContent(views.WordlistEditorView.create(mainApp));
    }
}
