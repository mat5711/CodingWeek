package controllers;


import gameInterface.MainApp;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Pane;
import javafx.scene.layout.VBox;
import model.Player;
import common.sql.DataManager;

import javafx.scene.control.Button;
import javafx.scene.control.ListCell;
import javafx.scene.control.Label;


import java.net.URL;
import java.util.List;
import java.util.Random;
import java.util.ResourceBundle;
import model.Player;

public class StatsController {

    private MainApp mainApp;

    @FXML
    private Button backButton;

    public StatsController(MainApp mainApp) {
        this.mainApp = mainApp;
    }

    @FXML
    private ComboBox<Player> playerSelector;

    @FXML
    private Label wonAsSpy;

    @FXML
    private Label wonAsPlayer;

    @FXML
    private Label totalGames;

    @FXML
    private Label winRate;
    @FXML
    private GridPane cardsContainer;

    @FXML
    public void initialize() {
        // Charger la liste des joueurs
        List<Player> players = DataManager.getInstance().fetch(Player.class);
        System.out.println(players);
        playerSelector.getItems().addAll(players);

        // Configurer l'affichage des noms dans la ComboBox
        playerSelector.setCellFactory(param -> new ListCell<Player>() {
            @Override
            protected void updateItem(Player player, boolean empty) {
                super.updateItem(player, empty);
                if (empty || player == null) {
                    setText(null);
                } else {
                    setText(player.getName());
                }
            }
        });

        // Même chose pour le bouton de la ComboBox
        playerSelector.setButtonCell(new ListCell<Player>() {
            @Override
            protected void updateItem(Player player, boolean empty) {
                super.updateItem(player, empty);
                if (empty || player == null) {
                    setText(null);
                } else {
                    setText(player.getName());
                }
            }
        }



    }

    private void updateStats() {
        Player selectedPlayer = playerSelector.getValue();

        if (selectedPlayer != null) {
            // Mettre à jour les labels avec les statistiques du joueur
            wonAsSpy.setText(String.valueOf(selectedPlayer.getWonGamesAsSpy()));
            wonAsPlayer.setText(String.valueOf(selectedPlayer.getWonGamesAsPlayer()));
            totalGames.setText(String.valueOf(selectedPlayer.getAmountOfGamesPlayed()));

            // Calculer et afficher le pourcentage de victoires
            int totalWins = selectedPlayer.getWonGamesAsSpy() + selectedPlayer.getWonGamesAsPlayer();
            double winRateValue = selectedPlayer.getAmountOfGamesPlayed() > 0
                    ? (double) totalWins / selectedPlayer.getAmountOfGamesPlayed() * 100
                    : 0;
            winRate.setText(String.format("%.1f%%", winRateValue));
        } else {
            // Réinitialiser les labels si aucun joueur n'est sélectionné
            wonAsSpy.setText("0");
            wonAsPlayer.setText("0");
            totalGames.setText("0");
            winRate.setText("0%");
        }
    }



    private Node createPlayerCard(Player player) {
        VBox card = new VBox(10);
        card.setPadding(new Insets(10));

        String playerRedCardStyle = """
                -fx-border-color: #FFB87E;
                    -fx-background-color: #F97829;
                    -fx-border-width: 10;
                    -fx-border-radius: 5;
                    -fx-background-radius: 10;
                    -fx-effect: dropshadow(three-pass-box, rgba(0,0,0,0.2), 10, 0, 0, 0);
                    -fx-padding: 5;
                """;

        String playerWhiteCardStyle = """
                -fx-border-color: #F7E0C4;
                    -fx-background-color: #F4D8B5;
                    -fx-border-width: 10;
                    -fx-border-radius: 5;
                    -fx-background-radius: 10;
                    -fx-effect: dropshadow(three-pass-box, rgba(0,0,0,0.2), 10, 0, 0, 0);
                    -fx-padding: 5;
                """;

        String playerBlueCardStyle = """
                -fx-border-color: #AAE3EA;
                    -fx-background-color: #04B5CD;
                    -fx-border-width: 10;
                    -fx-border-radius: 5;
                    -fx-background-radius: 10;
                    -fx-effect: dropshadow(three-pass-box, rgba(0,0,0,0.2), 10, 0, 0, 0);
                    -fx-padding: 5;
                """;

        String playerBlackCardStyle = """
                -fx-border-color: #949494;
                    -fx-background-color: #5D5D5D;
                    -fx-border-width: 10;
                    -fx-border-radius: 5;
                    -fx-background-radius: 10;
                    -fx-effect: dropshadow(three-pass-box, rgba(0,0,0,0.2), 10, 0, 0, 0);
                    -fx-padding: 5;
                """;

        String[] styles = {
                playerRedCardStyle,
                playerWhiteCardStyle,
                playerBlueCardStyle,
                playerBlackCardStyle
        };

        Random random = new Random();
        int randomIndex = random.nextInt(styles.length);







        card.setStyle(styles[randomIndex]);
        card.setAlignment(Pos.CENTER);

        Label nameLabel = new Label(player.getName());
        Label wonAsSpyLabel = new Label("Gagné comme espion : " + player.getWonGamesAsSpy());
        Label wonAsPlayerLabel = new Label("Gagné comme joueur : " + player.getWonGamesAsPlayer());
        Label totalGamesLabel = new Label("Total parties : " + player.getAmountOfGamesPlayed());

        card.getChildren().addAll(nameLabel, wonAsSpyLabel, wonAsPlayerLabel, totalGamesLabel);

        return card;
    }

//    private Pane createPlayerCard(Player player) {
//        // Créer un conteneur HBox pour une carte
//        HBox card = new HBox(20);
//        card.setStyle("-fx-background-color: #f4f4f4; -fx-background-radius: 10; -fx-padding: 15;");
//        card.setSpacing(10);
//
//        // Informations du joueur
//        VBox infoBox = new VBox();
//        infoBox.setSpacing(5);
//
//        Label nameLabel = new Label("Nom : " + player.getName());
//        nameLabel.setStyle("-fx-font-weight: bold; -fx-font-size: 14px;");
//
//        Label wonAsSpyLabel = new Label("Parties gagnées comme espion : " + player.getWonGamesAsSpy());
//        Label wonAsPlayerLabel = new Label("Parties gagnées comme joueur : " + player.getWonGamesAsPlayer());
//        Label totalGamesLabel = new Label("Nombre total de parties : " + player.getAmountOfGamesPlayed());
//
//        // Calcul du pourcentage de victoires
//        int totalGames = player.getAmountOfGamesPlayed();
//        int totalWins = player.getWonGamesAsSpy() + player.getWonGamesAsPlayer();
//        double winRate = totalGames > 0 ? (100.0 * totalWins / totalGames) : 0;
//        Label winRateLabel = new Label(String.format("Pourcentage de victoires : %.1f%%", winRate));
//
//        // Ajouter les informations à la boîte
//        infoBox.getChildren().addAll(nameLabel, wonAsSpyLabel, wonAsPlayerLabel, totalGamesLabel, winRateLabel);
//
//        // Ajouter la boîte d'infos à la carte
//        card.getChildren().add(infoBox);
//
//        return card;
//    }


    @FXML
    void onBack(ActionEvent event) {
        mainApp.setSceneContent(views.MainMenuView.create(mainApp));
    }

    @FXML
    void onExit(ActionEvent event) {
        System.exit(0);
    }
}
