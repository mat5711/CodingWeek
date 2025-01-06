package controllers;

import gameInterface.MainApp;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.Label;

public class GameModeController {

    private final MainApp mainApp;

    public GameModeController(MainApp mainApp) {
        this.mainApp = mainApp;
    }



    @FXML
    private Button blitzMode;

    @FXML
    private Button exitButton;

    @FXML
    private Button normalMode;

    @FXML
    private Button previousPageButton;

    @FXML
    private Button soloMode;

    @FXML
    void onBlitzMode(ActionEvent event) {
        mainApp.setSceneContent(views.SettingsView.create(mainApp));
    }

    @FXML
    void onExit(ActionEvent event) {
        System.exit(0);
    }

    @FXML
    void onNormalMode(ActionEvent event) {
        mainApp.setSceneContent(views.SettingsView.create(mainApp));
    }

    @FXML
    void onPreviousPage(ActionEvent event) {
        mainApp.setSceneContent(views.MainMenuView.create(mainApp));

    }

    @FXML
    void onSoloMode(ActionEvent event) {
        mainApp.setSceneContent(views.SettingsView.create(mainApp));
    }



}
