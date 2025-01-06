package controllers;


import gameInterface.MainApp;
import javafx.fxml.FXML;
import javafx.scene.control.Button;

public class CreditsController {

    private MainApp mainApp;

    @FXML
    private Button backButton;

    public CreditsController(MainApp mainApp) {
        this.mainApp = mainApp;
    }

    @FXML
    private void initialize() {
        backButton.setOnAction(e -> mainApp.setSceneContent(views.MainMenuView.create(mainApp)));
    }
}
