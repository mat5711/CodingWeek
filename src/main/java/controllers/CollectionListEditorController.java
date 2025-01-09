package controllers;

import gameInterface.MainApp;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.Alert;
import javafx.scene.control.Label;
import javafx.scene.control.ListView;
import javafx.scene.control.TextField;
import views.CollectionPickerView;

import java.util.ArrayList;

/**
 * Classe abstraite permettant de gérer les controllers pour la partie gestion d'une collection
 * dans le jeu par l'utilisateur
 */
public abstract class CollectionListEditorController {

    /**
     * Boolean permettant de savoir si la collection vient d'être crée et donc qu'il va falloir vérifier
     * que le titre donné soit bien unique
     */
    protected boolean justCreated;

    protected MainApp mainApp;

    @FXML
    protected TextField titleField;

    @FXML
    protected Label amountOfItemsLabel;

    @FXML
    protected ListView<TextField> collectionListListView;

    protected CollectionListEditorController(MainApp mainApp, boolean justCreated) {
        this.mainApp = mainApp;
        this.justCreated = justCreated;
    };

    /**
     * Ajoute un textfield vide à la liste actuelle
     * @param event
     */
    @FXML
    void onAddButtonClicked(ActionEvent event) {
        TextField textField = new TextField();
        textField.setId("collection-iterable-textfield");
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

    /**
     * Affiche une fenêtre d'alerte lorsque l'utilisateur essaie de sauvegarder une collection avec des
     * éléments en doubles
     * @param duplicates La liste des éléments qui sont au moins présents deux fois
     */
    protected void showAlertDuplicateElement(ArrayList<String> duplicates){
        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.setTitle("Items incorrects");
        alert.setHeaderText("La collection possède des doublons");
        StringBuilder builder = new StringBuilder();
        builder.append("Impossible de sauvegarder la collection car il y a des items présents au moins deux fois" +
                "alors que chaque élément d'une collection doit être unique.\n" +
                "Voilà la liste des éléments présents au moins deux fois:\n");
        for(String duplicate: duplicates){
            builder.append(duplicate).append("\n");
        }
        alert.setContentText(builder.toString());
        alert.showAndWait();
    }

    /**
     * Affiche une fenêtre d'alerte lorsque le fichier que l'utilisateur essaie d'importer est illisible
     */
    protected void showAlertCantReadJSON(){
        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.setTitle("Fichier incorrect");
        alert.setHeaderText("Impossible de lire le fichier");
        alert.setContentText("Le fichier est illisible. Veuillez vérifier le format et le contenu du fichier.");
        alert.showAndWait();
    }

    /**
     * Affiche une fenêtre d'alerte lorsque le fichier que l'utilisateur essaie d'importer est illisible
     */
    protected void showAlertInvalidJSON(){
        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.setTitle("Fichier JSON incompatible");
        alert.setHeaderText("Impossible de charger le fichier car il est incompatible avec notre jeu");
        alert.setContentText("Le fichier est incompatible. Veuillez vérifier le format et le contenu du fichier.\n");
        alert.showAndWait();
    }

    @FXML
    public void onExit(ActionEvent event) {
        System.exit(0);
    }


}
