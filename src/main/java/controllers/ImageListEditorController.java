package controllers;

import common.JsonValidator;
import common.sql.DataManager;
import gameInterface.MainApp;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.Alert;
import javafx.scene.control.ListView;
import javafx.scene.control.TextField;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.stage.FileChooser;
import javafx.stage.Stage;
import model.ImageList;

import java.io.ByteArrayInputStream;
import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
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

    @FXML
    private ListView<ImageView> imageListListView;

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
        for (Long id : imageList.getImageIds()) {
            ByteArrayInputStream bis = new ByteArrayInputStream(imageList.getImageData(id));
            Image image = new Image(bis);
            ImageView imageView = new ImageView(image);
            imageListListView.getItems().add(imageView);
        }
        titleField.setText(imageList.getTitle());
        amountOfItemsLabel.setText(collectionListListView.getItems().size() + " items");
    }

    @FXML
    void onSaveButtonClicked(ActionEvent event) {
        imageList.setTitle(titleField.getText());
        DataManager.getInstance().save(imageList);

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
