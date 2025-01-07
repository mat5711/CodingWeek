package controllers;

import gameInterface.MainApp;
import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.control.ListView;
import javafx.scene.control.TextField;

/**
 * Classe abstraite permettant de gérer les controllers pour la partie gestion d'une collection
 * dans le jeu par l'utilisateur
 */
public abstract class CollectionListEditorController {
    protected MainApp mainApp;

    @FXML
    protected ListView<TextField> collectionListListView;

    @FXML
    protected TextField titleField;

    @FXML
    protected Label amountOfItemsLabel;

    protected CollectionListEditorController(MainApp mainApp) {
        this.mainApp = mainApp;
    }

}
