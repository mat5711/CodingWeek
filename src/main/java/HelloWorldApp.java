import controllers.WordlistEditor;
import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

public class HelloWorldApp extends Application {
    @Override
    public void start(Stage primaryStage) throws IOException {
        FXMLLoader loader = new FXMLLoader(getClass().getResource("/views/wordListEditor.fxml"));
        WordlistEditor controller = new WordlistEditor(new ArrayList<>(List.of("Hello", "World")));
        loader.setController(controller);
        Parent root = loader.load();
        Scene scene = new Scene(root, 300, 200);


        primaryStage.setTitle("Hello World JavaFX");
        primaryStage.setScene(scene);
        primaryStage.show();
    }

    public static void main(String[] args) {
        launch(args);
    }
}