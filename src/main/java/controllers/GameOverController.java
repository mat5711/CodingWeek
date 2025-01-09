package controllers;

import common.GameModes;
import common.GameParameters;
import gameInterface.MainApp;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.*;

public class GameOverController {

    private final MainApp mainApp;

    /**
     * Le message à afficher
     */
    private String customMessageToDisplay;

    public GameOverController(MainApp mainApp, String customMessageToDisplay) {
        this.mainApp = mainApp;
        this.customMessageToDisplay = customMessageToDisplay;
    }

    @FXML
    private Label customMessageLabel;

    @FXML
    public void initialize() {
        if (customMessageToDisplay != null) {
            customMessageLabel.setText(customMessageToDisplay);
        }
    }

    @FXML
    public void onBackToMenuClicked() {
        mainApp.setSceneContent(views.MainMenuView.create(mainApp));
    }


}
