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

import common.SceneLoader;
import model.Hourglass;
import utils.WordListManager;
import views.MasterModeGameView;

import java.util.List;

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
    private ComboBox<String> themeList;

    @FXML
    private CheckBox timeLimit;

    @FXML
    private HBox invinsibleHbox;

    @FXML
    private TextField reflexionTime;

    @FXML
    public void initialize() {
        // permet d'afficher la ligne invisible lorsqu'on coche la checkBox
        timeLimit.selectedProperty().addListener((observable, oldValue, newValue) -> {
            invinsibleHbox.setVisible(newValue);
            invinsibleHbox.setManaged(newValue);
        });

        // remplir la liste déroulante des thèmes
        List<String> themes = WordListManager.getInstance().getTitles();
        themeList.getItems().addAll(themes);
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

        //Récupération des champs pour les envoyer dans GameParameters lorsqu'on appuie sur le bouton Next
        String numberPlayersText = this.numberPlayers.getText();
        String gridSizeText = this.gridSize.getText();
        String themeListText = this.themeList.getValue();
        boolean checkBoxClicked = this.timeLimit.isSelected();
        String reflexionTimeText = checkBoxClicked ? reflexionTime.getText() : "N/A";

        int numberPlayersInt = Integer.parseInt(numberPlayersText);
        int gridSizeInt = Integer.parseInt(gridSizeText);

        Integer reflexionTimeInt;
        if (checkBoxClicked) {
            reflexionTimeInt = Integer.parseInt(reflexionTimeText);
        }
        else{
            reflexionTimeInt = null;
        }

        Hourglass hourglass = null;
        if (checkBoxClicked) {
            hourglass = new Hourglass(reflexionTimeInt * 1000);
        }
        GameParameters parameters = new GameParameters(numberPlayersInt, gridSizeInt, themeListText, checkBoxClicked, reflexionTimeInt, hourglass);
        Game game = new Game(parameters);
        MasterModeGameView gameView = new MasterModeGameView(mainApp, game);
        mainApp.setSceneContent(gameView.create());
    }

}
