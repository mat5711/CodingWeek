package common.sql;



import javafx.application.Application;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.VBox;
import javafx.stage.FileChooser;
import javafx.stage.Stage;
import java.io.ByteArrayInputStream;
import java.nio.file.Path;




import java.util.List;

public class ImageTest extends Application {

    private ImageDataManager imageManager;
    private VBox imageGallery; // Pour afficher toutes les images

    @Override
    public void start(Stage stage) {
        imageManager = ImageDataManager.shared();

        // Créer l'interface
        VBox root = new VBox(10); // 10 pixels de spacing
        root.setStyle("-fx-padding: 10;");

        // Galerie pour afficher les images
        imageGallery = new VBox(10);

        // Boutons
        Button saveButton = new Button("Sauvegarder une image PNG");
        Button loadAllButton = new Button("Charger toutes les images");

        // Ajouter les événements
        saveButton.setOnAction(e -> saveImage(stage));
        loadAllButton.setOnAction(e -> loadAllImages());

        // Ajouter les composants à la scène
        root.getChildren().addAll(saveButton, loadAllButton, imageGallery);

        // Créer et afficher la scène
        Scene scene = new Scene(root, 600, 400);
        stage.setTitle("Test Stockage Image");
        stage.setScene(scene);
        stage.show();
    }

    private void saveImage(Stage stage) {
        try {
            // Ouvrir un sélecteur de fichier
            FileChooser fileChooser = new FileChooser();
            fileChooser.getExtensionFilters().add(
                    new FileChooser.ExtensionFilter("PNG Files", "*.png")
            );

            java.io.File file = fileChooser.showOpenDialog(stage);
            if (file != null) {
                // Sauvegarder l'image dans la DB
                Path imagePath = file.toPath();
                Long imageId = imageManager.saveImage(imagePath);

                if (imageId != null) {
                    System.out.println("Image sauvegardée avec l'ID: " + imageId);
                    loadAllImages(); // Recharger la galerie pour inclure la nouvelle image
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
            System.out.println("Erreur lors de la sauvegarde: " + e.getMessage());
        }
    }

    private void loadAllImages() {
        try {
            imageGallery.getChildren().clear(); // Vider la galerie avant de recharger

            // Charger toutes les images depuis la DB
            List<Long> imageIds = imageManager.getAllImageIds(); // Ajoutez cette méthode dans `ImageDataManager`

            for (Long imageId : imageIds) {
                StoredImage storedImage = imageManager.getImage(imageId);
                if (storedImage != null) {
                    ByteArrayInputStream bis = new ByteArrayInputStream(storedImage.getData());
                    Image image = new Image(bis);
                    ImageView imageView = new ImageView(image);
                    imageView.setFitWidth(100);
                    imageView.setFitHeight(100);
                    imageView.setPreserveRatio(true);

                    // Ajouter l'image à la galerie
                    imageGallery.getChildren().add(imageView);
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
            System.out.println("Erreur lors du chargement des images: " + e.getMessage());
        }
    }

    public static void main(String[] args) {
        launch(args);
    }
}




