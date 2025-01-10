package controllers;

import common.GameModes;
import common.GameParameters;
import common.sql.DataManager;
import common.sql.ImageDataManager;
import gameInterface.MainApp;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import model.*;

import views.MasterModeGameView;

import java.util.ArrayList;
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
    private ComboBox<String> gridSize;

    @FXML
    private ComboBox<String> numberPlayers;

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

        //Initialisations des ComboBox pour choisir le nbr de joueur et la taille de la grille
        numberPlayers.getItems().add("4");
        numberPlayers.getItems().add("5");
        numberPlayers.getItems().add("6");
        numberPlayers.getItems().add("7");
        numberPlayers.getItems().add("8");
        gridSize.getItems().add("2");
        gridSize.getItems().add("3");
        gridSize.getItems().add("4");
        gridSize.getItems().add("5");
        gridSize.getItems().add("6");
        gridSize.getItems().add("7");
        gridSize.getItems().add("8");


        // ajouter de la validation sur les champs
        // reflexionTimeSpy, reflexionTimePlayer doivent être des entiers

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

    private List<String> getAllWordListsTitles(){
        List<String> titles = new ArrayList<>();
        for(WordList wordList: DataManager.getInstance().getWordLists()){
            titles.add(wordList.getTitle());
        }
        return titles;
    }

    private List<String> getAllImageListsTitles(){
        List<String> titles = new ArrayList<>();
        for(ImageList imageList: ImageDataManager.getInstance().getAllImageLists()){
            titles.add(imageList.getTitle());
        }
        return titles;
    }

    private void updateThemesList(){
        themeList.getItems().clear();
        if(wordMode){
            List<String> themes = getAllWordListsTitles();
            themeList.getItems().addAll(themes);
        }
        else{
            List<String> themes = getAllImageListsTitles();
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
        String numberPlayersText = this.numberPlayers.getValue();
        String gridSizeText = this.gridSize.getValue();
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

        System.out.println(parameters);
        Game game = new Game(parameters);
        MasterModeGameView gameView = new MasterModeGameView(mainApp, game);
        game.spyTurn(true);
        game.notifyObservers();
        mainApp.setSceneContent(gameView.create());
    }

}
