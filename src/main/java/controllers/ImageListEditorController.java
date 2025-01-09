package controllers;

import common.JsonValidator;
import common.sql.DataManager;
import common.sql.ImageDataManager;
import common.sql.StoredImage;
import gameInterface.MainApp;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.Alert;
import javafx.scene.control.ListView;
import javafx.scene.control.TextField;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.GridPane;
import javafx.stage.FileChooser;
import javafx.stage.Stage;
import model.ImageList;

import java.io.ByteArrayInputStream;
import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.sql.SQLException;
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
    private ListView<ImageView> listContainer;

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
        try{
            listContainer.getItems().clear();
            List<Long> ids = imageList.getIds();
            System.out.println("IDEADQDSODFJKQA : " + ids);
            for (Long id : ids) {
                StoredImage storedImage = ImageDataManager.getInstance().getImage(id);
                if (storedImage != null) {
                    ByteArrayInputStream bis = new ByteArrayInputStream(storedImage.getData());
                    Image image = new Image(bis);
                    ImageView imageView = new ImageView(image);
                    listContainer.getItems().add(imageView);
                } else {
                    System.out.println("IMAGE NOT FOUND");
                }

            }
            titleField.setText(imageList.getTitle());
            amountOfItemsLabel.setText(listContainer.getItems().size() + " items");
        }
        catch(SQLException e){
            System.out.println("SQLException: " + e.getMessage());
        }
    }

    @FXML
    void onSaveButtonClicked(ActionEvent event) {

        if(titleField != null) {
            imageList.setTitle(titleField.getText().toString());
            System.out.println("Ids de ImageList: " + imageList.getIds());
            ImageDataManager.getInstance().save(imageList);
        } else {
            System.out.println("textfield text is null");
        }


    }

    @FXML
    void onRemoveButtonClicked(ActionEvent event) {
        ImageView selectedTextField = listContainer.getSelectionModel().getSelectedItem();
        listContainer.getItems().remove(selectedTextField);
        amountOfItemsLabel.setText(listContainer.getItems().size() + " words");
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

    /**
     * Ajoute un textfield vide à la liste actuelle
     * @param event
     */
    @FXML
    void onAddButtonClicked(ActionEvent event) {
        FileChooser fileChooser = new FileChooser();
        fileChooser.setTitle("Choisir une image");
        fileChooser.getExtensionFilters().addAll(
                new FileChooser.ExtensionFilter("Images", "*.png", "*.jpg", "*.jpeg", "*.gif")
        );
        Path path = Path.of(fileChooser.showOpenDialog(mainApp.getPrimaryStage()).getPath());
        System.out.println("Path: " + path);
        try{
            Long id = ImageDataManager.getInstance().saveImage(path);

            imageList.addId(id);
            listContainer.getItems().clear();
            initialize();
            System.out.println("Imagelist id: " + imageList.getImageIds());
        }
        catch(Exception e){
            e.printStackTrace();
        }
    }
}
