package controllers;

import common.GameModes;
import common.GameParameters;
import gameInterface.MainApp;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import model.Game;

import model.Hourglass;
import model.InterfaceConfiguration;
import utils.CollectionListManager;
import views.MasterModeGameView;

import java.util.List;

public class SettingsController {

    private final MainApp mainApp;
    private boolean wordMode;

    /**
     * Le mode de jeu choisi
     */
    private GameModes gameMode;

    public SettingsController(MainApp mainApp, GameModes gameMode) {
        this.mainApp = mainApp;
        this.wordMode = true;
        this.gameMode = gameMode;
    }

    @FXML
    private CheckBox imageOrGameMode;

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
    private CheckBox timeLimitSpy;

    @FXML
    private CheckBox timeLimitPlayer;

    @FXML
    private HBox invinsibleHboxSpy;

    @FXML
    private HBox invinsibleHboxPlayer;

    @FXML
    private TextField reflexionTimeSpy;

    @FXML
    private TextField reflexionTimePlayer;

    @FXML
    public void initialize() {
        // ajouter de la validation sur les champs
        // gridSize, numberPlayers, reflexionTimeSpy, reflexionTimePlayer doivent être des entiers
        gridSize.textProperty().addListener((observable, oldValue, newValue) -> {
            if (!newValue.matches("\\d*")) {
                gridSize.setText(newValue.replaceAll("[^\\d]", ""));
            }
        });

        numberPlayers.textProperty().addListener((observable, oldValue, newValue) -> {
            if (!newValue.matches("\\d*")) {
                numberPlayers.setText(newValue.replaceAll("[^\\d]", ""));
            }
        });

        reflexionTimeSpy.textProperty().addListener((observable, oldValue, newValue) -> {
            if (!newValue.matches("\\d*")) {
                reflexionTimeSpy.setText(newValue.replaceAll("[^\\d]", ""));
            }
        });

        reflexionTimePlayer.textProperty().addListener((observable, oldValue, newValue) -> {
            if (!newValue.matches("\\d*")) {
                reflexionTimePlayer.setText(newValue.replaceAll("[^\\d]", ""));
            }
        });

        // permet d'afficher la ligne invisible lorsqu'on coche la checkBox
        timeLimitSpy.selectedProperty().addListener((observable, oldValue, newValue) -> {
            invinsibleHboxSpy.setVisible(newValue);
            invinsibleHboxSpy.setManaged(newValue);
        });

        timeLimitPlayer.selectedProperty().addListener((observable, oldValue, newValue) -> {
            invinsibleHboxPlayer.setVisible(newValue);
            invinsibleHboxPlayer.setManaged(newValue);
        });

        // si on est en blitz, on coche les cases, et on pré-remplit avec des valeurs arbitraires, et on ne peut pas les décocher
        if (gameMode == GameModes.BLITZ) {
            timeLimitSpy.setSelected(true);
            timeLimitPlayer.setSelected(true);
            reflexionTimeSpy.setText(InterfaceConfiguration.getShared().getDefaultSpyTime() + "");
            reflexionTimePlayer.setText(InterfaceConfiguration.getShared().getDefaultPlayerTime() + "");
            timeLimitSpy.setDisable(true);
            timeLimitPlayer.setDisable(true);
        }


        // remplir la liste déroulante des thèmes
        updateThemesList();
    }

    private void updateThemesList(){
        themeList.getItems().clear();
        if(wordMode){
            List<String> themes = CollectionListManager.getInstance().getWordsTitles();
            themeList.getItems().addAll(themes);
        }
        else{
            List<String> themes = CollectionListManager.getInstance().getImagesTitles();
            themeList.getItems().addAll(themes);
        }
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
    void onTimeLimitSpy(ActionEvent event) {

    }

    @FXML
    void onTimeLimitPlayer(ActionEvent event) {

    }

    @FXML
    void switchGameMode(ActionEvent event) {
        wordMode = !wordMode;
        updateThemesList();
    }

    @FXML
    void onNextPage(ActionEvent event) {

        //Récupération des champs pour les envoyer dans GameParameters lorsqu'on appuie sur le bouton Next
        String numberPlayersText = this.numberPlayers.getText();
        String gridSizeText = this.gridSize.getText();
        String themeListText = this.themeList.getValue();

        boolean checkBoxClickedSpy = this.timeLimitSpy.isSelected();
        boolean checkBoxClickedPlayer = this.timeLimitPlayer.isSelected();



        int numberPlayersInt = Integer.parseInt(numberPlayersText);
        int gridSizeInt = Integer.parseInt(gridSizeText);


        Integer reflexionTimeIntSpy = null;
        Integer reflexionTimeIntPlayer = null;
        Hourglass hourglassSpy = null;
        Hourglass hourglassPlayer = null;
        if (checkBoxClickedSpy) {
            reflexionTimeIntSpy = Integer.parseInt(reflexionTimeSpy.getText());
            hourglassSpy = new Hourglass(reflexionTimeIntSpy * 1000);
        }

        if (checkBoxClickedPlayer) {
            reflexionTimeIntPlayer = Integer.parseInt(reflexionTimePlayer.getText());
            hourglassPlayer = new Hourglass(reflexionTimeIntPlayer * 1000);
        }


        GameParameters parameters = new GameParameters(numberPlayersInt, gridSizeInt, themeListText, checkBoxClickedSpy,
                checkBoxClickedPlayer, reflexionTimeIntSpy, reflexionTimeIntPlayer, hourglassSpy, hourglassPlayer
        ,wordMode);
        Game game = new Game(parameters);
        MasterModeGameView gameView = new MasterModeGameView(mainApp, game);
        game.spyTurn(true);
        game.notifyObservers();
        mainApp.setSceneContent(gameView.create());
    }

}
