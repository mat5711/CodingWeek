package controllers;

import common.PopupUtil;
import common.sql.DataManager;
import common.sql.services.ImageListService;
import common.sql.services.WordListService;
import javafx.animation.ScaleTransition;
import javafx.scene.input.ClipboardContent;
import javafx.scene.input.DataFormat;
import javafx.scene.input.Dragboard;
import javafx.scene.input.TransferMode;
import javafx.util.Callback;
import model.*;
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

import views.MasterModeGameView;

import javafx.util.Duration;

import javax.xml.crypto.Data;
import java.util.ArrayList;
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
    private ListView<Player> blueSpyListView;

    @FXML
    private ListView<Player> bluePlayerListView;

    @FXML
    private ListView<Player> redSpyListView;

    @FXML
    private ListView<Player> redPlayerListView;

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

        setupDragAndDrop(playerListView);
        setupDragAndDrop(blueSpyListView);
        setupDragAndDrop(bluePlayerListView);
        setupDragAndDrop(redSpyListView);
        setupDragAndDrop(redPlayerListView);

        // Configuration des cellules personnalisées pour l'animation
        setupCustomCells(playerListView);
        setupBlueCells(blueSpyListView);
        setupBlueCells(bluePlayerListView);
        setupOrangeCells(redSpyListView);
        setupOrangeCells(redPlayerListView);


        //Initialisations des ComboBox pour choisir le nbr de joueur et la taille de la grille
        sizeOfGrid.getItems().addAll("2", "3", "4", "5", "6", "7", "8");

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


    private void updateThemesList(){
        themeList.getItems().clear();
        if(wordMode){
            List<String> themes = WordListService.getAllWordListTitles();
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

        List<Player> bluePlayersSpies = getPlayerInList(blueSpyListView);
        List<Player> redPlayersSpies = getPlayerInList(redSpyListView);
        List<Player> bluePlayersPlayers = getPlayerInList(bluePlayerListView);
        List<Player> redPlayersPlayers = getPlayerInList(redPlayerListView);

        if (bluePlayersSpies.isEmpty() || redPlayersSpies.isEmpty() || bluePlayersPlayers.isEmpty() || redPlayersPlayers.isEmpty()) {
            PopupUtil.basicInformation("Il doit y avoir au moins un joueur dans chaque équipe, et un espion dans chaque équipe !");
            return;
        }

        // set all spies to have their boolean to true
        bluePlayersPlayers.forEach(player -> player.setSpymaster(false));
        redPlayersPlayers.forEach(player -> player.setSpymaster(false));
        bluePlayersSpies.forEach(player -> player.setSpymaster(true));
        redPlayersSpies.forEach(player -> player.setSpymaster(true));

       List<Player> bluePlayers = new ArrayList<>();
        List<Player> redPlayers = new ArrayList<>();

        bluePlayers.addAll(bluePlayersSpies);
        bluePlayers.addAll(bluePlayersPlayers);
        redPlayers.addAll(redPlayersSpies);
        redPlayers.addAll(redPlayersPlayers);


        //Récupération des champs pour les envoyer dans GameParameters lorsqu'on appuie sur le bouton Next
        String gridSizeText = this.sizeOfGrid.getValue();

        String themeListText = this.themeList.getValue();
        if (themeListText == null) {
            PopupUtil.basicInformation("Choisissez un thème.");
            return;
        }

        boolean checkBoxClickedSpy = this.timeLimitSpy.isSelected();
        boolean checkBoxClickedPlayer = this.timeLimitPlayer.isSelected();


        int gridSizeInt = 3;
        try {
            gridSizeInt = Integer.parseInt(gridSizeText);

        } catch (Exception e) {
            PopupUtil.basicInformation("Entrez une taille de grille valide.");
            return;
        }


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

        int count = 0;
        if (wordMode) {
            count = WordListService.getWordListByTitle(themeListText).getWords().size();
        } else {
            count = ImageListService.getImageListByTitle(themeListText).getImageIds().size();
        }
        if (gridSizeInt * gridSizeInt > count) {
            PopupUtil.basicInformation("La taille de la grille est trop grande pour le thème choisi.");
            return;
        }

        GameParameters parameters = new GameParameters(gridSizeInt, themeListText, checkBoxClickedSpy,
                checkBoxClickedPlayer, reflexionTimeIntSpy, reflexionTimeIntPlayer, hourglassSpy, hourglassPlayer
        ,wordMode, bluePlayers, redPlayers);
        Game game = new Game(parameters);
        MasterModeGameView gameView = new MasterModeGameView(mainApp, game);
        game.spyTurn(true);
        game.notifyObservers();
        mainApp.setSceneContent(gameView.create());
    }

    /**
     * Pour drag and drop entre les 3 list views
     * @param listView
     */
    private void setupDragAndDrop(ListView<Player> listView) {
        listView.setOnDragDetected(event -> {
            Player selectedPlayer = listView.getSelectionModel().getSelectedItem();
            if (selectedPlayer == null) {
                return;
            }

            Dragboard db = listView.startDragAndDrop(TransferMode.MOVE);
            ClipboardContent content = new ClipboardContent();
            content.put(DataFormat.PLAIN_TEXT, selectedPlayer.getName()); // On met le nom pour l'affichage visuel
            db.setContent(content);

            // Stocker le Player complet dans userData pour le transfert
            listView.setUserData(selectedPlayer);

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
                ListView<Player> source = (ListView<Player>) event.getGestureSource();
                Player playerToMove = (Player) source.getUserData(); // Récupérer le Player stocké

                // Supprimer de la source
                source.getItems().remove(playerToMove);

                // Ajouter à la destination
                listView.getItems().add(playerToMove);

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


    private void setupCustomCells(ListView<Player> listView) {
        listView.setCellFactory(new Callback<ListView<Player>, ListCell<Player>>() {
            @Override
            public ListCell<Player> call(ListView<Player> param) {
                return new ListCell<Player>() {
                    {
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
                    protected void updateItem(Player player, boolean empty) {
                        super.updateItem(player, empty);
                        if (empty || player == null) {
                            setText(null);
                        } else {
                            setText(player.getName()); // Utiliser getName() pour l'affichage
                        }
                    }
                };
            }
        });
    }


    private void setupBlueCells(ListView<Player> listView) {
        listView.setCellFactory(param -> new ListCell<Player>() {
            @Override
            protected void updateItem(Player player, boolean empty) {
                super.updateItem(player, empty);
                if (empty || player == null) {
                    setText(null);
                    setStyle("");
                } else {
                    setText(player.getName());
                    int index = getIndex();
                    // Alternance pair / impair
                    if (index % 2 == 0) {
                        setStyle("-fx-background-color: #fff; -fx-background-color: rgba(2,130,153,0.46);");
                    } else {
                        setStyle("-fx-background-color: #fff; -fx-background-color: rgba(4, 181, 205, 0.35);");
                    }
                }
            }
        });
    }

    private void setupOrangeCells(ListView<Player> listView) {
        listView.setCellFactory(param -> new ListCell<Player>() {
            @Override
            protected void updateItem(Player player, boolean empty) {
                super.updateItem(player, empty);
                if (empty || player == null) {
                    setText(null);
                    setStyle("");
                } else {
                    setText(player.getName());
                    int index = getIndex();
                    // Alternance pair / impair
                    if (index % 2 == 0) {
                        setStyle("-fx-background-color: #FABC65; -fx-text-fill: black;");
                    } else {
                        setStyle("-fx-background-color: #FAD490; -fx-text-fill: black;");
                    }
                }
            }
        });
    }



    /**
     * Permet de récupérer dans une list view de joueurs les joueurs
     * @param teamListView
     * @return
     */
    private List<Player> getPlayerInList(ListView<Player> teamListView) {
        return teamListView.getItems();
    }

    private List<Long> getPlayerIds(ListView<Player> teamListView) {
        List<Long> ids = new ArrayList<>();
        for (Player player : teamListView.getItems()) {
            ids.add(player.getId());
        }
        return ids;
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
        }

    }


}
