package gameInterface;


import javafx.application.Application;
import javafx.application.Platform;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.layout.Pane;
import javafx.scene.media.Media;
import javafx.scene.media.MediaPlayer;
import javafx.scene.text.Font;
import javafx.stage.Stage;


public class MainApp extends Application {

    private Stage primaryStage;
    private MediaPlayer mediaPlayer;

    @Override
    public void start(Stage primaryStage) {

        try {
            // Charger la police personnalisée
            Font customFont = Font.loadFont(getClass().getResourceAsStream("/assets/CodenameCoderFree4F-Bold.ttf"), 20);
            if (customFont == null) {
                System.err.println("Impossible de charger la police personnalisée");
            }
        } catch (Exception e) {
            System.err.println("Erreur lors du chargement de la police: " + e.getMessage());
            e.printStackTrace();
        }

        try {
            String musicPath = getClass().getResource("/song/breitsong.mp3").toExternalForm();
            Media media = new Media(musicPath);
            mediaPlayer = new MediaPlayer(media);
            mediaPlayer.setCycleCount(MediaPlayer.INDEFINITE);
            //mediaPlayer.play();
        } catch (Exception e) {
            e.printStackTrace();
            System.err.println("Erreur lors du chargement ou de la lecture de la musique." + e.getMessage());
        }



        this.primaryStage = primaryStage;
        primaryStage.setTitle("Game Interface");

        // Charger et définir le contenu de la scène avec le CSS
        setSceneContent(views.MainMenuView.create(this));
        primaryStage.show();
    }

    public void setSceneContent(Parent parent) {
        Scene scene = new Scene(parent);

        // Ajouter le fichier CSS
        String cssPath = getClass().getResource("/styles/Styles.css").toExternalForm();
        scene.getStylesheets().add(cssPath);

        Platform.runLater(() -> {
            primaryStage.setScene(scene);
            // set size
            primaryStage.setWidth(1200);
            primaryStage.setHeight(800);
        });
    }

    public static void main(String[] args) {
        launch(args);
    }

    public Stage getPrimaryStage() {
        return primaryStage;
    }
}
