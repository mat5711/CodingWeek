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
import model.WordList;

import java.io.ByteArrayInputStream;
import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * Controller permettant de gérer une ImageList
 */
public class ImageListEditorController extends CollectionListEditorController {

    /**
     * La liste d'image que l'on va pouvoir gérer
     */
    private ImageList imageList;
    private Map<ImageView, Long> imageViewToId;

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
        this.imageViewToId = new HashMap<>();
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
        System.out.println("initialize begin");
        System.out.println("Début de l'initialisation");
        System.out.println("ImageList title: " + imageList.getTitle());
        System.out.println("ImageList ID: " + imageList.getImageIds());
        System.out.println("--------------------------------------------");



        try{
            listContainer.getItems().clear();

            //List<Long> ids = ImageDataManager.getInstance().getAllImageIds();

            //TODO <3 <3 <3 <3 <3 <3 <3 <3 <3 <3 <3 <3 <3 <3 <3 <3 <3 <3 <3 <3 <3 <3 <3 <3 <3 <3 <3 <3 <3 <3 <3 <3
            List<Long> ids = ImageDataManager.getInstance().getImageIdsFromTitle(imageList.getTitle()); //TODO  <3
            //TODO <3 <3 <3 <3 <3 <3 <3 <3 <3 <3 <3 <3 <3 <3 <3 <3 <3 <3 <3 <3 <3 <3 <3 <3 <3 <3 <3 <3 <3 <3 <3 <3

            System.out.println("initialize ids" + ids);




            for (Long id : ids) {
                System.out.println("id " + id);
                //System.out.println("ImageList ID: " + imageList.getImageIds().getFirst());
                System.out.println("if = " + imageList.getImageIds().contains(id));








                if (true) {
                    StoredImage storedImage = ImageDataManager.getInstance().getImage(id);
                    if (storedImage != null) {
                        ByteArrayInputStream bis = new ByteArrayInputStream(storedImage.getData());
                        Image image = new Image(bis);
                        ImageView imageView = new ImageView(image);

                        imageView.setFitHeight(100);
                        imageView.setPreserveRatio(true);



                        listContainer.getItems().add(imageView);
                        imageViewToId.put(imageView, id);
                    } else {
                        System.out.println("IMAGE NOT FOUND");
                    }
                    titleField.setText(imageList.getTitle());
                    updateItemCount();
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
    void onSaveButtonClicked(ActionEvent event) throws SQLException {
        if(alreadyContainThisTitle()){
            showAlertInvalidTitle();
        }
        else{
            justCreated = false;
            if(titleField.getText() != null) {
                imageList.setTitle(titleField.getText());

                // S'assurer que la liste des IDs correspond aux images affichées
                List<Long> currentIds = new ArrayList<>();
                for (ImageView imageView : listContainer.getItems()) {
                    Long id = imageViewToId.get(imageView);
                    if (id != null) {
                        currentIds.add(id);
                    }
                }
                System.out.println("Ids before merge: " + currentIds);

                System.out.println("<3 <3 <3 <3 <3 <3 <3 <3 <3 <3 <3 <3 <3 <3 <3 <3 <3 <3");
                List<Long> oldsIds = ImageDataManager.getInstance().getImageIdsFromTitle(imageList.getTitle());
                System.out.println("<3 <3 <3 <3 <3 <3 <3 <3 <3 <3 <3 <3 <3 <3 <3 <3 <3 <3");


                List<Long> mergedIds = new ArrayList<>(oldsIds);
                for (Long id : currentIds) {
                    if (!mergedIds.contains(id)) {
                        mergedIds.add(id);
                    }
                }

                imageList.setImageIds(mergedIds);

                System.out.println("Ids after merged" + imageList.getImageIds());





                try {
                    ImageDataManager.getInstance().save(imageList);
                    showSuccessAlert("Sauvegarde réussie", "La liste d'images a été sauvegardée avec succès.");
                } catch (Exception e) {
                    e.printStackTrace();
                    showErrorAlert("Erreur de sauvegarde", e.getMessage());
                }


            } else {
                System.out.println("textfield text is null");
            }
        }



    }

    @FXML
    void onRemoveButtonClicked(ActionEvent event) {
        ImageView selectedTextField = listContainer.getSelectionModel().getSelectedItem();
        System.out.println("URL: " + selectedTextField.getImage());
        System.out.println("ID: " + imageViewToId.get(selectedTextField));
        try{
            ImageDataManager.getInstance().deleteImage(imageViewToId.get(selectedTextField));
        } catch (SQLException e) {
            System.out.println("SQLException: " + e.getMessage());
        }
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

        File selectedFile = fileChooser.showOpenDialog(mainApp.getPrimaryStage());
        if (selectedFile != null) {
            try {
                Path path = selectedFile.toPath();
                Long id = ImageDataManager.getInstance().saveImage(path);

                // Ajouter la nouvelle image à la vue
                StoredImage storedImage = ImageDataManager.getInstance().getImage(id);
                ByteArrayInputStream bis = new ByteArrayInputStream(storedImage.getData());
                Image image = new Image(bis);
                ImageView imageView = new ImageView(image);
                imageView.setFitWidth(100);
                imageView.setFitHeight(100);
                imageView.setPreserveRatio(true);

                listContainer.getItems().add(imageView);
                imageViewToId.put(imageView, id);
                updateItemCount();

            } catch(Exception e) {
                e.printStackTrace();
                showErrorAlert("Erreur lors de l'ajout de l'image", e.getMessage());
            }
        }
    }

    private void updateItemCount() {
        amountOfItemsLabel.setText(listContainer.getItems().size() + " images");
    }
    private void showErrorAlert(String title, String message) {
        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.setTitle(title);
        alert.setContentText(message);
        alert.showAndWait();
    }

    private void showSuccessAlert(String title, String message) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle(title);
        alert.setContentText(message);
        alert.showAndWait();
    }

}
