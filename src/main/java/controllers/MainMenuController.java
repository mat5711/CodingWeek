package controllers;




import common.SceneLoader;
import gameInterface.MainApp;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.Label;

public class MainMenuController {

    private final MainApp mainApp;

    public MainMenuController(MainApp mainApp) {
        this.mainApp = mainApp;
    }

    @FXML
    private Label gameTitle;

    @FXML
    private Button playButton;

    @FXML
    private Button settingsButton;

    @FXML
    private Button creditsButton;

    @FXML
    private Button quitButton;

    @FXML
    public void initialize() {

        creditsButton.setOnAction(e -> {
            CreditsController creditsController = new CreditsController(mainApp);
            mainApp.setSceneContent(SceneLoader.loadFXML("Credits.fxml", creditsController));
        });

        quitButton.setOnAction(e -> System.exit(0));
    }
}
