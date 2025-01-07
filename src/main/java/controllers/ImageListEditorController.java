package controllers;

import common.PopupUtil;
import gameInterface.MainApp;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.Alert;
import javafx.scene.control.TextField;
import javafx.stage.FileChooser;
import javafx.stage.Stage;
import model.ImageList;
import utils.CollectionListManager;
import views.CollectionPickerView;

import java.io.File;
import java.util.ArrayList;
import java.util.List;

/**
 * Controller permettant de gérer une ImageList
 */
public class ImageListEditorController extends CollectionListEditorController {

    /**
     * La liste d'image que l'on va pouvoir gérer
     */
    private ImageList imageList;

    /**
     * Le constructeur par défaut
     * @param mainApp L'application principale
     */
    public ImageListEditorController(MainApp mainApp) {
        super(mainApp);
        updateTitle();
        CollectionListManager.getInstance().addImageList(imageList);
    }

    /**
     * Le constructeur avec imageList associée
     * @param mainApp L'application principale
     * @param imageList L'imageList associée
     */
    public ImageListEditorController(MainApp mainApp, ImageList imageList) {
        super(mainApp);
        this.imageList = imageList;
        updateTitle();
        CollectionListManager.getInstance().addImageList(imageList);
    }

    /**
     * Met à jour le titre selon ce qui est dans le TextField correspondant
     */
    private void updateTitle(){
        if(titleField != null) {
            imageList.setTitle(titleField.getText());
            titleField.setText(imageList.getTitle());
        }
    }

    @FXML
    public void initialize() {
        for (String filePath : imageList.getItems()) {
            TextField textField = new TextField(filePath);
            collectionListListView.getItems().add(textField);
        }
        titleField.setText(imageList.getTitle());
        amountOfItemsLabel.setText(collectionListListView.getItems().size() + " items");
    }


    /**
     * Ajoute un textfield vide à la liste actuelle
     * @param event
     */
    @FXML
    void onAddButtonClicked(ActionEvent event) {
        TextField textField = new TextField();
        collectionListListView.getItems().add(textField);
        amountOfItemsLabel.setText(collectionListListView.getItems().size() + " items");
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
        fileChooser.setInitialFileName(imageList.getTitle()+".json");
        File fileToSave = fileChooser.showSaveDialog(stage);
        if (fileToSave != null) {
            imageList.saveCollection(fileToSave.getPath());
        }
    }

    @FXML
    void onImportButtonClicked(ActionEvent event) {
        Stage stage = (Stage) ((javafx.scene.Node) event.getSource()).getScene().getWindow();
        FileChooser fileChooser = new FileChooser();
        fileChooser.setTitle("Importer une liste d'images");
        fileChooser.getExtensionFilters().addAll(
                new FileChooser.ExtensionFilter("Fichiers JSON", "*.json")
        );
        File selectedFile = fileChooser.showOpenDialog(stage);
        if(selectedFile != null) {
            ImageList wl = ImageList.loadImageList(selectedFile.getPath());
            System.out.println("Collection importée:");
            System.out.println("----Collection d'images----");
            System.out.println("Titre: " + wl.getTitle());
            System.out.println("Items: " + wl.getItems());
            CollectionListManager.getInstance().addImageList(wl);
            imageList = wl;
            initialize();
        }
    }

    @FXML
    void onRemoveButtonClicked(ActionEvent event) {
        TextField selectedTextField = collectionListListView.getSelectionModel().getSelectedItem();
        collectionListListView.getItems().remove(selectedTextField);
        amountOfItemsLabel.setText(collectionListListView.getItems().size() + " items");
    }

    @FXML
    void onSaveButtonClicked(ActionEvent event) {
        ArrayList<String> invalidFilePaths = new ArrayList<>();
        ArrayList<String> filePaths = new ArrayList<>();
        for(TextField textField :collectionListListView.getItems()){
            String filepath = textField.getText();
            filePaths.add(filepath);
            if(!ImageList.checkFilePath(filepath)){
                invalidFilePaths.add(filepath);
            }
        }
        if(!invalidFilePaths.isEmpty()){
            showInvalidWordAlert(invalidFilePaths);
        }
        else{
            updateTitle();
            imageList.setItems(filePaths);
            imageList.saveCollection();
            CollectionListManager.getInstance().loadAllCollectionLists();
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
        imageList.setTitle(collectionListListView.getSelectionModel().getSelectedItem().getText());
    }

    @FXML
    void onBackButtonClicked(ActionEvent event) {
        //if (PopupUtil.sureToContinue()) {
            CollectionPickerView collectionPickerView = new CollectionPickerView(mainApp);
            mainApp.setSceneContent(collectionPickerView.create());
        //}

    }
}
