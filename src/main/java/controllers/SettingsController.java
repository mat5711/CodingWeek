package controllers;

import javafx.animation.ScaleTransition;
import javafx.scene.input.ClipboardContent;
import javafx.scene.input.DataFormat;
import javafx.scene.input.Dragboard;
import javafx.scene.input.TransferMode;
import javafx.util.Callback;
import utils.CollectionListManager;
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
import views.MasterModeGameView;

import javafx.util.Duration;
import java.util.List;

public class SettingsController {

    private final MainApp mainApp;
    private boolean wordMode;

    /**
     * Le mode de jeu choisi
     */
    private GameModes gameMode;

    /**
     * Pour les animations de drag and drop
     */
    private static final String DRAG_FORMAT = "player-transfer";
    private static final Duration ANIMATION_DURATION = Duration.millis(150);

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
    private ListView blueTeamListView;

    @FXML
    private ListView redTeamListView;

    @FXML
    private ListView playerListView;

    @FXML
    public void initialize() {
        blueTeamListView.getItems().add("Player 1");
        blueTeamListView.getItems().add("Player 2");
        blueTeamListView.getItems().add("Player 3");


        setupDragAndDrop(playerListView);
        setupDragAndDrop(blueTeamListView);
        setupDragAndDrop(redTeamListView);

        // Configuration des cellules personnalisées pour l'animation
        setupCustomCells(playerListView);
        setupCustomCells(blueTeamListView);
        setupCustomCells(redTeamListView);

        //Initialisations des ComboBox pour choisir le nbr de joueur et la taille de la grille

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



        // TODO : récupérer la liste des ids des joueurs dans chaque team

        //Récupération des champs pour les envoyer dans GameParameters lorsqu'on appuie sur le bouton Next
        String gridSizeText = this.gridSize.getValue();
        String themeListText = this.themeList.getValue();

        boolean checkBoxClickedSpy = this.timeLimitSpy.isSelected();
        boolean checkBoxClickedPlayer = this.timeLimitPlayer.isSelected();



        int numberPlayersInt = Integer.parseInt("3"); // à changer en récupérant le nombre dans chaque list view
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

    private void setupDragAndDrop(ListView<String> listView) {
        listView.setOnDragDetected(event -> {
            if (listView.getSelectionModel().getSelectedItem() == null) {
                return;
            }

            Dragboard db = listView.startDragAndDrop(TransferMode.MOVE);
            ClipboardContent content = new ClipboardContent();
            content.put(DataFormat.PLAIN_TEXT, listView.getSelectionModel().getSelectedItem());
            db.setContent(content);

            // Stocker la source ListView pour validation ultérieure
            listView.setUserData(listView.getSelectionModel().getSelectedItem());

            event.consume();
        });

        listView.setOnDragOver(event -> {
            if (event.getGestureSource() != listView &&
                    event.getDragboard().hasContent(DataFormat.PLAIN_TEXT)) {
                event.acceptTransferModes(TransferMode.MOVE);
            }
            event.consume();
        });

        listView.setOnDragEntered(event -> {
            if (event.getGestureSource() != listView &&
                    event.getDragboard().hasContent(DataFormat.PLAIN_TEXT)) {
                listView.setStyle("-fx-background-color: #e8e8e8;");
            }
            event.consume();
        });

        listView.setOnDragExited(event -> {
            listView.setStyle(""); // Reset style
            event.consume();
        });

        listView.setOnDragDropped(event -> {
            Dragboard db = event.getDragboard();
            boolean success = false;

            if (db.hasContent(DataFormat.PLAIN_TEXT)) {
                ListView<String> source = (ListView<String>) event.getGestureSource();
                String player = db.getString();

                // Supprimer de la source
                source.getItems().remove(player);

                // Ajouter à la destination
                listView.getItems().add(player);

                success = true;
            }

            event.setDropCompleted(success);
            event.consume();
        });

        listView.setOnDragDone(event -> {
            listView.setUserData(null);
            event.consume();
        });
    }

    private void setupCustomCells(ListView<String> listView) {
        listView.setCellFactory(new Callback<ListView<String>, ListCell<String>>() {
            @Override
            public ListCell<String> call(ListView<String> param) {
                return new ListCell<String>() {
                    {
                        // Configuration des événements de la cellule
                        setOnDragEntered(event -> {
                            if (getItem() != null) {
                                ScaleTransition st = new ScaleTransition(ANIMATION_DURATION, this);
                                st.setToX(1.1);
                                st.setToY(1.1);
                                st.play();
                            }
                        });

                        setOnDragExited(event -> {
                            if (getItem() != null) {
                                ScaleTransition st = new ScaleTransition(ANIMATION_DURATION, this);
                                st.setToX(1.0);
                                st.setToY(1.0);
                                st.play();
                            }
                        });
                    }

                    @Override
                    protected void updateItem(String item, boolean empty) {
                        super.updateItem(item, empty);
                        if (empty || item == null) {
                            setText(null);
                        } else {
                            setText(item);
                        }
                    }
                };
            }
        });
    }

    /**
     * Pour créer un joueur
     */
    @FXML
    public void onCreatePlayer() {

    }

    /**
     * Pour supprimer un joueur
     */
    @FXML
    public void onDeletePlayer() {

    }


}
