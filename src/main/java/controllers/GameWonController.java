package controllers;

import gameInterface.MainApp;
import javafx.fxml.FXML;
import javafx.scene.control.Label;

public class GameWonController {

    private final MainApp mainApp;

    /**
     * Le message à afficher
     */
    private String customMessageToDisplay;

    public GameWonController(MainApp mainApp, String customMessageToDisplay) {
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
