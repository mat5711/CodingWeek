package controllers;

import gameInterface.MainApp;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.Alert;
import javafx.scene.control.Label;
import javafx.scene.control.ListView;
import javafx.scene.control.TextField;
import views.CollectionPickerView;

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
    };

    /**
     * Ajoute un textfield vide à la liste actuelle
     * @param event
     */
    @FXML
    void onAddButtonClicked(ActionEvent event) {
        TextField textField = new TextField();
        collectionListListView.getItems().add(textField);
        amountOfItemsLabel.setText(collectionListListView.getItems().size() + " words");
    }

    @FXML
    void onRemoveButtonClicked(ActionEvent event) {
        TextField selectedTextField = collectionListListView.getSelectionModel().getSelectedItem();
        collectionListListView.getItems().remove(selectedTextField);
        amountOfItemsLabel.setText(collectionListListView.getItems().size() + " words");
    }

    @FXML
    void onBackButtonClicked(ActionEvent event) {
        CollectionPickerView collectionPickerView = new CollectionPickerView(mainApp);
        mainApp.setSceneContent(collectionPickerView.create());
    }

    /**
     * Lance un pop-up d'alerte car un titre est incorrect lorsqu'on essaie de sauvegarder une collection
     */
    protected void showAlertInvalidTitle(){
            Alert alert = new Alert(Alert.AlertType.ERROR);
            alert.setTitle("Titre incorrect");
            alert.setHeaderText("Une collection avec le même titre existe déjà");
            String content = "Impossible de sauvegarder la collection car le titre est invalide. En effet," +
                    "une autre collection porte déjà ce titre.\n";
            alert.setContentText(content);
            alert.showAndWait();
    }

}
