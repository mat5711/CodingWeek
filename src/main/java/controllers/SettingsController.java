package controllers;

import common.GameParameters;
import gameInterface.MainApp;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.CheckBox;
import javafx.scene.control.ComboBox;
import javafx.scene.control.TextField;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import model.Game;


public class SettingsController {

    private final MainApp mainApp;

    public SettingsController(MainApp mainApp) {
        this.mainApp = mainApp;
    }

    @FXML
    private Button exitButton;

    @FXML
    private TextField gridSize;

    @FXML
    private TextField numberPlayers;

    @FXML
    private Button nextPageButton;

    @FXML
    private VBox centerVbox;

    @FXML
    private Button previousPageButton;

    @FXML
    private ComboBox<?> themeList;

    @FXML
    private CheckBox timeLimit;

    @FXML
    private HBox invinsibleHbox;

    @FXML
    public void initialize() {
        // permet d'afficher la ligne invisible lorsqu'on coche la checkBox
        timeLimit.selectedProperty().addListener((observable, oldValue, newValue) -> {
            invinsibleHbox.setVisible(newValue);
            invinsibleHbox.setManaged(newValue);
        });
    }

    @FXML
    void onExit(ActionEvent event) {
        System.exit(0);
    }

    @FXML
    void onGridSize(ActionEvent event) {

    }

    @FXML
    void onNumberPlayers(ActionEvent event) {

    }

    @FXML
    void onPreviousPage(ActionEvent event) {
        mainApp.setSceneContent(views.GameModeView.create(mainApp));
    }

    @FXML
    void onThemeList(ActionEvent event) {

    }

    @FXML
    void onTimeLimit(ActionEvent event) {

    }

    @FXML
    void onNextPage(ActionEvent event) {
        GameParameters gameParameters = new GameParameters();
        Game game = new Game(gameParameters);
        mainApp.setSceneContent(views.MasterModeGameView.create(mainApp, game));
    }

}
