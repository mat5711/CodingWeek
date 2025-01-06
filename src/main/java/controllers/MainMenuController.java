package controllers;

import common.SceneLoader;
import gameInterface.MainApp;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import views.WordlistPickerView;

public class MainMenuController {

    private final MainApp mainApp;

    public MainMenuController(MainApp mainApp) {
        this.mainApp = mainApp;
    }

    @FXML
    private Label gameTitle;

    @FXML
    private Button editButton;

    @FXML
    private Button exitButton;

    @FXML
    private Button playButton;

    @FXML
    public void initialize() {

        //quitButton.setOnAction(e -> System.exit(0));
    }

    @FXML
    public void onPlay(ActionEvent event) {
        mainApp.setSceneContent(views.GameModeView.create(mainApp));
    }

    @FXML
    public void onExitButton() {
        System.exit(0);
    }

    @FXML
    public void onEdit() {
        WordlistPickerView wordlistPickerView = new WordlistPickerView(mainApp);
        mainApp.setSceneContent(wordlistPickerView.create());
        //mainApp.setSceneContent(views.WordlistEditorView.create(mainApp));
    }

}
