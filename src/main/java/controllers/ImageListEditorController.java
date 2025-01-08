package controllers;

import common.JsonValidator;
import common.PopupUtil;
import gameInterface.MainApp;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.Alert;
import javafx.scene.control.TextField;
import javafx.stage.FileChooser;
import javafx.stage.Stage;
import model.CollectionList;
import model.ImageList;
import utils.CollectionListManager;
import views.CollectionPickerView;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Paths;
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
     * Le constructeur avec imageList associée
     * @param mainApp L'application principale
     * @param imageList L'imageList associée
     */
    public ImageListEditorController(MainApp mainApp, ImageList imageList, boolean justCreated) {
        super(mainApp, justCreated);
        this.imageList = imageList;
        updateTitle();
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
            String forcedFileName = fileToSave.getParent() + File.separator + imageList.getTitle() + ".json";
            imageList.saveCollection(forcedFileName);
        }
    }

    @FXML
    void onImportButtonClicked(ActionEvent event){
        Stage stage = (Stage) ((javafx.scene.Node) event.getSource()).getScene().getWindow();
        FileChooser fileChooser = new FileChooser();
        fileChooser.setTitle("Importer une liste d'images");
        fileChooser.getExtensionFilters().addAll(
                new FileChooser.ExtensionFilter("Fichiers JSON", "*.json")
        );
        File selectedFile = fileChooser.showOpenDialog(stage);
        if(selectedFile != null) {
            try{
                String jsonContent = new String(Files.readAllBytes(selectedFile.toPath()));
                if(JsonValidator.isValidJson(jsonContent)) {
                    ImageList wl = ImageList.loadImageList(selectedFile.getPath());
                    imageList = wl;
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
        ArrayList<String> invalidFilePaths = new ArrayList<>();
        ArrayList<String> filePaths = new ArrayList<>();
        for(TextField textField :collectionListListView.getItems()){
            String filepath = textField.getText();
            filePaths.add(filepath);
            if(!ImageList.checkFilePath(filepath)){
                invalidFilePaths.add(filepath);
            }
        }
        // Vérifie les mots invalides
        if(!invalidFilePaths.isEmpty()){
            showInvalidWordAlert(invalidFilePaths);
        }
        else{
            // Vérifie les doublons sur les items
            ArrayList<String> duplicates = imageList.getDuplicates();
            if(duplicates != null){
                showAlertDuplicateElement(duplicates);
            }
            else{
                // Vérifie le titre
                updateTitle();
                if(justCreated && CollectionListManager.getInstance().containCollectionListWithThisTitle(imageList.getTitle())){
                    System.out.println(CollectionListManager.getInstance().getTitles());
                    showAlertInvalidTitle();
                }
                else{
                    justCreated = false;
                    imageList.setItems(filePaths);
                    imageList.saveCollection();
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
        alert.setTitle("Liens invalides");
        alert.setHeaderText("La collection de photos contient des liens invalides.");
        StringBuilder builder = new StringBuilder();
        builder.append("Impossible de sauvegarder la liste car les liens suivants sont invalides:\n");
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
}
