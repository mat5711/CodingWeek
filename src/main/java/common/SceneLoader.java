package common;



import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;

import java.io.IOException;

public class SceneLoader {

    public static Parent loadFXML(String fxmlFile, Object controller) {
        FXMLLoader loader = new FXMLLoader(SceneLoader.class.getResource("/views/" + fxmlFile));
        loader.setController(controller);
        try {
            return loader.load();
        } catch (IOException e) {
            throw new RuntimeException("Unable to load FXML file: " + fxmlFile, e);
        }
    }
}

