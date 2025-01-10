package controllers;

import common.DuoGameParameters;
import common.GameModes;
import common.GameParameters;
import common.PopupUtil;
import common.sql.DataManager;
import common.sql.services.ImageListService;
import gameInterface.MainApp;
import javafx.animation.ScaleTransition;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.input.ClipboardContent;
import javafx.scene.input.DataFormat;
import javafx.scene.input.Dragboard;
import javafx.scene.input.TransferMode;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.util.Callback;
import javafx.util.Duration;
import javafx.util.StringConverter;
import model.*;
import views.DuoPlayerModeGameView;
import views.MasterModeGameView;

import java.util.ArrayList;
import java.util.List;

public class DuoSettingsController {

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

    public DuoSettingsController(MainApp mainApp, GameModes gameMode) {
        this.mainApp = mainApp;
        this.wordMode = true;
        this.gameMode = gameMode;
    }


    @FXML
    private CheckBox switchAi;

    @FXML
    private Button exitButton;

    @FXML
    private Button nextPageButton;

    @FXML
    private VBox centerVbox;

    @FXML
    private Button previousPageButton;

    @FXML
    private ComboBox<String> themeList;



    @FXML
    ComboBox<Player> firstPlayerChoice;

    @FXML
    ComboBox<Player> secondPlayerChoice;

    @FXML
    private ListView<Player> playerListView;

    @FXML
    private ComboBox<String> sizeOfGrid;

    @FXML
    public void initialize() {

        List<Player> players = DataManager.getInstance().fetch(Player.class);
        if (players != null) {
            playerListView.getItems().addAll(players);

        }


        //Initialisations des ComboBox pour choisir le nbr de joueur et la taille de la grille
        sizeOfGrid.getItems().addAll("3", "4", "5", "6", "7", "8");

        playerListView.setCellFactory(new Callback<ListView<Player>, ListCell<Player>>() {
            @Override
            public ListCell<Player> call(ListView<Player> param) {
                return new ListCell<Player>() {
                    @Override
                    protected void updateItem(Player item, boolean empty) {
                        super.updateItem(item, empty);
                        if (item != null) {
                            setText(item.getName());
                        } else {
                            setText("");
                        }
                    }
                };
            }
        });

        firstPlayerChoice.setConverter(new StringConverter<Player>() {
            @Override
            public String toString(Player player) {
                return player != null ? player.getName() : "";
            }

            @Override
            public Player fromString(String string) {
                return null; // Non utilisé, mais doit être implémenté
            }
        });

        secondPlayerChoice.setConverter(new StringConverter<Player>() {
            @Override
            public String toString(Player player) {
                return player != null ? player.getName() : "";
            }

            @Override
            public Player fromString(String string) {
                return null; // Non utilisé, mais doit être implémenté
            }
        });




        // remplir la liste déroulante des thèmes
        updateThemesList();
        fillComboBoxesWithUsers();
    }

    private void fillComboBoxesWithUsers() {
        List<Player> players = DataManager.getInstance().fetch(Player.class);
        if (players != null) {
            firstPlayerChoice.getItems().clear();
            secondPlayerChoice.getItems().clear();
            firstPlayerChoice.getItems().addAll(players);
            secondPlayerChoice.getItems().addAll(players);
        }
    }

    private List<String> getAllWordListsTitles(){
        List<String> titles = new ArrayList<>();
        for(WordList wordList: DataManager.getInstance().getWordLists()){
            titles.add(wordList.getTitle());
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

            List<String> themes = ImageListService.getAllImageTitles();
            themeList.getItems().addAll(themes);
        }
    }




    @FXML
    void onExit(ActionEvent event) {
        System.exit(0);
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


        Player firstPlayer = null;
        Player secondPlayer = null;

        if(firstPlayerChoice.getValue() != null){
            firstPlayer = firstPlayerChoice.getValue();
        } else {
            PopupUtil.basicInformation("Veuillez choisir au moins un joueur (le 1)");
            return;
        }

        if (switchAi.isSelected()) {
            secondPlayer = new Player("AI");
        } else if (secondPlayerChoice.getValue() != null) {
            secondPlayer = secondPlayerChoice.getValue();
        } else {
            PopupUtil.basicInformation("Veuillez choisir au moins un joueur (le 2)");
            return;
        }


        String gridSizeText = this.sizeOfGrid.getValue();
        int gridSizeInt = 3;
        try {
            gridSizeInt = Integer.parseInt(gridSizeText);

        } catch (Exception e) {
            PopupUtil.basicInformation("Entrez une taille de grille valide.");
            return;
        }

        String themeListText = this.themeList.getValue();
        if (themeListText == null) {
            PopupUtil.basicInformation("Choisissez un thème.");
            return;
        }

        DuoGameParameters parameters = new DuoGameParameters(gridSizeInt, themeListText, switchAi.isSelected(), firstPlayer, secondPlayer);


        DuoGame game = new DuoGame(parameters);
        DuoPlayerModeGameView gameView = new DuoPlayerModeGameView(mainApp, game);
        mainApp.setSceneContent(gameView.create());
        game.notifyObservers();
    }













    /**
     * Pour créer un joueur
     */
    @FXML
    public void onCreatePlayer() {
        // popup dialog prompting for a name
        TextInputDialog dialog = new TextInputDialog("Name");
        dialog.setTitle("New player");
        dialog.setHeaderText("Create a new player");
        dialog.setContentText("Name:");

        // Traditional way to get the response value.
        String result = dialog.showAndWait().orElse(null);
        if (result != null && !result.isEmpty()) {
            Player newPlayer = new Player(result);
            DataManager.getInstance().save(newPlayer);

            playerListView.getItems().add(newPlayer);
            fillComboBoxesWithUsers();
        }



    }

    /**
     * Pour supprimer un joueur
     */
    @FXML
    public void onDeletePlayer() {
        // get selected Player in playerListView
        Player selectedPlayer = playerListView.getSelectionModel().getSelectedItem();
        if (selectedPlayer != null) {
            DataManager.getInstance().delete(Player.class, selectedPlayer.getId());
            playerListView.getItems().remove(selectedPlayer);
            fillComboBoxesWithUsers();
        }

    }

    @FXML
    public void onAISwitch() {
        // disable the second combo box
        secondPlayerChoice.setDisable(switchAi.isSelected());
    }
}
